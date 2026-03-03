package com.sevengates.snacks

import android.app.AlarmManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.sevengates.data.MovementSnackConfig
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager.ScheduledAlarm

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AlarmRecoveryManagerTest {
    private lateinit var context: Context
    private lateinit var prefs: PreferencesRepository
    private lateinit var alarmManager: AlarmManager
    private val shadowAlarmManager by lazy { Shadows.shadowOf(alarmManager) }

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        prefs = PreferencesRepository(context)
        alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        resetState()
    }

    @After
    fun tearDown() {
        resetState()
    }

    @Test
    fun `ensureAlarmScheduled does nothing when snacks are disabled`() =
        runBlocking {
            // Given snacks are disabled
            prefs.updateMovementSnackConfig(
                MovementSnackConfig(
                    enabled = false,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 17,
                ),
            )

            // When we ensure alarm is scheduled
            AlarmRecoveryManager.ensureAlarmScheduled(context)

            // Then no snack should be created
            val db = DatabaseProvider.get(context)
            val dao = db.movementSnackDao()
            val latest = dao.getLatest()
            assertNull("No snack should be created when disabled", latest)
            assertTrue("No alarms should be scheduled when disabled", shadowAlarmManager.scheduledAlarms.isEmpty())
        }

    @Test
    fun `ensureAlarmScheduled schedules alarm when no pending alarm exists`() =
        runBlocking {
            // Given snacks are enabled
            prefs.updateMovementSnackConfig(
                MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 17,
                ),
            )

            // And no pending alarms exist
            val db = DatabaseProvider.get(context)
            val dao = db.movementSnackDao()

            // When we ensure alarm is scheduled
            AlarmRecoveryManager.ensureAlarmScheduled(context)

            // Then a new snack should be created
            val latest = dao.getLatest()
            assertNotNull("A snack should be created", latest)
            assert(latest!!.scheduledAtEpochMillis > System.currentTimeMillis()) {
                "Snack should be scheduled in the future"
            }
        }

    @Test
    fun `ensureAlarmScheduled falls back to inexact alarm when exact alarms are unavailable`() =
        runBlocking {
            prefs.updateMovementSnackConfig(
                MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 17,
                ),
            )
            MovementSnackAlarmScheduler.canScheduleExactAlarmsOverride = false

            AlarmRecoveryManager.ensureAlarmScheduled(context)

            val scheduledAlarms = shadowAlarmManager.scheduledAlarms
            assertEquals("One fallback alarm should be scheduled", 1, scheduledAlarms.size)
            assertNull(
                "Fallback should not use AlarmClockInfo exact alarm API",
                scheduledAlarms.single().alarmClockInfo,
            )
        }

    @Test
    fun `ensureAlarmScheduled re-registers next pending alarm`() =
        runBlocking {
            // Given snacks are enabled
            prefs.updateMovementSnackConfig(
                MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 17,
                ),
            )

            // And two pending alarms already exist
            val db = DatabaseProvider.get(context)
            val dao = db.movementSnackDao()
            val futureTime = System.currentTimeMillis() + (60 * 60 * 1000) // 1 hour from now
            val earlierTime = System.currentTimeMillis() + (30 * 60 * 1000) // 30 minutes from now
            val laterSnackId =
                dao.insert(
                    MovementSnack(
                        scheduledAtEpochMillis = futureTime,
                    ),
                )
            val earlierSnackId =
                dao.insert(
                    MovementSnack(
                        scheduledAtEpochMillis = earlierTime,
                    ),
                )

            // When we ensure alarm is scheduled
            AlarmRecoveryManager.ensureAlarmScheduled(context)

            // Then the earliest pending snack should be scheduled without creating a new one
            val scheduledAlarms = shadowAlarmManager.scheduledAlarms
            assertEquals("Only one alarm should be scheduled", 1, scheduledAlarms.size)
            val scheduledAlarm = scheduledAlarms.single()
            val alarmClockInfo = scheduledAlarm.alarmClockInfo
            assertNotNull("Alarm clock info should be present", alarmClockInfo)
            assertEquals(
                "Should schedule the next upcoming snack",
                earlierSnackId,
                scheduledAlarm.snackId(),
            )
            assertEquals(
                "Alarm time should match the pending snack schedule",
                earlierTime,
                alarmClockInfo!!.triggerTime,
            )
            val latest = dao.getLatest()
            assertNotNull("Latest snack should exist", latest)
            assertEquals(
                "Should not create a new snack record",
                earlierSnackId, // highest ID belongs to the last inserted snack
                latest!!.id,
            )
            val farFuture = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000)
            val activeSnacks = dao.getActiveScheduledBefore(farFuture)
            assertEquals("No new snacks should be added", 2, activeSnacks.size)
            val activeIds = activeSnacks.map { it.id }
            assertTrue(activeIds.containsAll(listOf(earlierSnackId, laterSnackId)))
        }

    @Test
    fun `ensureAlarmScheduled schedules new alarm when only past alarms exist`() =
        runBlocking {
            // Given snacks are enabled
            prefs.updateMovementSnackConfig(
                MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 17,
                ),
            )

            // And only past alarms exist
            val db = DatabaseProvider.get(context)
            val dao = db.movementSnackDao()
            val pastTime = System.currentTimeMillis() - (60 * 60 * 1000) // 1 hour ago
            dao.insert(
                MovementSnack(
                    scheduledAtEpochMillis = pastTime,
                ),
            )

            // When we ensure alarm is scheduled
            AlarmRecoveryManager.ensureAlarmScheduled(context)

            // Then a new future snack should be created
            val now = System.currentTimeMillis()
            val farFuture = now + (365L * 24 * 60 * 60 * 1000)
            val activeSnacks = dao.getActiveScheduledBefore(farFuture)
            val futureSnacks = activeSnacks.filter { it.scheduledAtEpochMillis > now }

            assertEquals("Should have one future snack", 1, futureSnacks.size)
            assert(futureSnacks[0].scheduledAtEpochMillis > now) {
                "New snack should be scheduled in the future"
            }
        }

    @Test
    fun `ensureAlarmScheduled ignores completed snacks`() =
        runBlocking {
            // Given snacks are enabled
            prefs.updateMovementSnackConfig(
                MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 17,
                ),
            )

            // And a completed snack exists in the future (edge case)
            val db = DatabaseProvider.get(context)
            val dao = db.movementSnackDao()
            val futureTime = System.currentTimeMillis() + (60 * 60 * 1000)
            val completedSnackId =
                dao.insert(
                    MovementSnack(
                        scheduledAtEpochMillis = futureTime,
                        doneAtEpochMillis = System.currentTimeMillis(),
                    ),
                )

            // When we ensure alarm is scheduled
            AlarmRecoveryManager.ensureAlarmScheduled(context)

            // Then a new snack should be created (completed snacks are not active)
            val now = System.currentTimeMillis()
            val farFuture = now + (365L * 24 * 60 * 60 * 1000)
            val activeSnacks = dao.getActiveScheduledBefore(farFuture)
            val futureSnacks = activeSnacks.filter { it.scheduledAtEpochMillis > now }

            assertEquals("Should have one future active snack", 1, futureSnacks.size)
            assert(futureSnacks[0].id != completedSnackId) {
                "Should be a new snack, not the completed one"
            }
        }

    private fun resetState() {
        val db = DatabaseProvider.get(context)
        db.clearAllTables()
        MovementSnackAlarmScheduler.canScheduleExactAlarmsOverride = null
        shadowAlarmManager.scheduledAlarms.clear()
    }

    @Suppress("DEPRECATION")
    private fun ScheduledAlarm.snackId(): Long? =
        operation
            ?.let { Shadows.shadowOf(it).savedIntent }
            ?.getLongExtra(MovementSnackAlarmReceiver.EXTRA_SNACK_ID, -1L)
            ?.takeIf { it != -1L }
}
