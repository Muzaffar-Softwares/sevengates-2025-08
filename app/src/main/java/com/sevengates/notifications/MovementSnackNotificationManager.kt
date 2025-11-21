package com.sevengates.notifications

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.sevengates.MainActivity

object MovementSnackNotificationManager {
    const val CHANNEL_ID = "movement_snacks"
    const val EXTRA_SNACK_ID = "extra_snack_id"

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

    fun build(
        context: Context,
        snackId: Long,
    ): Notification {
        val intent =
            Intent(context, MainActivity::class.java).apply {
                putExtra(EXTRA_SNACK_ID, snackId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        val pending =
            PendingIntent.getActivity(
                context,
                snackId.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val donePending =
            actionPending(
                context = context,
                snackId = snackId,
                action = MovementSnackActionsReceiver.ACTION_DONE,
                requestCode = (snackId shl 1).toInt(),
            )
        val snoozeIntent =
            Intent(context, SnoozePickerActivity::class.java).apply {
                putExtra(EXTRA_SNACK_ID, snackId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }
        val snoozePending =
            PendingIntent.getActivity(
                context,
                (snackId.toInt() shl 1) or 1,
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val dismissPending =
            actionPending(
                context = context,
                snackId = snackId,
                action = MovementSnackActionsReceiver.ACTION_DISMISS,
                requestCode = (snackId shl 2).toInt(),
            )

        return NotificationCompat.Builder(context, CHANNEL_ID)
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
            .build()
    }
}
