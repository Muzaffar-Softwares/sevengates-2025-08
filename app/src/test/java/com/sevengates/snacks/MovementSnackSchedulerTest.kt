package com.sevengates.snacks

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.TestDriver
import androidx.work.testing.WorkManagerTestInitHelper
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

        // Expedite the initial delay and let the Show work run
        testDriver.setInitialDelayMet(showId)
        val showInfo = workManager.getWorkInfoById(showId).get(10, TimeUnit.SECONDS)
        assertEquals(WorkInfo.State.SUCCEEDED, showInfo.state)

        // After show completes, trigger follow-up delay and await completion
        testDriver.setInitialDelayMet(followId)
        val followInfo = workManager.getWorkInfoById(followId).get(10, TimeUnit.SECONDS)
        assertEquals(WorkInfo.State.SUCCEEDED, followInfo.state)

        val reloaded = dao.getById(snackId)
        assertNotNull(reloaded)
        assertNotNull(reloaded!!.missedAtEpochMillis)
    }
}
