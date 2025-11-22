package com.sevengates.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import com.sevengates.db.MovementSnackDao
import com.sevengates.snacks.MovementSnackScheduler
import com.sevengates.snacks.MovementSnackSchedulingLogic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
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

        val workRequest =
            OneTimeWorkRequestBuilder<MovementSnackActionWorker>()
                .setInputData(
                    workDataOf(
                        MovementSnackActionWorker.KEY_SNACK_ID to snackId,
                        MovementSnackActionWorker.KEY_ACTION to action,
                        MovementSnackActionWorker.KEY_TRIGGERED_AT to System.currentTimeMillis(),
                    ),
                )
                .build()

        WorkManager.getInstance(context)
            .enqueueUniqueWork(
                MovementSnackActionWorker.uniqueWorkNameFor(snackId),
                ExistingWorkPolicy.REPLACE,
                workRequest,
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

class MovementSnackActionWorker(
    appContext: Context,
    params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
    override suspend fun doWork(): Result {
        val snackId = inputData.getLong(KEY_SNACK_ID, -1L)
        val action = inputData.getString(KEY_ACTION)
        val triggeredAtMillis =
            inputData.getLong(KEY_TRIGGERED_AT, System.currentTimeMillis())

        if (snackId <= 0L || action.isNullOrEmpty()) return Result.failure()

        val dao = DatabaseProvider.get(applicationContext).movementSnackDao()
        val workManager = WorkManager.getInstance(applicationContext)

        val handled =
            when (action) {
                MovementSnackActionsReceiver.ACTION_DONE -> {
                    handleDone(
                        dao = dao,
                        snackId = snackId,
                        triggeredAtMillis = triggeredAtMillis,
                        workManager = workManager,
                    )
                    true
                }
                MovementSnackActionsReceiver.ACTION_SNOOZE -> {
                    handleSnooze(
                        dao = dao,
                        snackId = snackId,
                        triggeredAtMillis = triggeredAtMillis,
                        workManager = workManager,
                    )
                    true
                }
                MovementSnackActionsReceiver.ACTION_DISMISS -> {
                    handleDismiss(
                        dao = dao,
                        snackId = snackId,
                        triggeredAtMillis = triggeredAtMillis,
                        workManager = workManager,
                    )
                    true
                }
                else -> false
            }

        return if (handled) Result.success() else Result.failure()
    }

    private suspend fun handleDone(
        dao: MovementSnackDao,
        snackId: Long,
        triggeredAtMillis: Long,
        workManager: WorkManager,
    ) {
        val snack = loadSnack(dao, snackId)
        if (snack == null || snack.isProcessed()) {
            workManager.cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
            return
        }

        withContext(Dispatchers.IO) { dao.markDone(snackId, triggeredAtMillis) }
        workManager.cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
        enqueueNextCycle(dao, triggeredAtMillis)
    }

    private suspend fun handleSnooze(
        dao: MovementSnackDao,
        snackId: Long,
        triggeredAtMillis: Long,
        workManager: WorkManager,
    ) {
        val newWhen = triggeredAtMillis + MovementSnackActionsReceiver.SNOOZE_DELAY_MILLIS
        val snack = loadSnack(dao, snackId)
        if (snack == null || snack.isProcessed()) {
            workManager.cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
            return
        }

        val alreadySnoozed = snack.scheduledAtEpochMillis > triggeredAtMillis

        if (alreadySnoozed) {
            withContext(Dispatchers.IO) { dao.markMissed(snackId, triggeredAtMillis) }
        } else {
            withContext(Dispatchers.IO) { dao.markSnoozed(snackId, newWhen) }
        }

        workManager.cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))

        val targetSnackId =
            if (alreadySnoozed) {
                withContext(Dispatchers.IO) { dao.insert(MovementSnack(scheduledAtEpochMillis = newWhen)) }
            } else {
                snackId
            }

        MovementSnackScheduler.enqueueSnack(
            context = applicationContext,
            snackId = targetSnackId,
            showAtEpochMillis = newWhen,
            followUpDelayMillis = MovementSnackActionsReceiver.FOLLOW_UP_DELAY_MILLIS,
            existingPolicy = ExistingWorkPolicy.REPLACE,
        )
    }

    private suspend fun handleDismiss(
        dao: MovementSnackDao,
        snackId: Long,
        triggeredAtMillis: Long,
        workManager: WorkManager,
    ) {
        val snack = loadSnack(dao, snackId)
        if (snack == null || snack.isProcessed()) {
            workManager.cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
            return
        }

        withContext(Dispatchers.IO) { dao.markDismissed(snackId, triggeredAtMillis) }
        workManager.cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
        enqueueNextCycle(dao, triggeredAtMillis)
    }

    private suspend fun enqueueNextCycle(
        dao: MovementSnackDao,
        scheduledAtEpochMillis: Long,
    ) {
        val prefsRepo = PreferencesRepository(applicationContext)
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
        val nextSnackId =
            withContext(Dispatchers.IO) { dao.insert(MovementSnack(scheduledAtEpochMillis = nextAt)) }

        MovementSnackScheduler.enqueueSnack(
            context = applicationContext,
            snackId = nextSnackId,
            showAtEpochMillis = nextAt,
            followUpDelayMillis = MovementSnackActionsReceiver.THIRTY_MINUTES_MILLIS,
            existingPolicy = ExistingWorkPolicy.REPLACE,
        )
    }

    private suspend fun loadSnack(
        dao: MovementSnackDao,
        snackId: Long,
    ): MovementSnack? = withContext(Dispatchers.IO) { dao.getById(snackId) }

    private fun MovementSnack.isProcessed(): Boolean =
        doneAtEpochMillis != null ||
            missedAtEpochMillis != null ||
            dismissedAtEpochMillis != null

    companion object {
        const val KEY_SNACK_ID = "key_snack_id"
        const val KEY_ACTION = "key_action"
        const val KEY_TRIGGERED_AT = "key_triggered_at"

        fun uniqueWorkNameFor(snackId: Long): String = "movement-snack-action-$snackId"
    }
}
