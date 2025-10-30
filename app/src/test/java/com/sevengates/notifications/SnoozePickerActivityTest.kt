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
import com.sevengates.snacks.MovementSnackScheduler
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
class SnoozePickerActivityTest {
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        val config =
            Configuration.Builder()
                .setMinimumLoggingLevel(android.util.Log.DEBUG)
                .setExecutor(SynchronousExecutor())
                .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, config)
    }

    @Test
    fun `starting with duration extra schedules next snack`() {
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = 1_700_000_000_000L
        val id = dao.insert(MovementSnack(id = 0, scheduledAtEpochMillis = now - 60_000))

        val intent =
            Intent(context, SnoozePickerActivity::class.java).apply {
                putExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, id)
                putExtra(SnoozePickerActivity.EXTRA_SNOOZE_DURATION_MILLIS, 60 * 60 * 1000L)
            }
        Robolectric.buildActivity(SnoozePickerActivity::class.java, intent).setup().get().finish()

        val after = dao.getById(id)!!
        assert(after.scheduledAtEpochMillis > now)

        val workManager = WorkManager.getInstance(context)
        val workName = MovementSnackScheduler.uniqueWorkNameFor(id)
        val infos = workManager.getWorkInfosForUniqueWork(workName).get(10, TimeUnit.SECONDS)
        assert(infos.any { it.state == WorkInfo.State.ENQUEUED })
    }
}
