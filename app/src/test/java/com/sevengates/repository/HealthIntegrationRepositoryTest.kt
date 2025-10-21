package com.sevengates.repository

import com.sevengates.data.HealthIntegrationPreferences
import com.sevengates.data.HealthIntegrationSettings
import com.sevengates.data.HealthSyncStatusValue
import com.sevengates.health.HealthSnapshot
import com.sevengates.health.HealthSnapshotStore
import com.sevengates.health.StubHealthConnectAdapter
import com.sevengates.metrics.EventLogger
import com.sevengates.metrics.SetLogEvent
import com.sevengates.progress.ProgressKpiSummary
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.TestCoroutineDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalCoroutinesApi::class)
class HealthIntegrationRepositoryTest {
    private lateinit var preferences: FakeHealthIntegrationPreferences
    private lateinit var snapshotStore: RecordingHealthSnapshotStore
    private lateinit var eventLogger: CapturingEventLogger
    private lateinit var repository: DefaultHealthIntegrationRepository
    private lateinit var dispatcher: TestCoroutineDispatcher
    private val clock = Clock.fixed(Instant.parse("2024-10-01T12:00:00Z"), ZoneOffset.UTC)

    @BeforeEach
    fun setUp() {
        dispatcher = TestCoroutineDispatcher()
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
        preferences = FakeHealthIntegrationPreferences()
        snapshotStore = RecordingHealthSnapshotStore()
        eventLogger = CapturingEventLogger()
        repository =
            DefaultHealthIntegrationRepository(
                preferences = preferences,
                snapshotStore = snapshotStore,
                adapter = StubHealthConnectAdapter(stepsFixtures = buildStepFixtures()),
                clock = clock,
                eventLogger = eventLogger,
            )
    }

    @AfterEach
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
        dispatcher.cleanupTestCoroutines()
    }

    @Test
    fun enableIntegrationTriggersInitialSync() =
        runTest(dispatcher) {
            repository.enableIntegration(sleepScopeGranted = true, restingHeartRateScopeGranted = false)
            advanceUntilIdle()

            val settings = preferences.currentSettings
            assertTrue(settings.connected)
            assertTrue(settings.sleepScopeGranted)
            assertEquals(HealthSyncStatusValue.Success, settings.syncStatus)
            assertEquals(7, snapshotStore.upserts.size)
            assertTrue(
                eventLogger.settingsEvents.any { event ->
                    event.first == "health_integration" && event.second["connected"] == true
                },
            )
            assertTrue(
                eventLogger.settingsEvents.any { event ->
                    event.first == "health_sync" && event.second["status"] == "success"
                },
            )
        }

    @Test
    fun requestSyncRecordsFailure() =
        runTest(dispatcher) {
            val failingRepository =
                DefaultHealthIntegrationRepository(
                    preferences = preferences,
                    snapshotStore = snapshotStore,
                    adapter = FailingHealthConnectAdapter(),
                    clock = clock,
                    eventLogger = eventLogger,
                )
            preferences.setHealthIntegrationConnected(
                true,
                sleepScopeGranted = false,
                restingHeartRateScopeGranted = false,
            )

            failingRepository.requestSync()
            advanceUntilIdle()

            val settings = preferences.currentSettings
            assertEquals(HealthSyncStatusValue.Error, settings.syncStatus)
            assertNotNull(settings.lastErrorMessage)
            assertTrue(
                eventLogger.settingsEvents.any { event ->
                    event.first == "health_sync" && event.second["status"] == "error"
                },
            )
        }

    @Test
    fun requestSyncRecordsFailureWhenPersistingSuccessThrows() =
        runTest(dispatcher) {
            val throwingPreferences = ThrowingSuccessPreferences()
            val repository =
                DefaultHealthIntegrationRepository(
                    preferences = throwingPreferences,
                    snapshotStore = snapshotStore,
                    adapter = StubHealthConnectAdapter(stepsFixtures = buildStepFixtures()),
                    clock = clock,
                    eventLogger = eventLogger,
                )
            throwingPreferences.setHealthIntegrationConnected(
                true,
                sleepScopeGranted = false,
                restingHeartRateScopeGranted = false,
            )

            repository.requestSync()
            advanceUntilIdle()

            val settings = throwingPreferences.currentSettings
            assertEquals(HealthSyncStatusValue.Error, settings.syncStatus)
            assertEquals("Persistence failure", throwingPreferences.lastFailureMessage)
            assertEquals(1, throwingPreferences.failureCalls)
            assertTrue(
                eventLogger.settingsEvents.any { event ->
                    event.first == "health_sync" && event.second["status"] == "error"
                },
            )
        }

    @Test
    fun refreshIfNeededSkipsWhenRecent() =
        runTest(dispatcher) {
            preferences.setHealthIntegrationConnected(
                true,
                sleepScopeGranted = false,
                restingHeartRateScopeGranted = false,
            )
            preferences.markHealthSyncSuccess(clock.instant().toEpochMilli())

            repository.refreshIfNeeded()
            advanceUntilIdle()

            assertTrue(snapshotStore.upserts.isEmpty())
        }

    @Test
    fun refreshIfNeededSyncsWhenStale() =
        runTest(dispatcher) {
            preferences.setHealthIntegrationConnected(
                true,
                sleepScopeGranted = false,
                restingHeartRateScopeGranted = false,
            )
            preferences.markHealthSyncSuccess(clock.instant().minusSeconds(60 * 60 * 24).toEpochMilli())

            repository.refreshIfNeeded()
            advanceUntilIdle()

            assertTrue(snapshotStore.upserts.isNotEmpty())
        }

    private fun buildStepFixtures(): Map<LocalDate, Int> {
        val today = LocalDate.now(clock)
        return buildMap {
            for (offset in 0 until 7) {
                put(today.minusDays(offset.toLong()), 4_000 + offset)
            }
        }
    }
}

