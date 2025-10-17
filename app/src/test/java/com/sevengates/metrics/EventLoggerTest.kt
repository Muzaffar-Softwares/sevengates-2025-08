package com.sevengates.metrics

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.analytics.AnalyticsEventDao
import com.sevengates.db.analytics.AnalyticsEventEntity
import com.sevengates.domain.logger.SetAdvice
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

        val events = dao.getAllOrderedById()
        assertEquals(listOf("activation", "session", "green_week", "tab_view", "set_log"), events.map { it.type })

        val activation = events[0]
        val session = events[1]
        val greenWeek = events[2]
        val tabView = events[3]
        val setLog = events[4]

        val expectedActivationTimestamp = clock.initialInstant.toEpochMilli()
        val expectedSessionTimestamp = clock.initialInstant.plusSeconds(1).toEpochMilli()
        val expectedGreenWeekTimestamp = clock.initialInstant.plusSeconds(2).toEpochMilli()
        val expectedTabViewTimestamp = clock.initialInstant.plusSeconds(3).toEpochMilli()
        val expectedSetLogTimestamp = clock.initialInstant.plusSeconds(4).toEpochMilli()

        assertEquals(expectedActivationTimestamp, activation.timestamp)
        assertEquals(expectedSessionTimestamp, session.timestamp)
        assertEquals(expectedGreenWeekTimestamp, greenWeek.timestamp)
        assertEquals(expectedTabViewTimestamp, tabView.timestamp)
        assertEquals(expectedSetLogTimestamp, setLog.timestamp)

        assertHasDeviceId(activation, logger.deviceId)
        assertSessionProperties(session, logger.deviceId)
        assertGreenWeekProperties(greenWeek, logger.deviceId)
        assertTabViewProperties(tabView, logger.deviceId)
        assertSetLogProperties(setLog, logger.deviceId)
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
