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
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowAlarmManager.ScheduledAlarm

/**
 * Property-based checks for abandoned alarm handling.
 *
 * **Feature: movement-snack-alarm-timeline, Property 10: Abandoning the alarm screen reschedules the snack**
 * **Validates: Requirements 1.10**
 *
 * Ensures that closing the alarm screen without choosing Done/Snooze/Dismiss
 * automatically requeues the snack so alarms continue firing.
 */
@RunWith(RobolectricTestRunner::class)
class MovementSnackAlarmAbandonmentPropertyTest {
    private lateinit var context: Context
    private lateinit var db: AppDatabase
    private lateinit var alarmManager: AlarmManager

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        db =
            Room
                .inMemoryDatabaseBuilder(context, AppDatabase::class.java)
                .allowMainThreadQueries()
                .build()
        MovementSnackAlarmScheduler.databaseOverride = db
        resetState()
    }

    @After
    fun tearDown() {
        resetState()
        MovementSnackAlarmScheduler.databaseOverride = null
        db.close()
    }

    @Test
    fun `Property 10 - Abandoning alarm screen reschedules snack after five minutes`() =
        runTest {
            val now = System.currentTimeMillis()
            val dao = db.movementSnackDao()
            val snackId =
                dao.insert(
                    MovementSnack(
                        scheduledAtEpochMillis = now,
                    ),
                )
            val shadowAlarmManager = Shadows.shadowOf(alarmManager)

            val rescheduledAt =
                MovementSnackAlarmActivity.rescheduleAbandonedSnack(
                    context = context,
                    snackId = snackId,
                    nowProvider = { now },
                    database = db,
                )

            rescheduledAt shouldNotBe null
            val expectedSnooze = now + FIVE_MINUTES_MILLIS
            val updatedSnack = dao.getById(snackId)!!
            updatedSnack.scheduledAtEpochMillis shouldBeInRange (expectedSnooze - 1000)..(expectedSnooze + 1000)
            shadowAlarmManager.scheduledAlarms.any { it.snackId() == snackId } shouldBe true
        }

    @Test
    fun `Property 10 - Resolved snacks are not rescheduled when alarm screen closes`() =
        runTest {
            val now = System.currentTimeMillis()
            val dao = db.movementSnackDao()
            val snackId =
                dao.insert(
                    MovementSnack(
                        scheduledAtEpochMillis = now,
                    ),
                )
            dao.markDone(snackId, now)
            val shadowAlarmManager = Shadows.shadowOf(alarmManager)

            val rescheduledAt =
                MovementSnackAlarmActivity.rescheduleAbandonedSnack(
                    context = context,
                    snackId = snackId,
                    nowProvider = { now },
                    database = db,
                )

            rescheduledAt shouldBe null
            shadowAlarmManager.scheduledAlarms.any { it.snackId() == snackId } shouldBe false
        }

    private fun resetState() {
        db.clearAllTables()
        val shadowAlarmManager = Shadows.shadowOf(alarmManager)
        shadowAlarmManager.scheduledAlarms.clear()
    }

    private fun ScheduledAlarm.snackId(): Long? =
        operation
            ?.let { Shadows.shadowOf(it).savedIntent }
            ?.getLongExtra(SNACK_ID_EXTRA, -1L)
            ?.takeIf { it != -1L }

    private companion object {
        const val SNACK_ID_EXTRA = "snack_id"
        const val FIVE_MINUTES_MILLIS = 5 * 60 * 1000L
    }
}
