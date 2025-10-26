package com.sevengates.snacks

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.Worker
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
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
        showAtEpochMillis: Long, // used indirectly to align scheduling with UI display time
        followUpDelayMillis: Long,
        existingPolicy: ExistingWorkPolicy,
    ): Pair<UUID, UUID> {
        val input: Data = workDataOf(KEY_SNACK_ID to snackId)

        val now = System.currentTimeMillis()
        val showInitialDelayMillis = (showAtEpochMillis - now).coerceAtLeast(1L)
        val followUpInitialDelayMillis = (showInitialDelayMillis + followUpDelayMillis).coerceAtLeast(1L)
        val showRequest: OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<ShowSnackWorker>()
                .setInitialDelay(showInitialDelayMillis, TimeUnit.MILLISECONDS)
                .setInputData(input)
                .build()

        val followUpRequest: OneTimeWorkRequest =
            OneTimeWorkRequestBuilder<FollowUpSnackWorker>()
                .setInitialDelay(followUpInitialDelayMillis, TimeUnit.MILLISECONDS)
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
        val notification = MovementSnackNotificationManager.build(applicationContext, snackId)
        val canPost =
            if (Build.VERSION.SDK_INT >= 33) {
                ContextCompat.checkSelfPermission(
                    applicationContext,
                    Manifest.permission.POST_NOTIFICATIONS,
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        if (canPost) {
            val nm = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            nm.notify(snackId.toInt(), notification)
        }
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
            val now = System.currentTimeMillis()
            dao.markMissed(snackId, now)
            val nextAt = now + 30 * 60 * 1000L
            val nextSnackId =
                dao.insert(
                    MovementSnack(
                        scheduledAtEpochMillis = nextAt,
                    ),
                )
            MovementSnackScheduler.enqueueSnack(
                context = applicationContext,
                snackId = nextSnackId,
                showAtEpochMillis = nextAt,
                followUpDelayMillis = 30 * 60 * 1000L,
                existingPolicy = androidx.work.ExistingWorkPolicy.REPLACE,
            )
        }
        return Result.success()
    }
}
