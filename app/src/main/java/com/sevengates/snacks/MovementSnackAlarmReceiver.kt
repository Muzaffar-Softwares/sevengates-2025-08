package com.sevengates.snacks

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * BroadcastReceiver that handles movement snack alarm triggers.
 * When an alarm fires, this receiver extracts the snack ID and launches the AlarmActivity.
 */
class MovementSnackAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val snackId = intent.getLongExtra(EXTRA_SNACK_ID, -1L)

        if (snackId <= 0) {
            // Invalid snack ID, ignore
            return
        }

        // Launch the alarm activity
        val alarmIntent =
            Intent(context, MovementSnackAlarmActivity::class.java).apply {
                putExtra(EXTRA_SNACK_ID, snackId)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            }

        context.startActivity(alarmIntent)
    }

    companion object {
        const val EXTRA_SNACK_ID = "snack_id"
    }
}
