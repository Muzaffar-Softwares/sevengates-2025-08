package com.sevengates.notifications

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat
import com.sevengates.MainActivity
import com.sevengates.data.PreferencesRepository
import kotlinx.coroutines.flow.first

object MovementSnackNotificationManager {
    const val CHANNEL_ID = "movement_snacks"
    const val EXTRA_SNACK_ID = "extra_snack_id"

    private fun contentPendingIntent(
        context: Context,
        snackId: Long,
    ): PendingIntent {
        val intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_SNACK_ID, snackId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        return PendingIntent.getActivity(
            context,
            snackId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun snoozePendingIntent(
        context: Context,
        snackId: Long,
    ): PendingIntent {
        val snoozeIntent =
            Intent(context, SnoozePickerActivity::class.java).apply {
                putExtra(EXTRA_SNACK_ID, snackId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        return PendingIntent.getActivity(
            context,
            (snackId.toInt() shl 1) or 1,
            snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun actionPending(
        context: Context,
        snackId: Long,
        action: String,
        requestCode: Int,
    ): PendingIntent {
        val intent =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                this.action = action
                putExtra(EXTRA_SNACK_ID, snackId)
            }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private suspend fun resolveSoundUri(
        context: Context,
        soundUri: String?,
        fetchSoundUriWhenNull: Boolean,
    ): Uri? {
        return when {
            !soundUri.isNullOrBlank() -> soundUri
            !fetchSoundUriWhenNull -> null
            else -> PreferencesRepository(context).movementSnackConfigFlow.first().soundUri
        }?.takeIf { it.isNotBlank() }?.let(Uri::parse)
    }

    private fun copySoundIfMissing(
        notification: Notification,
        soundUri: Uri?,
    ) {
        // Some channels ignore builder sound; mirror it onto the built notification for tests and pre-O.
        if (soundUri != null && notification.sound == null) {
            notification.sound = soundUri
        }
    }

    suspend fun build(
        context: Context,
        snackId: Long,
        soundUri: String? = null,
        fetchSoundUriWhenNull: Boolean = true,
    ): Notification {
        val pending = contentPendingIntent(context, snackId)

        val donePending =
            actionPending(
                context = context,
                snackId = snackId,
                action = MovementSnackActionsReceiver.ACTION_DONE,
                requestCode = (snackId shl 1).toInt(),
            )
        val snoozePending = snoozePendingIntent(context, snackId)
        val dismissPending =
            actionPending(
                context = context,
                snackId = snackId,
                action = MovementSnackActionsReceiver.ACTION_DISMISS,
                requestCode = (snackId shl 2).toInt(),
            )

        val resolvedSoundUri = resolveSoundUri(context, soundUri, fetchSoundUriWhenNull)

        val notification =
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle("Time to move")
                .setContentText("Quick movement snack ready")
                .setContentIntent(pending)
                .addAction(0, "Done", donePending)
                .addAction(0, "Snooze", snoozePending)
                .addAction(0, "Dismiss", dismissPending)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setOngoing(true)
                .setAutoCancel(false)
                .apply { resolvedSoundUri?.let(::setSound) }
                .build()

        copySoundIfMissing(notification, resolvedSoundUri)

        return notification
    }
}
