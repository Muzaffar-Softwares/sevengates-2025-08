package com.sevengates.snacks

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
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class AlarmRecoveryManagerTest {
    private lateinit var context: Context
    private lateinit var prefs: PreferencesRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        prefs = PreferencesRepository(context)
    }

    @After
    fun tearDown() {
        val db = DatabaseProvider.get(context)
        db.clearAllTables()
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
    fun `ensureAlarmScheduled does not schedule when pending alarm exists`() =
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

            // And a pending alarm already exists
            val db = DatabaseProvider.get(context)
            val dao = db.movementSnackDao()
            val futureTime = System.currentTimeMillis() + (60 * 60 * 1000) // 1 hour from now
            val existingSnackId =
                dao.insert(
                    MovementSnack(
                        scheduledAtEpochMillis = futureTime,
                    ),
                )

            // When we ensure alarm is scheduled
            AlarmRecoveryManager.ensureAlarmScheduled(context)

            // Then no new snack should be created
            val latest = dao.getLatest()
            assertNotNull("Latest snack should exist", latest)
            assertEquals(
                "Should be the same snack we created",
                existingSnackId,
                latest!!.id,
            )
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
}
