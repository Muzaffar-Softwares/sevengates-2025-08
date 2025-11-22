package com.sevengates.notifications

import android.content.Context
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
import com.sevengates.snacks.MovementSnackScheduler
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
class MovementSnackActionsReceiverCancelTest {
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        val config =
            Configuration.Builder()
                .setMinimumLoggingLevel(android.util.Log.DEBUG)
                .setExecutor(SynchronousExecutor())
                .setTaskExecutor(SynchronousExecutor())
                .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    @Test
    fun `DONE schedules next snack (follow-up replaced)`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now))

        MovementSnackScheduler.enqueueSnack(
            context = context,
            snackId = id,
            showAtEpochMillis = now,
            followUpDelayMillis = 60_000L,
            existingPolicy = androidx.work.ExistingWorkPolicy.REPLACE,
        )

        val workManager = WorkManager.getInstance(context)
        val workName = MovementSnackScheduler.uniqueWorkNameFor(id)
        val infos =
            workManager
                .getWorkInfosForUniqueWork(workName)
                .get(10, TimeUnit.SECONDS)
        assert(infos.isNotEmpty())

        val worker =
            TestListenableWorkerBuilder<MovementSnackActionWorker>(context)
                .setInputData(
                    workDataOf(
                        MovementSnackActionWorker.KEY_SNACK_ID to id,
                        MovementSnackActionWorker.KEY_ACTION to MovementSnackActionsReceiver.ACTION_DONE,
                        MovementSnackActionWorker.KEY_TRIGGERED_AT to now,
                    ),
                )
                .build()
        val result = worker.startWork().get(5, TimeUnit.SECONDS)
        assert(result is ListenableWorker.Result.Success)

        val after =
            workManager
                .getWorkInfosForUniqueWork(workName)
                .get(10, TimeUnit.SECONDS)
        // Original work should be cancelled or finished
        assert(after.none { it.state == WorkInfo.State.ENQUEUED })

        val nextSnack = dao.getLatest()!!
        assert(nextSnack.id != id)

        val nextWorkName = MovementSnackScheduler.uniqueWorkNameFor(nextSnack.id)
        val nextInfos =
            workManager
                .getWorkInfosForUniqueWork(nextWorkName)
                .get(10, TimeUnit.SECONDS)
        // Next snack should be enqueued after marking done
        assert(nextInfos.any { it.state == WorkInfo.State.ENQUEUED })
    }
}
