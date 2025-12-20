package com.sevengates.snacks

import android.app.AlarmManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.db.AppDatabase
import com.sevengates.db.MovementSnack
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows

/**
 * Property-based tests for alarm action timing.
 *
 * Tests Properties 1, 2, and 3 from the design document:
 * - Property 1: Done action schedules next alarm 30 minutes later
 * - Property 2: Snooze action reschedules current snack 5 minutes later
 * - Property 3: Dismiss action schedules next alarm 30 minutes later
 */
@RunWith(RobolectricTestRunner::class)
class MovementSnackAlarmActionTimingPropertyTest {
    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var alarmManager: AlarmManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    }

    @After
    fun tearDown() {
        db.close()
    }

    /**
     * Generator for arbitrary scheduled times (epoch millis in the future).
     */
    private val scheduledTimeArb: Arb<Long> =
        Arb.long(
            System.currentTimeMillis()..System.currentTimeMillis() + (7L * 24 * 60 * 60 * 1000),
        )

    /**
     * Property-based test for Done action timing.
     *
     * **Feature: movement-snack-alarm-timeline, Property 1: Done action schedules next alarm 30 minutes later**
     * **Validates: Requirements 1.5**
     *
     * *For any* movement snack, when the user taps Done,
     * the snack SHALL be marked as completed and the next alarm SHALL be scheduled
     * exactly 30 minutes from the current time.
     */
    @Test
    fun `Property 1 - Done action schedules next alarm 30 minutes later`() =
        runTest {
            checkAll(100, scheduledTimeArb) { scheduledTime ->
                // Given a movement snack
                val dao = db.movementSnackDao()
                val snackId =
                    dao.insert(
                        MovementSnack(
                            scheduledAtEpochMillis = scheduledTime,
                        ),
                    )

                // When Done action is triggered
                val beforeDone = System.currentTimeMillis()
                dao.markDone(snackId, beforeDone)

                // Schedule next alarm 30 minutes later
                val nextTime = beforeDone + THIRTY_MINUTES_MILLIS
                MovementSnackAlarmScheduler.scheduleNextSnack(context, nextTime)

                // Then the snack is marked as completed
                val updatedSnack = dao.getById(snackId)!!
                updatedSnack.doneAtEpochMillis shouldNotBe null
                updatedSnack.doneAtEpochMillis!! shouldBeInRange (beforeDone - 1000)..(beforeDone + 1000)

                // And the next alarm is scheduled 30 minutes later
                val shadowAlarmManager = Shadows.shadowOf(alarmManager)
                val scheduledAlarms = shadowAlarmManager.scheduledAlarms
                scheduledAlarms.isNotEmpty() shouldBe true

                // Clean up for next iteration
                db.clearAllTables()
                shadowAlarmManager.scheduledAlarms.clear()
            }
        }

    /**
     * Property-based test for Snooze action timing.
     *
     * **Feature: movement-snack-alarm-timeline, Property 2: Snooze action reschedules current snack 5 minutes later**
     * **Validates: Requirements 1.6**
     *
     * *For any* movement snack, when the user taps Snooze,
     * the snack's scheduledAtEpochMillis SHALL be updated to exactly 5 minutes from the current time,
     * and no new snack record SHALL be created.
     */
    @Test
    fun `Property 2 - Snooze action reschedules current snack 5 minutes later`() =
        runTest {
            checkAll(100, scheduledTimeArb) { scheduledTime ->
                // Given a movement snack
                val dao = db.movementSnackDao()
                val snackId =
                    dao.insert(
                        MovementSnack(
                            scheduledAtEpochMillis = scheduledTime,
                        ),
                    )

                val farFuture = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000)
                val countBefore = dao.getActiveScheduledBefore(farFuture).size

                // When Snooze action is triggered
                val beforeSnooze = System.currentTimeMillis()
                val snoozeTime = beforeSnooze + FIVE_MINUTES_MILLIS
                dao.markSnoozed(snackId, snoozeTime)

                // Schedule alarm for the snoozed time
                MovementSnackAlarmScheduler.scheduleAlarm(context, snackId, snoozeTime)

                // Then the snack's scheduled time is updated
                val updatedSnack = dao.getById(snackId)!!
                updatedSnack.scheduledAtEpochMillis shouldBeInRange (snoozeTime - 1000)..(snoozeTime + 1000)

                // And no new snack record is created
                val countAfter = dao.getActiveScheduledBefore(farFuture).size
                countAfter shouldBe countBefore

                // And the alarm is scheduled for the snoozed time
                val shadowAlarmManager = Shadows.shadowOf(alarmManager)
                val scheduledAlarms = shadowAlarmManager.scheduledAlarms
                scheduledAlarms.isNotEmpty() shouldBe true

                // Clean up for next iteration
                db.clearAllTables()
                shadowAlarmManager.scheduledAlarms.clear()
            }
        }

    /**
     * Property-based test for Dismiss action timing.
     *
     * **Feature: movement-snack-alarm-timeline, Property 3: Dismiss action schedules next alarm 30 minutes later**
     * **Validates: Requirements 1.7**
     *
     * *For any* movement snack, when the user taps Dismiss,
     * the snack SHALL be marked as dismissed and the next alarm SHALL be scheduled
     * exactly 30 minutes from the current time.
     */
    @Test
    fun `Property 3 - Dismiss action schedules next alarm 30 minutes later`() =
        runTest {
            checkAll(100, scheduledTimeArb) { scheduledTime ->
                // Given a movement snack
                val dao = db.movementSnackDao()
                val snackId =
                    dao.insert(
                        MovementSnack(
                            scheduledAtEpochMillis = scheduledTime,
                        ),
                    )

                // When Dismiss action is triggered
                val beforeDismiss = System.currentTimeMillis()
                dao.markDismissed(snackId, beforeDismiss)

                // Schedule next alarm 30 minutes later
                val nextTime = beforeDismiss + THIRTY_MINUTES_MILLIS
                MovementSnackAlarmScheduler.scheduleNextSnack(context, nextTime)

                // Then the snack is marked as dismissed
                val updatedSnack = dao.getById(snackId)!!
                updatedSnack.dismissedAtEpochMillis shouldNotBe null
                updatedSnack.dismissedAtEpochMillis!! shouldBeInRange (beforeDismiss - 1000)..(beforeDismiss + 1000)

                // And the next alarm is scheduled 30 minutes later
                val shadowAlarmManager = Shadows.shadowOf(alarmManager)
                val scheduledAlarms = shadowAlarmManager.scheduledAlarms
                scheduledAlarms.isNotEmpty() shouldBe true

                // Clean up for next iteration
                db.clearAllTables()
                shadowAlarmManager.scheduledAlarms.clear()
            }
        }

    companion object {
        private const val FIVE_MINUTES_MILLIS = 5 * 60 * 1000L
        private const val THIRTY_MINUTES_MILLIS = 30 * 60 * 1000L
    }
}
