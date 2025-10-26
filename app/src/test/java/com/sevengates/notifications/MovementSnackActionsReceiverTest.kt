package com.sevengates.notifications

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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
                .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    @Test
    fun `DONE marks snack done and SNOOZE twice marks missed`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        // First snooze schedules in future
        val snooze1 =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_SNOOZE
                putExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, id)
            }
        receiver.onReceive(context, snooze1)
        val afterSnooze1 = dao.getById(id)!!
        assertNotNull(afterSnooze1)
        // scheduledAt should be > now
        assert(afterSnooze1.scheduledAtEpochMillis > now)
        assertEquals(null, afterSnooze1.missedAtEpochMillis)

        // Second snooze should mark missed
        val snooze2 =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_SNOOZE
                putExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, id)
            }
        receiver.onReceive(context, snooze2)
        val afterSnooze2 = dao.getById(id)!!
        assertNotNull(afterSnooze2.missedAtEpochMillis)

        // Done should mark doneAt when applied to a new snack
        val id2 = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now))
        val done =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_DONE
                putExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, id2)
            }
        receiver.onReceive(context, done)
        val afterDone = dao.getById(id2)!!
        assertNotNull(afterDone.doneAtEpochMillis)
    }

    @Test
    fun `DISMISS marks dismissed and schedules next snack`() {
        val config =
            Configuration.Builder()
                .setMinimumLoggingLevel(android.util.Log.DEBUG)
                .setExecutor(SynchronousExecutor())
                .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)

        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        val dismiss =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_DISMISS
                putExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, id)
            }
        receiver.onReceive(context, dismiss)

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
}
