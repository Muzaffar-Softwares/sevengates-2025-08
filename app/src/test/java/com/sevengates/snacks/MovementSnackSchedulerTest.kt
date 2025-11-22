package com.sevengates.snacks

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.ExistingWorkPolicy
import androidx.work.ListenableWorker
import androidx.work.WorkManager
import androidx.work.impl.WorkManagerImpl
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestDriver
import androidx.work.testing.TestListenableWorkerBuilder
import androidx.work.testing.WorkManagerTestInitHelper
import androidx.work.workDataOf
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import com.sevengates.notifications.MovementSnackNotificationManager
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class MovementSnackSchedulerTest {
    private lateinit var context: Context
    private lateinit var workManager: WorkManager
    private lateinit var testDriver: TestDriver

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
        workManager = WorkManager.getInstance(context)
        testDriver = WorkManagerTestInitHelper.getTestDriver(context)!!
    }

    @Test
    fun `enqueue and follow-up marks snack as missed`() {
        val db = DatabaseProvider.get(context)
        val dao = db.movementSnackDao()
        val now = 1_700_000_000_000L
        val snackId =
            dao.insert(
                MovementSnack(
                    id = 0,
                    scheduledAtEpochMillis = now - 60_000,
                    doneAtEpochMillis = null,
                    missedAtEpochMillis = null,
                ),
            )

        val (showId, followId) =
            MovementSnackScheduler.enqueueSnack(
                context = context,
                snackId = snackId,
                showAtEpochMillis = now,
                followUpDelayMillis = 1_000L, // 1s for test
                existingPolicy = ExistingWorkPolicy.REPLACE,
            )

        assertNotNull(showId)
        assertNotNull(followId)

        val showWorker =
            TestListenableWorkerBuilder<ShowSnackWorker>(context)
                .setInputData(workDataOf(MovementSnackScheduler.KEY_SNACK_ID to snackId))
                .build()
        val showResult = showWorker.startWork().get(10, TimeUnit.SECONDS)
        assert(showResult is ListenableWorker.Result.Success)

        val followWorker =
            TestListenableWorkerBuilder<FollowUpSnackWorker>(context)
                .setInputData(workDataOf(MovementSnackScheduler.KEY_SNACK_ID to snackId))
                .build()
        val followResult = followWorker.startWork().get(10, TimeUnit.SECONDS)
        assert(followResult is ListenableWorker.Result.Success)

        val reloaded = dao.getById(snackId)
        assertNotNull(reloaded)
        assertNotNull(reloaded!!.missedAtEpochMillis)
    }

    @Test
    fun `follow-up does not overwrite dismissed snack`() {
        val db = DatabaseProvider.get(context)
        val dao = db.movementSnackDao()
        val now = 1_700_000_000_000L
        val dismissedAt = now - 30_000
        val snackId =
            dao.insert(
                MovementSnack(
                    id = 0,
                    scheduledAtEpochMillis = now - 60_000,
                    doneAtEpochMillis = null,
                    missedAtEpochMillis = null,
                    dismissedAtEpochMillis = dismissedAt,
                ),
            )

        val followWorker =
            TestListenableWorkerBuilder<FollowUpSnackWorker>(context)
                .setInputData(workDataOf(MovementSnackScheduler.KEY_SNACK_ID to snackId))
                .build()

        val followResult = followWorker.startWork().get(10, TimeUnit.SECONDS)
        assert(followResult is ListenableWorker.Result.Success)

        val reloaded = dao.getById(snackId)
        assertNotNull(reloaded)
        assertEquals(dismissedAt, reloaded!!.dismissedAtEpochMillis)
        assertNull(reloaded.missedAtEpochMillis)
    }

    @Test
    fun `follow-up delay waits for show delay`() {
        val db = DatabaseProvider.get(context)
        val dao = db.movementSnackDao()
        val base = System.currentTimeMillis()
        val showDelayMillis = TimeUnit.MINUTES.toMillis(30)
        val followUpDelayMillis = TimeUnit.MINUTES.toMillis(30)
        val snackId =
            dao.insert(
                MovementSnack(
                    id = 0,
                    scheduledAtEpochMillis = base,
                    doneAtEpochMillis = null,
                    missedAtEpochMillis = null,
                ),
            )

        val (showId, followId) =
            MovementSnackScheduler.enqueueSnack(
                context = context,
                snackId = snackId,
                showAtEpochMillis = base + showDelayMillis,
                followUpDelayMillis = followUpDelayMillis,
                existingPolicy = ExistingWorkPolicy.REPLACE,
            )

        val impl = workManager as WorkManagerImpl
        val workDao = impl.workDatabase.workSpecDao()
        val showSpec = workDao.getWorkSpec(showId.toString())
        val followSpec = workDao.getWorkSpec(followId.toString())

        assertNotNull(showSpec)
        assertNotNull(followSpec)

        val expectedFollowInitialDelay = showSpec!!.initialDelay + followUpDelayMillis
        assertEquals(expectedFollowInitialDelay, followSpec!!.initialDelay)
    }

    @Test
    fun `show worker posts notification`() {
        val db = DatabaseProvider.get(context)
        val dao = db.movementSnackDao()
        val now = 1_700_000_000_000L
        val snackId =
            dao.insert(
                MovementSnack(
                    id = 0,
                    scheduledAtEpochMillis = now,
                    doneAtEpochMillis = null,
                    missedAtEpochMillis = null,
                ),
            )

        // Ensure notification channel exists on O+
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            val channel =
                NotificationChannel(
                    MovementSnackNotificationManager.CHANNEL_ID,
                    "Movement Snacks",
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            mgr.createNotificationChannel(channel)
        }

        // Run the worker directly with input data
        val input = workDataOf(MovementSnackScheduler.KEY_SNACK_ID to snackId)
        val worker =
            TestListenableWorkerBuilder<ShowSnackWorker>(context)
                .setInputData(input)
                .build()
        val result = worker.startWork().get()
        assertEquals(androidx.work.ListenableWorker.Result.success()::class, result::class)

        val shadowMgr = Shadows.shadowOf(mgr)
        val posted = shadowMgr.allNotifications
        assert(posted.isNotEmpty())
    }

    @Test
    fun `manual notify posts notification`() {
        // Ensure channel exists
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            val channel =
                NotificationChannel(
                    MovementSnackNotificationManager.CHANNEL_ID,
                    "Movement Snacks",
                    NotificationManager.IMPORTANCE_DEFAULT,
                )
            mgr.createNotificationChannel(channel)
        }
        val before = Shadows.shadowOf(mgr).allNotifications.size
        val n = runBlocking { MovementSnackNotificationManager.build(context, 777) }
        mgr.notify(777, n)
        val after = Shadows.shadowOf(mgr).allNotifications.size
        assert(after > before)
    }
}
