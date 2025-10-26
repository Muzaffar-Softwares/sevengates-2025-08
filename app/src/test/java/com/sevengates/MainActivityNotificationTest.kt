package com.sevengates

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import com.sevengates.notifications.MovementSnackNotificationManager
import com.sevengates.snacks.MovementSnackScheduler
import com.sevengates.ui.SnackScheduleInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class MainActivityNotificationTest {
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
    }

    @Test
    fun `scheduling snack does not post notification immediately`() {
        val activity = Robolectric.buildActivity(MainActivity::class.java).setup().get()
        val mgr = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowMgr = Shadows.shadowOf(mgr)
        val before = shadowMgr.allNotifications.size

        val info =
            SnackScheduleInfo(
                snackId = 1234L,
                showAtEpochMillis = 1_700_000_000_000L,
                followUpDelayMillis = 60_000L,
            )

        // Use reflection to invoke the private handleSnackScheduling(SnackScheduleInfo)
        val method = MainActivity::class.java.getDeclaredMethod("handleSnackScheduling", SnackScheduleInfo::class.java)
        method.isAccessible = true
        method.invoke(activity, info)

        val after = shadowMgr.allNotifications.size
        assertEquals("MainActivity should not post immediately", before, after)

        val workManager = WorkManager.getInstance(context)
        val workName = MovementSnackScheduler.uniqueWorkNameFor(info.snackId)
        val infos = workManager.getWorkInfosForUniqueWork(workName).get(10, TimeUnit.SECONDS)
        assertTrue(infos.any { it.state == WorkInfo.State.ENQUEUED })
    }
}
