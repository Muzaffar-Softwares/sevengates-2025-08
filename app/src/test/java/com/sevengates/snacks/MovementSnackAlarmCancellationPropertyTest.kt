package com.sevengates.snacks

import android.app.AlarmManager
import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.sevengates.data.MovementSnackConfig
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.AppDatabase
import com.sevengates.db.MovementSnack
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.shadows.ShadowAlarmManager.ScheduledAlarm

/**
 * Property-based tests for alarm cancellation.
 *
 * **Feature: movement-snack-alarm-timeline, Property 7: Disabling snacks cancels all alarms**
 * **Validates: Requirements 3.3**
 *
 * *For any* configuration change where enabled transitions from true to false,
 * all pending alarms SHALL be cancelled and no alarms SHALL remain scheduled.
 */
@RunWith(RobolectricTestRunner::class)
class MovementSnackAlarmCancellationPropertyTest {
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

    /**
     * Property-based test for alarm cancellation when disabling snacks.
     *
     * **Feature: movement-snack-alarm-timeline, Property 7: Disabling snacks cancels all alarms**
     * **Validates: Requirements 3.3**
     *
     * *For any* set of pending alarms, when movement snacks are disabled,
     * all alarms SHALL be cancelled.
     */
    @Test
    fun `Property 7 - Disabling snacks cancels all alarms - all pending alarms are cancelled`() =
        runTest {
            checkAll(100, Arb.int(1..10)) { snackCount ->
                resetState()
                // Given multiple pending snacks in the database
                val dao = db.movementSnackDao()
                val snackIds = mutableListOf<Long>()
                val shadowAlarmManager = Shadows.shadowOf(alarmManager)

                repeat(snackCount) { idx ->
                    val scheduledTime = System.currentTimeMillis() + ((idx + 1) * 30 * 60 * 1000L)
                    val snackId =
                        dao.insert(
                            MovementSnack(
                                scheduledAtEpochMillis = scheduledTime,
                            ),
                        )
                    snackIds.add(snackId)

                    // Schedule an alarm for each snack
                    MovementSnackAlarmScheduler.scheduleAlarm(context, snackId, scheduledTime)
                }

                // Verify alarms are scheduled by checking AlarmManager
                val scheduledAlarmsBefore = shadowAlarmManager.scheduledAlarms
                val scheduledIdsBefore = scheduledAlarmsBefore.mapNotNull { it.snackId() }
                scheduledIdsBefore.containsAll(snackIds) shouldBe true

                // When we cancel all alarms
                MovementSnackAlarmScheduler.cancelAllAlarms(context)

                // Then all alarms should be cancelled
                val scheduledAlarmsAfter = shadowAlarmManager.scheduledAlarms
                scheduledAlarmsAfter.none { it.snackId() in snackIds } shouldBe true
                scheduledAlarmsAfter.isEmpty() shouldBe true

                // Clean up database for next iteration
                snackIds.forEach { snackId ->
                    dao.markDone(snackId, System.currentTimeMillis())
                }
            }
        }

    /**
     * Property-based test verifying that cancelling all alarms doesn't affect processed snacks.
     *
     * **Feature: movement-snack-alarm-timeline, Property 7: Disabling snacks cancels all alarms**
     * **Validates: Requirements 3.3**
     *
     * *For any* mix of pending and processed snacks, cancelAllAlarms SHALL only
     * cancel alarms for pending snacks and not affect processed snacks.
     */
    @Test
    fun `Property 7 - Disabling snacks cancels all alarms - only pending alarms are cancelled`() =
        runTest {
            checkAll(100, Arb.int(1..5), Arb.int(1..5)) { pendingCount, processedCount ->
                resetState()
                val dao = db.movementSnackDao()
                val now = System.currentTimeMillis()
                val shadowAlarmManager = Shadows.shadowOf(alarmManager)

                // Given some pending snacks
                val pendingIds = mutableListOf<Long>()
                repeat(pendingCount) { idx ->
                    val scheduledTime = now + ((idx + 1) * 30 * 60 * 1000L)
                    val snackId =
                        dao.insert(
                            MovementSnack(
                                scheduledAtEpochMillis = scheduledTime,
                            ),
                        )
                    pendingIds.add(snackId)
                    MovementSnackAlarmScheduler.scheduleAlarm(context, snackId, scheduledTime)
                }

                // And some processed snacks (done)
                val processedIds = mutableListOf<Long>()
                repeat(processedCount) { idx ->
                    val scheduledTime = now - ((idx + 1) * 30 * 60 * 1000L)
                    val snackId =
                        dao.insert(
                            MovementSnack(
                                scheduledAtEpochMillis = scheduledTime,
                                doneAtEpochMillis = now - (idx * 30 * 60 * 1000L),
                            ),
                        )
                    processedIds.add(snackId)
                }

                val scheduledAlarmsBefore = shadowAlarmManager.scheduledAlarms
                scheduledAlarmsBefore.any { it.snackId() in pendingIds } shouldBe true

                // When we cancel all alarms
                MovementSnackAlarmScheduler.cancelAllAlarms(context)

                // Then all pending alarms should be cancelled
                val scheduledAlarmsAfter = shadowAlarmManager.scheduledAlarms
                scheduledAlarmsAfter.none { it.snackId() in pendingIds } shouldBe true

                // And processed snacks should still exist in database
                processedIds.forEach { snackId ->
                    val snack = dao.getById(snackId)
                    assertNotNull(snack)
                }

                // Clean up
                (pendingIds + processedIds).forEach { snackId ->
                    if (dao.getById(snackId)?.doneAtEpochMillis == null) {
                        dao.markDone(snackId, now)
                    }
                }
            }
        }

