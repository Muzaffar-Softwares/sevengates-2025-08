package com.sevengates.snacks

import android.content.Context
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.DatabaseProvider
import kotlinx.coroutines.flow.first

/**
 * Manages alarm recovery on app start and device boot.
 * Ensures that movement snack alarms are scheduled when the app starts
 * or when the device boots up.
 */
object AlarmRecoveryManager {
    /**
     * Ensures that the next movement snack alarm is scheduled if:
     * 1. Movement snacks are enabled
     * 2. No pending alarm exists (no active snacks scheduled in the future)
     *
     * This should be called on app initialization and after device boot.
     *
     * @param context Application context
     */
    suspend fun ensureAlarmScheduled(context: Context) {
        val prefs = PreferencesRepository(context)
        val config = prefs.movementSnackConfigFlow.first()

        // Don't schedule if snacks are disabled
        if (!config.enabled) {
            return
        }

        val db = DatabaseProvider.get(context)
        val dao = db.movementSnackDao()

        // Check if there's already a pending alarm
        val now = System.currentTimeMillis()
        val farFuture = now + (365L * 24 * 60 * 60 * 1000) // 1 year ahead
        val activeSnacks = dao.getActiveScheduledBefore(farFuture)

        // Filter to only future snacks (pending alarms)
        val pendingSnacks = activeSnacks.filter { it.scheduledAtEpochMillis > now }

        // If no pending alarm exists, schedule the next one
        if (pendingSnacks.isEmpty()) {
            MovementSnackAlarmScheduler.scheduleNextSnack(context, now)
        }
    }
}
