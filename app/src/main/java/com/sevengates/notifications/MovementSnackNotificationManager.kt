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

        val doneIntent =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_DONE
                putExtra(EXTRA_SNACK_ID, snackId)
            }
        val donePending =
            PendingIntent.getBroadcast(
                context,
                (snackId shl 1).toInt(),
                doneIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val snoozeIntent =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_SNOOZE
                putExtra(EXTRA_SNACK_ID, snackId)
            }
        val snoozePending =
            PendingIntent.getBroadcast(
                context,
                (snackId shl 1 or 1).toInt(),
                snoozeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val dismissIntent =
            Intent(context, MovementSnackActionsReceiver::class.java).apply {
                action = MovementSnackActionsReceiver.ACTION_DISMISS
                putExtra(EXTRA_SNACK_ID, snackId)
            }
        val dismissPending =
            PendingIntent.getBroadcast(
                context,
                (snackId shl 2).toInt(),
                dismissIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        return NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Time to move")
            .setContentText("Quick movement snack ready")
            .setContentIntent(pending)
            .addAction(0, "Done", donePending)
            .addAction(0, "Snooze", snoozePending)
            .addAction(0, "Dismiss", dismissPending)
            .setAutoCancel(true)
            .build()
    }
}