    /**
     * Property-based test verifying individual alarm cancellation.
     *
     * **Feature: movement-snack-alarm-timeline, Property 7: Disabling snacks cancels all alarms**
     * **Validates: Requirements 3.3**
     *
     * *For any* specific snack alarm, calling cancelAlarm SHALL remove only that alarm
     * and leave other alarms intact.
     */
    @Test
    fun `Property 7 - Disabling snacks cancels all alarms - individual alarm cancellation works`() =
        runTest {
            checkAll(100, Arb.int(3..10)) { totalCount ->
                resetState()
                val dao = db.movementSnackDao()
                val now = System.currentTimeMillis()
                val snackIds = mutableListOf<Long>()
                val shadowAlarmManager = Shadows.shadowOf(alarmManager)

                // Given multiple scheduled alarms
                repeat(totalCount) { idx ->
                    val scheduledTime = now + ((idx + 1) * 30 * 60 * 1000L)
                    val snackId =
                        dao.insert(
                            MovementSnack(
                                scheduledAtEpochMillis = scheduledTime,
                            ),
                        )
                    snackIds.add(snackId)
                    MovementSnackAlarmScheduler.scheduleAlarm(context, snackId, scheduledTime)
                }

                // When we cancel one specific alarm (the middle one)
                val targetIndex = totalCount / 2
                val targetSnackId = snackIds[targetIndex]
                val scheduledAlarmsBefore = shadowAlarmManager.scheduledAlarms
                scheduledAlarmsBefore.any { it.snackId() == targetSnackId } shouldBe true
                MovementSnackAlarmScheduler.cancelAlarm(context, targetSnackId)

                // Then only that alarm should be cancelled
                val remainingAlarms = shadowAlarmManager.scheduledAlarms
                remainingAlarms.any { it.snackId() == targetSnackId } shouldBe false
                (remainingAlarms.size < scheduledAlarmsBefore.size) shouldBe true

                // Clean up
                snackIds.forEach { snackId ->
                    dao.markDone(snackId, now)
                }
                MovementSnackAlarmScheduler.cancelAllAlarms(context)
            }
        }

    /**
     * Property-based test verifying that disabling snacks prevents new alarms.
     *
     * **Feature: movement-snack-alarm-timeline, Property 7: Disabling snacks cancels all alarms**
     * **Validates: Requirements 3.3**
     *
     * *For any* configuration with enabled=false, scheduleNextSnack SHALL return null
     * and not schedule any alarm.
     */
    @Test
    fun `Property 7 - Disabling snacks cancels all alarms - disabled config prevents scheduling`() =
        runTest {
            checkAll(100, Arb.long(0L..1000000L)) { fromMillis ->
                resetState()
                // Given movement snacks are disabled
                val prefs = PreferencesRepository(context)
                val disabledConfig =
                    MovementSnackConfig(
                        enabled = false,
                        activeDaysBitmask = 0b1111111,
                        startHour = 9,
                        endHour = 18,
                        soundUri = null,
                    )
                prefs.updateMovementSnackConfig(disabledConfig)

                val shadowAlarmManager = Shadows.shadowOf(alarmManager)
                val alarmCountBefore = shadowAlarmManager.scheduledAlarms.size

                // When we try to schedule the next snack
                val now = System.currentTimeMillis()
                val snackId = MovementSnackAlarmScheduler.scheduleNextSnack(context, now + fromMillis)

                // Then no snack should be created
                snackId shouldBe null

                // And no new alarm should be scheduled
                val alarmCountAfter = shadowAlarmManager.scheduledAlarms.size
                alarmCountAfter shouldBe alarmCountBefore
            }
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
    }
}
