package com.sevengates.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import com.sevengates.db.MovementSnackDao
import com.sevengates.snacks.MovementSnackScheduler
import com.sevengates.snacks.MovementSnackSchedulingLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import java.time.Instant
import java.time.ZoneId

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
                enqueueNextCycle(
                    context = context,
                    dao = dao,
                    scheduledAtEpochMillis = now,
                )
            }
            ACTION_SNOOZE -> {
                val newWhen = now + SNOOZE_DELAY_MILLIS
                val snack = dao.getById(snackId)
                val alreadySnoozed = snack?.scheduledAtEpochMillis?.let { it > now } == true

                if (alreadySnoozed) {
                    dao.markMissed(snackId, now)
                } else {
                    dao.markSnoozed(snackId, newWhen)
                }

                WorkManager.getInstance(context)
                    .cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))

                val targetSnackId =
                    if (alreadySnoozed) {
                        dao.insert(MovementSnack(scheduledAtEpochMillis = newWhen))
                    } else {
                        snackId
                    }

                MovementSnackScheduler.enqueueSnack(
                    context = context,
                    snackId = targetSnackId,
                    showAtEpochMillis = newWhen,
                    followUpDelayMillis = FOLLOW_UP_DELAY_MILLIS,
                    existingPolicy = ExistingWorkPolicy.REPLACE,
                )
            }
            ACTION_DISMISS -> {
                dao.markDismissed(snackId, now)
                WorkManager.getInstance(context)
                    .cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
                enqueueNextCycle(
                    context = context,
                    dao = dao,
                    scheduledAtEpochMillis = now,
                )
            }
        }
    }

    private fun enqueueNextCycle(
        context: Context,
        dao: MovementSnackDao,
        scheduledAtEpochMillis: Long, // This is the base time (e.g. now)
    ) {
        runBlocking(Dispatchers.IO) {
            val prefsRepo = PreferencesRepository(context)
            val config = prefsRepo.movementSnackConfigFlow.first()
            val pauseUntil = prefsRepo.movementSnackPauseUntilFlow.first()
            val nowInstant = Instant.ofEpochMilli(scheduledAtEpochMillis)

            val nextInstant =
                MovementSnackSchedulingLogic.computeNextSnackTime(
                    now = nowInstant,
                    config = config,
                    pauseUntilEpochMillis = pauseUntil,
                    zone = ZoneId.systemDefault(),
                )

            val nextAt = nextInstant.toEpochMilli()
            val nextSnackId = dao.insert(MovementSnack(scheduledAtEpochMillis = nextAt))

            MovementSnackScheduler.enqueueSnack(
                context = context,
                snackId = nextSnackId,
                showAtEpochMillis = nextAt,
                followUpDelayMillis = THIRTY_MINUTES_MILLIS,
                existingPolicy = ExistingWorkPolicy.REPLACE,
            )
        }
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
