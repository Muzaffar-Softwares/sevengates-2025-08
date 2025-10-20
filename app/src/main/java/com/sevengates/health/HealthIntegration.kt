package com.sevengates.health

import java.time.Clock
import java.time.LocalDate

/** Identifies the backing health platform. */
enum class HealthDataProvider {
    HealthConnect,
    HealthKit,
}

/** Requested read scopes. Steps access is mandatory. */
data class HealthDataScopes(
    val steps: Boolean = true,
    val sleep: Boolean = false,
    val restingHeartRate: Boolean = false,
) {
    init {
        require(steps) { "Steps scope is mandatory." }
    }
}

/** Lifecycle state for the latest sync attempt. */
enum class HealthSyncState {
    Never,
    Pending,
    Success,
    Error,
}

data class HealthSyncStatus(
    val state: HealthSyncState = HealthSyncState.Never,
    val lastSyncEpochMillis: Long? = null,
    val errorMessage: String? = null,
)

data class HealthIntegrationState(
    val provider: HealthDataProvider = HealthDataProvider.HealthConnect,
    val connected: Boolean = false,
    val scopes: HealthDataScopes = HealthDataScopes(),
    val syncStatus: HealthSyncStatus = HealthSyncStatus(),
)

data class HealthSnapshot(
    val date: LocalDate,
    val steps: Int?,
    val sleepMinutes: Int?,
    val restingHeartRateBpm: Int?,
    val syncedAtEpochMillis: Long,
)

interface HealthSnapshotStore {
    suspend fun upsert(snapshot: HealthSnapshot)

    suspend fun prune(before: LocalDate)
}

data class HealthSyncSummary(
    val syncedDates: List<LocalDate>,
    val failures: Map<LocalDate, Throwable>,
)

/**
 * Drives ingestion from [HealthConnectAdapter] into a [HealthSnapshotStore].
 * Pure Kotlin for deterministic tests.
 */
class HealthDataSynchronizer(
    private val adapter: HealthConnectAdapter,
    private val store: HealthSnapshotStore,
    private val clock: Clock = Clock.systemUTC(),
) {
    suspend fun sync(
        scopes: HealthDataScopes,
        daysBack: Int = DEFAULT_DAYS_BACK,
    ): HealthSyncSummary {
        val today = LocalDate.now(clock)
        val synced = mutableListOf<LocalDate>()
        val failures = mutableMapOf<LocalDate, Throwable>()
        for (offset in 0 until daysBack) {
            val date = today.minusDays(offset.toLong())
            val syncResult =
                runCatching {
                    val snapshot =
                        HealthSnapshot(
                            date = date,
                            steps = if (scopes.steps) adapter.steps(date) else null,
                            sleepMinutes = if (scopes.sleep) adapter.sleepMinutes(date) else null,
                            restingHeartRateBpm =
                                if (scopes.restingHeartRate) adapter.restingHeartRate(date) else null,
                            syncedAtEpochMillis = clock.instant().toEpochMilli(),
                        )
                    store.upsert(snapshot)
                }
            syncResult
                .onSuccess { synced += date }
                .onFailure { exception -> failures[date] = exception }
        }
        store.prune(today.minusDays(daysBack.toLong()))
        return HealthSyncSummary(syncedDates = synced, failures = failures)
    }

    companion object {
        private const val DEFAULT_DAYS_BACK = 7
    }
}
