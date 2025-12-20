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
     * Ensures that the next movement snack alarm is registered when snacks are enabled.
     * Re-registers the earliest pending snack if one exists; otherwise schedules a new one.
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
        val pendingSnacks =
            activeSnacks
                .filter { it.scheduledAtEpochMillis > now }
                .sortedBy { it.scheduledAtEpochMillis }

        if (pendingSnacks.isNotEmpty()) {
            val nextSnack = pendingSnacks.first()
            MovementSnackAlarmScheduler.scheduleAlarm(
                context = context,
                snackId = nextSnack.id,
                triggerAtMillis = nextSnack.scheduledAtEpochMillis,
            )
            return
        }

        MovementSnackAlarmScheduler.scheduleNextSnack(context, now)
    }
}
