package com.sevengates.snacks

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequest
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import com.sevengates.db.MovementSnackDao
import com.sevengates.notifications.MovementSnackNotificationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.time.Instant
import java.time.ZoneId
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

        val workManager = WorkManager.getInstance(context)
        workManager
            .beginUniqueWork(uniqueWorkNameFor(snackId), existingPolicy, showRequest)
            .then(followUpRequest)
            .enqueue()

        return Pair(showRequest.id, followUpRequest.id)
    }
}

class ShowSnackWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val snackId = inputData.getLong(MovementSnackScheduler.KEY_SNACK_ID, -1L)
        val hasNotificationPermission =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                applicationContext.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) ==
                PackageManager.PERMISSION_GRANTED

        return when {
            snackId <= 0 -> Result.failure()
            !hasNotificationPermission -> Result.success()
            else -> {
                val soundUri =
                    PreferencesRepository(applicationContext)
                        .movementSnackConfigFlow
                        .first()
                        .soundUri
                val notificationManager =
                    applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                val notification =
                    MovementSnackNotificationManager.build(
                        context = applicationContext,
                        snackId = snackId,
                        soundUri = soundUri,
                        fetchSoundUriWhenNull = false,
                    )
                notificationManager.notify(snackId.toInt(), notification)
                Result.success()
            }
        }
    }
}

class FollowUpSnackWorker(
    appContext: Context,
    workerParams: WorkerParameters,
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val snackId = inputData.getLong(MovementSnackScheduler.KEY_SNACK_ID, -1L)
        if (snackId <= 0) return Result.failure()

        val db = DatabaseProvider.get(applicationContext)
        val dao: MovementSnackDao = db.movementSnackDao()
        val snack =
            withContext(Dispatchers.IO) {
                dao.getById(snackId)
            }

        if (snack != null && !snack.isProcessed()) {
            val now = System.currentTimeMillis()
            withContext(Dispatchers.IO) {
                dao.markMissed(snackId, now)
            }

            val prefs = PreferencesRepository(applicationContext)
            val config = prefs.movementSnackConfigFlow.first()
            val pauseUntil = prefs.movementSnackPauseUntilFlow.first()

            val nextInstant =
                MovementSnackSchedulingLogic.computeNextSnackTime(
                    now = Instant.ofEpochMilli(now),
                    config = config,
                    pauseUntilEpochMillis = pauseUntil,
                    zone = ZoneId.systemDefault(),
                )
            val nextAt = nextInstant.toEpochMilli()

            val nextSnackId =
                withContext(Dispatchers.IO) {
                    dao.insert(
                        MovementSnack(
                            scheduledAtEpochMillis = nextAt,
                        ),
                    )
                }
            MovementSnackScheduler.enqueueSnack(
                context = applicationContext,
                snackId = nextSnackId,
                showAtEpochMillis = nextAt,
                followUpDelayMillis = 30 * 60 * 1000L,
                existingPolicy = ExistingWorkPolicy.REPLACE,
            )
        }
        return Result.success()
    }
}

private fun MovementSnack.isProcessed(): Boolean =
    doneAtEpochMillis != null ||
        missedAtEpochMillis != null ||
        dismissedAtEpochMillis != null
