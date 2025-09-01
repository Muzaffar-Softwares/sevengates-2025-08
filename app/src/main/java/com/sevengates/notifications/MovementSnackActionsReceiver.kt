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
        val action = intent.action ?: return
        val dao = DatabaseProvider.get(context).movementSnackDao()
        val now = System.currentTimeMillis()
        if (handleDone(action, context, dao, snackId, now)) return
        if (handleSnooze(action, context, dao, snackId, now)) return
    }

    private fun handleDone(
        action: String,
        context: Context,
        dao: com.sevengates.db.MovementSnackDao,
        snackId: Long,
        now: Long,
    ): Boolean {
        if (action != ACTION_DONE) return false
        dao.markDone(snackId, now)
        WorkManager.getInstance(context)
            .cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
        return true
    }

    private fun handleSnooze(
        action: String,
        context: Context,
        dao: com.sevengates.db.MovementSnackDao,
        snackId: Long,
        now: Long,
    ): Boolean {
        if (action != ACTION_SNOOZE) return false
        val current = dao.getById(snackId) ?: return true
        if (current.doneAtEpochMillis != null || current.missedAtEpochMillis != null) return true
        if (current.scheduledAtEpochMillis > now) {
            dao.markMissed(snackId, now)
            return true
        }
        val newWhen = now + SNOOZE_DELAY_MILLIS
        dao.markSnoozed(snackId, newWhen)
        MovementSnackScheduler.enqueueSnack(
            context = context,
            snackId = snackId,
            showAtEpochMillis = newWhen,
            followUpDelayMillis = FOLLOW_UP_DELAY_MILLIS,
            existingPolicy = androidx.work.ExistingWorkPolicy.REPLACE,
        )
        return true
    }

    companion object {
        const val ACTION_DONE = "com.sevengates.ACTION_SNACK_DONE"
        const val ACTION_SNOOZE = "com.sevengates.ACTION_SNACK_SNOOZE"
        const val SNOOZE_DELAY_MILLIS = 5 * 60 * 1000L // 5 minutes
        const val FOLLOW_UP_DELAY_MILLIS = 10 * 60 * 1000L // 10 minutes
    }
}
