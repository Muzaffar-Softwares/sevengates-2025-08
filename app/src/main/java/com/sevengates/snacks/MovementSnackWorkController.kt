package com.sevengates.snacks

import android.content.Context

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
        // Cancel any existing alarm for this snack
        MovementSnackAlarmScheduler.cancelAlarm(context, snackId)
        // Schedule new alarm at the specified time
        MovementSnackAlarmScheduler.scheduleAlarm(context, snackId, showAtEpochMillis)
    }
}
