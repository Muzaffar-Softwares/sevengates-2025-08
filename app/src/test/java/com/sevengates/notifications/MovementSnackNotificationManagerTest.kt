package com.sevengates.notifications

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows

@RunWith(RobolectricTestRunner::class)
class MovementSnackNotificationManagerTest {
    private lateinit var context: Context

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
    }

    @Test
    fun `content intent includes snackId extra`() {
        val snackId = 42L
        val notification = MovementSnackNotificationManager.build(context, snackId)

        val pendingIntent = notification.contentIntent
        assertNotNull(pendingIntent)

        val savedIntent = Shadows.shadowOf(pendingIntent).savedIntent
        val extra = savedIntent.getLongExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, -1L)
        assertEquals(snackId, extra)
    }
}
