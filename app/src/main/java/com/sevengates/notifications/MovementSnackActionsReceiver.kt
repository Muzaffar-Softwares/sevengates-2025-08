package com.sevengates.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Handles action intents from movement snack notifications (e.g., snooze or dismiss).
 * Currently a no-op placeholder to satisfy manifest wiring; extend with real actions when implemented.
 */
class MovementSnackActionsReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context?,
        intent: Intent?,
    ) {
        // Intentionally left blank; actions handled by MovementSnackAlarmService when implemented.
    }
}
