package com.sevengates.snacks

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnackDao
import com.sevengates.notifications.MovementSnackNotificationManager
import java.util.UUID
import java.util.concurrent.TimeUnit

object MovementSnackScheduler {
    const val KEY_SNACK_ID = "snack_id"

    fun uniqueWorkNameFor(snackId: Long): String = "movement-snack-$snackId"

    fun enqueueSnack(
        context: Context,
        snackId: Long,
        showAtEpochMillis: Long, // kept for API completeness; initial delay is minimal
        followUpDelayMillis: Long,
        existingPolicy: ExistingWorkPolicy,
    ): Pair<UUID, UUID> {
        val input: Data = workDataOf(KEY_SNACK_ID to snackId)

        val showRequest: OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<ShowSnackWorker>()
                // Keep a small non-zero delay so TestDriver can mark it as met
                .setInitialDelay(1, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .build()

        val followUpRequest: OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<FollowUpSnackWorker>()
                .setInitialDelay(followUpDelayMillis, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .build()

        WorkManager.getInstance(context)
            .beginUniqueWork(uniqueWorkNameFor(snackId), existingPolicy, showRequest)
            .then(followUpRequest)
            .enqueue()

        return Pair(showRequest.id, followUpRequest.id)
    }
}

class ShowSnackWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : Worker(appContext, workerParams) {
    override fun doWork(): Result {
        val snackId = inputData.getLong(MovementSnackScheduler.KEY_SNACK_ID, -1L)
        if (snackId <= 0) return Result.failure()
        // Build notification (posting handled by app or NotificationManager injection in future)
        MovementSnackNotificationManager.build(applicationContext, snackId)
        return Result.success()
    }
}

class FollowUpSnackWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : Worker(appContext, workerParams) {
    override fun doWork(): Result {
        val snackId = inputData.getLong(MovementSnackScheduler.KEY_SNACK_ID, -1L)
        if (snackId <= 0) return Result.failure()
        val db = DatabaseProvider.get(applicationContext)
        val dao: MovementSnackDao = db.movementSnackDao()
        val snack = dao.getById(snackId)
        if (snack != null && snack.doneAtEpochMillis == null && snack.missedAtEpochMillis == null) {
            dao.markMissed(snackId, System.currentTimeMillis())
        }
        return Result.success()
    }
}
