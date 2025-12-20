package com.sevengates.snacks

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Receives BOOT_COMPLETED broadcast to recover movement snack alarms after device reboot.
 * AlarmManager alarms are cleared on device reboot, so we need to reschedule them.
 */
class BootCompletedReceiver : BroadcastReceiver() {
    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        // Use goAsync() to allow coroutine work to complete
        val pendingResult = goAsync()

        // Launch coroutine to handle alarm recovery
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            try {
                AlarmRecoveryManager.ensureAlarmScheduled(context.applicationContext)
            } finally {
                pendingResult.finish()
            }
        }
    }
}
