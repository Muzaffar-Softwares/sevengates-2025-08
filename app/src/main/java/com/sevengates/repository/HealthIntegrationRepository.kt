package com.sevengates.repository

import android.util.Log
import com.sevengates.data.HealthIntegrationPreferences
import com.sevengates.data.HealthIntegrationSettings
import com.sevengates.data.HealthSyncStatusValue
import com.sevengates.health.HealthDataProvider
import com.sevengates.health.HealthDataScopes
import com.sevengates.health.HealthDataSynchronizer
import com.sevengates.health.HealthIntegrationState
import com.sevengates.health.HealthSnapshotStore
import com.sevengates.health.HealthSyncState
import com.sevengates.health.HealthSyncStatus
import com.sevengates.metrics.EventLogger
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.time.Clock
import kotlin.coroutines.cancellation.CancellationException

interface HealthIntegrationRepository {
    val state: Flow<HealthIntegrationState>

    suspend fun enableIntegration(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    )

    suspend fun disableIntegration()

    suspend fun updateOptionalScopes(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    )

    suspend fun requestSync()

    suspend fun refreshIfNeeded()
}

class DefaultHealthIntegrationRepository(
    private val preferences: HealthIntegrationPreferences,
    private val snapshotStore: HealthSnapshotStore,
    private val adapter: com.sevengates.health.HealthConnectAdapter,
    private val clock: Clock = Clock.systemUTC(),
    private val eventLogger: EventLogger? = null,
) : HealthIntegrationRepository {
    private val synchronizer = HealthDataSynchronizer(adapter, snapshotStore, clock)
    private val syncMutex = Mutex()

    override val state: Flow<HealthIntegrationState> =
        preferences.healthIntegrationFlow.map { it.toDomain() }

    override suspend fun enableIntegration(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        preferences.setHealthIntegrationConnected(true, sleepScopeGranted, restingHeartRateScopeGranted)
        logIntegrationChange(
            properties =
                mapOf(
                    "connected" to true,
                    "sleep" to sleepScopeGranted,
                    "restingHeartRate" to restingHeartRateScopeGranted,
                ),
        )
        requestSync()
    }

    override suspend fun disableIntegration() {
        preferences.setHealthIntegrationConnected(false, false, false)
        logIntegrationChange(properties = mapOf("connected" to false))
    }

    override suspend fun updateOptionalScopes(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        preferences.updateHealthOptionalScopes(sleepScopeGranted, restingHeartRateScopeGranted)
        logIntegrationChange(
            properties =
                mapOf(
                    "connected" to true,
                    "sleep" to sleepScopeGranted,
                    "restingHeartRate" to restingHeartRateScopeGranted,
                ),
        )
        requestSync()
    }

    override suspend fun requestSync() {
        val settings = preferences.healthIntegrationFlow.first()
        if (!settings.connected) return
        performSync(settings)
    }

    override suspend fun refreshIfNeeded() {
        val settings = preferences.healthIntegrationFlow.first()
        if (!settings.connected) return
        val now = clock.instant().toEpochMilli()
        val last = settings.lastSyncEpochMillis
        val stale = last == null || now - last >= STALE_THRESHOLD_MILLIS
        val pendingNeedsRetry =
            settings.syncStatus == HealthSyncStatusValue.Pending && !syncMutex.isLocked
        if (stale || settings.syncStatus == HealthSyncStatusValue.Error || pendingNeedsRetry) {
            performSync(settings)
        }
    }

    private suspend fun performSync(settings: HealthIntegrationSettings) {
        syncMutex.withLock {
            preferences.markHealthSyncInProgress()
            val summaryResult =
                runCatching {
                    synchronizer.sync(
                        scopes =
                            HealthDataScopes(
                                steps = true,
                                sleep = settings.sleepScopeGranted,
                                restingHeartRate = settings.restingHeartRateScopeGranted,
                            ),
                    )
                }
            summaryResult
                .onSuccess { summary ->
                    val now = clock.instant().toEpochMilli()
                    if (summary.failures.isEmpty()) {
                        preferences.markHealthSyncSuccess(now)
                        eventLogger?.logSettingsChanged(
                            key = "health_sync",
                            properties = mapOf("status" to "success", "daysSynced" to summary.syncedDates.size),
                        )
                    } else {
                        val message = summary.failures.values.first().message ?: "Unknown error"
                        preferences.markHealthSyncFailure(now, message)
                        eventLogger?.logSettingsChanged(
                            key = "health_sync",
                            properties =
                                mapOf(
                                    "status" to "error",
                                    "failedDays" to summary.failures.size,
                                ),
                        )
                    }
                }.onFailure { error ->
                    if (error is CancellationException) {
                        throw error
                    }
                    val now = clock.instant().toEpochMilli()
                    val message = error.message ?: "Unknown error"
                    preferences.markHealthSyncFailure(now, message)
                    Log.e(TAG, "Health sync failed", error)
                    eventLogger?.logSettingsChanged(
                        key = "health_sync",
                        properties =
                            mapOf(
                                "status" to "error",
                                "exception" to error.javaClass.simpleName,
                            ),
                    )
                }
        }
    }

    private suspend fun logIntegrationChange(properties: Map<String, Any?>) {
        eventLogger?.logSettingsChanged("health_integration", properties)
    }

    private fun HealthIntegrationSettings.toDomain(): HealthIntegrationState {
        val syncStatus =
            HealthSyncStatus(
                state = syncStatus.toDomainState(),
                lastSyncEpochMillis = lastSyncEpochMillis,
                errorMessage = lastErrorMessage,
            )
        return HealthIntegrationState(
            provider = HealthDataProvider.HealthConnect,
            connected = connected,
            scopes =
                HealthDataScopes(
                    steps = true,
                    sleep = sleepScopeGranted,
                    restingHeartRate = restingHeartRateScopeGranted,
                ),
            syncStatus = syncStatus,
        )
    }

    private fun HealthSyncStatusValue.toDomainState(): HealthSyncState =
        when (this) {
            HealthSyncStatusValue.Never -> HealthSyncState.Never
            HealthSyncStatusValue.Pending -> HealthSyncState.Pending
            HealthSyncStatusValue.Success -> HealthSyncState.Success
            HealthSyncStatusValue.Error -> HealthSyncState.Error
        }

    companion object {
        private const val STALE_THRESHOLD_MILLIS = 20 * 60 * 60 * 1000L
        private const val TAG = "HealthIntegrationRepository"
    }
}