private open class FakeHealthIntegrationPreferences : HealthIntegrationPreferences {
    private val stateFlow =
        MutableStateFlow(
            HealthIntegrationSettings(
                connected = false,
                sleepScopeGranted = false,
                restingHeartRateScopeGranted = false,
                lastSyncEpochMillis = null,
                syncStatus = HealthSyncStatusValue.Never,
                lastErrorMessage = null,
            ),
        )

    override val healthIntegrationFlow: Flow<HealthIntegrationSettings> = stateFlow

    override suspend fun setHealthIntegrationConnected(
        connected: Boolean,
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        val next =
            stateFlow.value.copy(
                connected = connected,
                sleepScopeGranted = if (connected) sleepScopeGranted else false,
                restingHeartRateScopeGranted = if (connected) restingHeartRateScopeGranted else false,
                lastSyncEpochMillis = if (connected) stateFlow.value.lastSyncEpochMillis else null,
                syncStatus = if (connected) HealthSyncStatusValue.Pending else HealthSyncStatusValue.Never,
                lastErrorMessage = null,
            )
        stateFlow.value = next
    }

    override suspend fun updateHealthOptionalScopes(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        val current = stateFlow.value
        if (!current.connected) return
        stateFlow.value =
            current.copy(
                sleepScopeGranted = sleepScopeGranted,
                restingHeartRateScopeGranted = restingHeartRateScopeGranted,
            )
    }

    override suspend fun markHealthSyncInProgress() {
        stateFlow.value = stateFlow.value.copy(syncStatus = HealthSyncStatusValue.Pending, lastErrorMessage = null)
    }

    open override suspend fun markHealthSyncSuccess(timestampEpochMillis: Long) {
        stateFlow.value =
            stateFlow.value.copy(
                syncStatus = HealthSyncStatusValue.Success,
                lastSyncEpochMillis = timestampEpochMillis,
                lastErrorMessage = null,
            )
    }

    open override suspend fun markHealthSyncFailure(
        timestampEpochMillis: Long,
        errorMessage: String?,
    ) {
        stateFlow.value =
            stateFlow.value.copy(
                syncStatus = HealthSyncStatusValue.Error,
                lastSyncEpochMillis = timestampEpochMillis,
                lastErrorMessage = errorMessage,
            )
    }

    val currentSettings: HealthIntegrationSettings
        get() = stateFlow.value
}

private class ThrowingSuccessPreferences : FakeHealthIntegrationPreferences() {
    var failureCalls = 0
    var lastFailureMessage: String? = null

    override suspend fun markHealthSyncSuccess(timestampEpochMillis: Long) {
        error("Persistence failure")
    }

    override suspend fun markHealthSyncFailure(
        timestampEpochMillis: Long,
        errorMessage: String?,
    ) {
        failureCalls++
        lastFailureMessage = errorMessage
        super.markHealthSyncFailure(timestampEpochMillis, errorMessage)
    }
}

private class RecordingHealthSnapshotStore : HealthSnapshotStore {
    val upserts = mutableListOf<HealthSnapshot>()
    val prunes = mutableListOf<LocalDate>()

    override suspend fun upsert(snapshot: HealthSnapshot) {
        upserts += snapshot
    }

    override suspend fun prune(before: LocalDate) {
        prunes += before
    }
}

private class FailingHealthConnectAdapter : com.sevengates.health.HealthConnectAdapter {
    override suspend fun restingHeartRate(date: LocalDate): Int? = null

    override suspend fun sleepMinutes(date: LocalDate): Int? = null

    override suspend fun steps(date: LocalDate): Int? = error("boom")
}

private class CapturingEventLogger : EventLogger {
    override val deviceId: String = "test-device"
    val settingsEvents = mutableListOf<Pair<String, Map<String, Any?>>>()

    override fun logActivation() {
        // no-op for tests
    }

    override fun logSession(durationMinutes: Int) {
        // no-op for tests
    }

    override fun logGreenWeek(
        weekIndex: Int,
        sustained: Boolean,
    ) {
        // no-op for tests
    }

    override fun logTabView(tabId: String) {
        // no-op for tests
    }

    override fun logSetLogged(event: SetLogEvent) {
        // no-op for tests
    }

    override fun logLessonCompleted(lessonId: String) {
        // no-op for tests
    }

    override fun logSwapOpened(filterIds: List<String>) {
        // no-op for tests
    }

    override fun logProgressViewed(summary: ProgressKpiSummary) {
        // no-op for tests
    }

    override fun logSettingsChanged(
        key: String,
        properties: Map<String, Any?>,
    ) {
        settingsEvents += key to properties
    }
}
