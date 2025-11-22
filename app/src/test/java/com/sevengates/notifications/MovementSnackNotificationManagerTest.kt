package com.sevengates.notifications

import android.content.Context
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.sevengates.data.PreferencesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
    fun `content intent includes snackId extra`() =
        runBlocking {
            val snackId = 42L
            val notification = MovementSnackNotificationManager.build(context, snackId)

            val pendingIntent = notification.contentIntent
            assertNotNull(pendingIntent)

            val savedIntent = Shadows.shadowOf(pendingIntent).savedIntent
            val extra = savedIntent.getLongExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, -1L)
            assertEquals(snackId, extra)
        }

    @Test
    fun `applies selected sound uri from preferences`() =
        runBlocking {
            val prefsRepo = PreferencesRepository(context)
            val currentConfig = prefsRepo.movementSnackConfigFlow.first()
            val customUri = "content://media/internal/audio/media/99"
            prefsRepo.updateMovementSnackConfig(currentConfig.copy(soundUri = customUri))

            val stored = prefsRepo.movementSnackConfigFlow.first()
            assertEquals(customUri, stored.soundUri)

            val notification = MovementSnackNotificationManager.build(context, snackId = 101L)

            assertEquals(Uri.parse(customUri), notification.sound)
        }
}
