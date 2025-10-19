package com.sevengates.metrics

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.analytics.AnalyticsEventDao
import com.sevengates.db.analytics.AnalyticsEventEntity
import com.sevengates.domain.logger.SetAdvice
import com.sevengates.progress.ProgressKpiSummary
import org.json.JSONObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.Clock
import java.time.Instant
import java.time.ZoneId
import java.util.ArrayDeque

@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class EventLoggerTest {
    private lateinit var context: Context
    private lateinit var database: AppDatabase
    private lateinit var dao: AnalyticsEventDao
    private lateinit var prefsKey: String

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        database =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        dao = database.analyticsEventDao()
        prefsKey = "event-logger-test-prefs"
        context.getSharedPreferences(prefsKey, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @After
    fun tearDown() {
        database.close()
        context.getSharedPreferences(prefsKey, Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun test_persistsDeviceId() {
        val ids = ArrayDeque(listOf("id-1", "id-2"))
        val clock = IncrementingClock()

        val first = RoomEventLogger(context, prefsKey, dao, clock) { ids.removeFirst() }
        val second = RoomEventLogger(context, prefsKey, dao, clock) { ids.removeFirst() }

        assertEquals(first.deviceId, second.deviceId)
        assertTrue(first.deviceId.isNotBlank())
    }

    @Test
    fun test_logsCoreEvents() {
        val ids = ArrayDeque(listOf("device-1"))
        val clock = IncrementingClock(Instant.parse("2025-01-01T00:00:00Z"))
        val logger = RoomEventLogger(context, prefsKey, dao, clock) { ids.removeFirst() }

        logAllEvents(logger)
        val events = dao.getAllOrderedById()
        assertEventTypes(events)
        assertEventTimestamps(clock, events)
        assertEventPayloads(events, logger.deviceId)
    }

    private fun logAllEvents(logger: RoomEventLogger) {
        logger.logActivation()
        logger.logSession(durationMinutes = 30)
        logger.logGreenWeek(weekIndex = 5, sustained = true)
        logger.logTabView(tabId = "daily")
        logger.logSetLogged(
            SetLogEvent(
                exercise = "Trap-bar Deadlift",
                setNumber = 2,
                reps = 6,
                rir = 2,
                weightKg = 80f,
                advice = SetAdvice.AddWeightNow,
            ),
        )
        logger.logLessonCompleted("foundation-baseline")
        logger.logSwapOpened(listOf("barbell", "dumbbell"))
        logger.logProgressViewed(
            ProgressKpiSummary(
                workoutsPerWeek = 3f,
                workoutsTargetMet = true,
                totalSetsPerWeek = 18f,
                totalSetsTargetMet = true,
                meanRir = 1.5f,
                meanRirTargetMet = true,
            ),
        )
    }

    private fun assertEventTypes(events: List<AnalyticsEventEntity>) {
        assertEquals(
            listOf(
                "activation",
                "session",
                "green_week",
                "tab_view",
                "set_log",
                "lesson_complete",
                "swap_open",
                "progress_viewed",
            ),
            events.map { it.type },
        )
    }

    private fun assertEventTimestamps(
        clock: IncrementingClock,
        events: List<AnalyticsEventEntity>,
    ) {
        val expectedOffsets =
            listOf(
                0L,
                1L,
                2L,
                3L,
                4L,
                5L,
                6L,
                7L,
            )
        expectedOffsets.forEachIndexed { index, offsetSeconds ->
            val expected = clock.initialInstant.plusSeconds(offsetSeconds).toEpochMilli()
            assertEquals(expected, events[index].timestamp)
        }
    }

    private fun assertEventPayloads(
        events: List<AnalyticsEventEntity>,
        deviceId: String,
    ) {
        assertHasDeviceId(events[0], deviceId)
        assertSessionProperties(events[1], deviceId)
        assertGreenWeekProperties(events[2], deviceId)
        assertTabViewProperties(events[3], deviceId)
        assertSetLogProperties(events[4], deviceId)
        assertLessonCompleteProperties(events[5], deviceId)
        assertSwapOpenProperties(events[6], deviceId)
        assertProgressViewedProperties(events[7], deviceId)
    }

    private fun assertHasDeviceId(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
    }

    private fun assertSessionProperties(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
        assertEquals(30, json.getInt("durationMinutes"))
    }

    private fun assertGreenWeekProperties(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
        assertEquals(5, json.getInt("weekIndex"))
        assertTrue(json.getBoolean("sustained"))
    }

    private fun assertTabViewProperties(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
        assertEquals("daily", json.getString("tabId"))
    }

    private fun assertSetLogProperties(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
        assertEquals("Trap-bar Deadlift", json.getString("exercise"))
        assertEquals(2, json.getInt("setNumber"))
        assertEquals(6, json.getInt("reps"))
        assertEquals(2, json.getInt("rir"))
        assertEquals(80.0, json.getDouble("weightKg"), 0.001)
        assertEquals(SetAdvice.AddWeightNow.analyticsValue, json.getString("advice"))
    }

    private fun assertLessonCompleteProperties(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
        assertEquals("foundation-baseline", json.getString("lessonId"))
    }

    private fun assertSwapOpenProperties(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
        assertEquals("barbell,dumbbell", json.getString("filters"))
    }

    private fun assertProgressViewedProperties(
        event: AnalyticsEventEntity,
        deviceId: String,
    ) {
        val json = JSONObject(event.propertiesJson ?: "{}")
        assertEquals(deviceId, json.getString("deviceId"))
        assertEquals(3.0, json.getDouble("workoutsPerWeek"), 0.001)
        assertTrue(json.getBoolean("workoutsTargetMet"))
        assertEquals(18.0, json.getDouble("totalSetsPerWeek"), 0.001)
        assertTrue(json.getBoolean("totalSetsTargetMet"))
        assertEquals(1.5, json.getDouble("meanRir"), 0.001)
        assertTrue(json.getBoolean("meanRirTargetMet"))
    }
}

private class IncrementingClock(
    val initialInstant: Instant = Instant.EPOCH,
    private val zoneId: ZoneId = ZoneId.of("UTC"),
) : Clock() {
    private var calls = 0L

    override fun getZone(): ZoneId = zoneId

    override fun withZone(zone: ZoneId): Clock = IncrementingClock(initialInstant, zone)

    override fun instant(): Instant {
        val instant = initialInstant.plusSeconds(calls)
        calls += 1
        return instant
    }
}
