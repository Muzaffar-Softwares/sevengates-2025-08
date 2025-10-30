package com.sevengates.snacks

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.WorkManager

interface MovementSnackWorkController {
    fun rescheduleSnack(
        snackId: Long,
        showAtEpochMillis: Long,
        followUpDelayMillis: Long,
    )

    object Noop : MovementSnackWorkController {
        override fun rescheduleSnack(
            snackId: Long,
            showAtEpochMillis: Long,
            followUpDelayMillis: Long,
        ) {
            // no-op
        }
    }
}

class AndroidMovementSnackWorkController(
    private val context: Context,
) : MovementSnackWorkController {
    override fun rescheduleSnack(
        snackId: Long,
        showAtEpochMillis: Long,
        followUpDelayMillis: Long,
    ) {
        val workManager = WorkManager.getInstance(context)
        workManager.cancelUniqueWork(MovementSnackScheduler.uniqueWorkNameFor(snackId))
        MovementSnackScheduler.enqueueSnack(
            context = context,
            snackId = snackId,
            showAtEpochMillis = showAtEpochMillis,
            followUpDelayMillis = followUpDelayMillis,
            existingPolicy = ExistingWorkPolicy.REPLACE,
        )
    }
}
