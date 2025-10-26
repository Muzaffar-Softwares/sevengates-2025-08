package com.sevengates.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.WorkManager
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import com.sevengates.db.MovementSnackDao
import com.sevengates.snacks.MovementSnackScheduler

class MovementSnackActionsReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent?,
    ) {
        val safeIntent = intent ?: return
        val snackId = safeIntent.getLongExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, -1L)
        val action = safeIntent.action
        if (snackId <= 0L || action.isNullOrEmpty()) return

        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = System.currentTimeMillis()

        when (action) {
            ACTION_DONE -> {
                dao.markDone(snackId, now)
                WorkManager.getInstance(context)
                    .cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
                val nextAt = now + THIRTY_MINUTES_MILLIS
                enqueueNextCycle(
                    context = context,
                    dao = dao,
                    scheduledAtEpochMillis = nextAt,
                )
            }
            ACTION_SNOOZE -> {
                val current = dao.getById(snackId)
                if (current != null && current.doneAtEpochMillis == null && current.missedAtEpochMillis == null) {
                    if (current.scheduledAtEpochMillis > now) {
                        dao.markMissed(snackId, now)
                    } else {
                        val newWhen = now + SNOOZE_DELAY_MILLIS
                        dao.markSnoozed(snackId, newWhen)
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
            ACTION_DISMISS -> {
                dao.markDismissed(snackId, now)
                WorkManager.getInstance(context)
                    .cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
                val nextAt = now + THIRTY_MINUTES_MILLIS
                enqueueNextCycle(
                    context = context,
                    dao = dao,
                    scheduledAtEpochMillis = nextAt,
                )
            }
        }
    }

    private fun enqueueNextCycle(
        context: Context,
        dao: MovementSnackDao,
        scheduledAtEpochMillis: Long,
    ) {
        val nextSnackId =
            dao.insert(
                MovementSnack(
                    scheduledAtEpochMillis = scheduledAtEpochMillis,
                ),
            )
        MovementSnackScheduler.enqueueSnack(
            context = context,
            snackId = nextSnackId,
            showAtEpochMillis = scheduledAtEpochMillis,
            followUpDelayMillis = THIRTY_MINUTES_MILLIS,
            existingPolicy = androidx.work.ExistingWorkPolicy.REPLACE,
        )
    }

    companion object {
        const val ACTION_DONE = "com.sevengates.ACTION_SNACK_DONE"
        const val ACTION_SNOOZE = "com.sevengates.ACTION_SNACK_SNOOZE"
        const val SNOOZE_DELAY_MILLIS = 5 * 60 * 1000L // 5 minutes
        const val FOLLOW_UP_DELAY_MILLIS = 10 * 60 * 1000L // 10 minutes
        const val ACTION_DISMISS = "com.sevengates.ACTION_SNACK_DISMISS"
        const val THIRTY_MINUTES_MILLIS = 30 * 60 * 1000L
    }
}
