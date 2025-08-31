package com.sevengates.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.WorkManager
import com.sevengates.db.DatabaseProvider
import com.sevengates.snacks.MovementSnackScheduler

class MovementSnackActionsReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        if (intent == null) return
        val snackId = intent.getLongExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, -1L)
        if (snackId <= 0L) return
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = System.currentTimeMillis()
        when (intent.action) {
            ACTION_DONE -> {
                dao.markDone(snackId, now)
                // Cancel any scheduled follow-up
                WorkManager.getInstance(context)
                    .cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
            }
            ACTION_SNOOZE -> {
                val current = dao.getById(snackId) ?: return
                if (current.doneAtEpochMillis != null || current.missedAtEpochMillis != null) return
                // If already snoozed once (scheduled in future), second snooze marks MISSED
                if (current.scheduledAtEpochMillis > now) {
                    dao.markMissed(snackId, now)
                } else {
                    val newWhen = now + SNOOZE_DELAY_MILLIS
                    dao.markSnoozed(snackId, newWhen)
                    // Re-enqueue notification flow
                    MovementSnackScheduler.enqueueSnack(
                        context = context,
                        snackId = snackId,
                        showAtEpochMillis = newWhen,
                        followUpDelayMillis = FOLLOW_UP_DELAY_MILLIS,
                        existingPolicy = androidx.work.ExistingWorkPolicy.REPLACE,
                    )
                }
            }
        }
    }

    companion object {
        const val ACTION_DONE = "com.sevengates.ACTION_SNACK_DONE"
        const val ACTION_SNOOZE = "com.sevengates.ACTION_SNACK_SNOOZE"
        const val SNOOZE_DELAY_MILLIS = 5 * 60 * 1000L // 5 minutes
        const val FOLLOW_UP_DELAY_MILLIS = 10 * 60 * 1000L // 10 minutes
    }
}
