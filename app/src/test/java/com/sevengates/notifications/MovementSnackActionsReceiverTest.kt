package com.sevengates.notifications

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.ListenableWorker
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
class MovementSnackActionsReceiverTest {
    private lateinit var context: Context
    private lateinit var receiver: MovementSnackActionsReceiver

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        receiver = MovementSnackActionsReceiver()
        val config =
            Configuration.Builder()
                .setMinimumLoggingLevel(android.util.Log.DEBUG)
                .setExecutor(SynchronousExecutor())
                .setTaskExecutor(SynchronousExecutor())
                .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
        DatabaseProvider.get(context).clearAllTables()
    }

    @Test
    fun `DONE marks snack done and SNOOZE twice marks missed`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        runActionWork(id, MovementSnackActionsReceiver.ACTION_SNOOZE, now)
        val afterSnooze1 = dao.getById(id)!!
        assertNotNull(afterSnooze1)
        // scheduledAt should be > now
        assert(afterSnooze1.scheduledAtEpochMillis > now)
        assertEquals(null, afterSnooze1.missedAtEpochMillis)

        // Second snooze should mark missed
        runActionWork(id, MovementSnackActionsReceiver.ACTION_SNOOZE, now + 1_000)
        val afterSnooze2 = dao.getById(id)!!
        assertNotNull(afterSnooze2.missedAtEpochMillis)

        // Done should mark doneAt when applied to a new snack
        val id2 = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now))
        runActionWork(id2, MovementSnackActionsReceiver.ACTION_DONE, now + 2_000)
        val afterDone = dao.getById(id2)!!
        assertNotNull(afterDone.doneAtEpochMillis)
    }

    @Test
    fun `DISMISS marks dismissed and schedules next snack`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        runActionWork(id, MovementSnackActionsReceiver.ACTION_DISMISS, now)

        val after = dao.getById(id)!!
        assertNotNull(after.dismissedAtEpochMillis)

        val nextSnack = dao.getLatest()!!
        assert(nextSnack.id != id)
        assertEquals(null, nextSnack.doneAtEpochMillis)
        assertEquals(null, nextSnack.missedAtEpochMillis)
        assertEquals(null, nextSnack.dismissedAtEpochMillis)

        val workManager = WorkManager.getInstance(context)
        val workName = com.sevengates.snacks.MovementSnackScheduler.uniqueWorkNameFor(nextSnack.id)
        val infos = workManager.getWorkInfosForUniqueWork(workName).get()
        assert(infos.any { it.state == WorkInfo.State.ENQUEUED })
    }

    @Test
    fun `repeat DONE does not enqueue multiple next snacks`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        runActionWork(id, MovementSnackActionsReceiver.ACTION_DONE, now)
        val nextSnack = dao.getLatest()!!
        assert(nextSnack.id != id)

        runActionWork(id, MovementSnackActionsReceiver.ACTION_DONE, now + 2_000)
        val afterDuplicate = dao.getLatest()!!
        assertEquals(nextSnack.id, afterDuplicate.id)
    }

    @Test
    fun `repeat DISMISS does not enqueue multiple next snacks`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        runActionWork(id, MovementSnackActionsReceiver.ACTION_DISMISS, now)
        val nextSnack = dao.getLatest()!!
        assert(nextSnack.id != id)

        runActionWork(id, MovementSnackActionsReceiver.ACTION_DISMISS, now + 2_000)
        val afterDuplicate = dao.getLatest()!!
        assertEquals(nextSnack.id, afterDuplicate.id)
    }

    @Test
    fun `retry SNOOZE after miss does not enqueue multiple next snacks`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        runActionWork(id, MovementSnackActionsReceiver.ACTION_SNOOZE, now)
        runActionWork(id, MovementSnackActionsReceiver.ACTION_SNOOZE, now + 2_000)
        val missedSnack = dao.getById(id)!!
        assertNotNull(missedSnack.missedAtEpochMillis)
        val nextSnack = dao.getLatest()!!
        assert(nextSnack.id != id)

        runActionWork(id, MovementSnackActionsReceiver.ACTION_SNOOZE, now + 4_000)
        val afterDuplicate = dao.getLatest()!!
        assertEquals(nextSnack.id, afterDuplicate.id)
    }

    @Test
    fun `receiver enqueues action work`() {
        val id = 77L
        val intent =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_DONE
                putExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, id)
            }
        receiver.onReceive(context, intent)
        val workName = MovementSnackActionWorker.uniqueWorkNameFor(id)
        val infos =
            WorkManager
                .getInstance(context)
                .getWorkInfosForUniqueWork(workName)
                .get(5, TimeUnit.SECONDS)
        assert(infos.isNotEmpty())
    }

    private fun runActionWork(
        snackId: Long,
        action: String,
        triggeredAtMillis: Long,
    ) {
        val worker =
            TestListenableWorkerBuilder<MovementSnackActionWorker>(context)
                .setInputData(
                    workDataOf(
                        MovementSnackActionWorker.KEY_SNACK_ID to snackId,
                        MovementSnackActionWorker.KEY_ACTION to action,
                        MovementSnackActionWorker.KEY_TRIGGERED_AT to triggeredAtMillis,
                    ),
                )
                .build()
        val result = worker.startWork().get(5, TimeUnit.SECONDS)
        assert(result is ListenableWorker.Result.Success)
    }
}
