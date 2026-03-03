package com.sevengates.snacks

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.annotation.VisibleForTesting
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.AppDatabase
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import kotlinx.coroutines.flow.first
import java.time.Instant
import java.time.ZoneId

object MovementSnackAlarmScheduler {
    @VisibleForTesting
    internal var databaseOverride: AppDatabase? = null

    @VisibleForTesting
    internal var canScheduleExactAlarmsOverride: Boolean? = null

    private const val ACTION_ALARM = "com.sevengates.ACTION_MOVEMENT_SNACK_ALARM"
    private const val EXTRA_SNACK_ID = "snack_id"

    private fun resolveDatabase(context: Context) = databaseOverride ?: DatabaseProvider.get(context)

    /**
     * Schedule an alarm for a specific movement snack.
     * Uses AlarmManager.setAlarmClock() to ensure the alarm triggers even in Doze mode.
     *
     * @param context Application context
     * @param snackId The ID of the movement snack to schedule
     * @param triggerAtMillis The time (in epoch milliseconds) when the alarm should trigger
     */
    fun scheduleAlarm(
        context: Context,
        snackId: Long,
        triggerAtMillis: Long,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent =
            Intent(ACTION_ALARM).apply {
                setPackage(context.packageName)
                putExtra(EXTRA_SNACK_ID, snackId)
            }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                snackId.toInt(), // Use snackId as unique request code
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val canScheduleExactAlarms =
            canScheduleExactAlarmsOverride ?: canScheduleExactAlarms(alarmManager)
        if (canScheduleExactAlarms) {
            // Prefer exact alarm when allowed: more reliable under doze and visible in system UI.
            val alarmClockInfo =
                AlarmManager.AlarmClockInfo(
                    triggerAtMillis,
                    pendingIntent, // Show intent when user taps the alarm icon
                )
            try {
                alarmManager.setAlarmClock(alarmClockInfo, pendingIntent)
                return
            } catch (_: SecurityException) {
                // Devices/OS variants can still reject exact alarms at runtime.
                // Fallback to inexact scheduling instead of crashing the app process.
            }
        }
        scheduleInexactAlarm(
            alarmManager = alarmManager,
            triggerAtMillis = triggerAtMillis,
            pendingIntent = pendingIntent,
        )
    }

    /**
     * Cancel a specific alarm for a movement snack.
     *
     * @param context Application context
     * @param snackId The ID of the movement snack alarm to cancel
     */
    fun cancelAlarm(
        context: Context,
        snackId: Long,
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent =
            Intent(ACTION_ALARM).apply {
                setPackage(context.packageName)
                putExtra(EXTRA_SNACK_ID, snackId)
            }

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                snackId.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    /**
     * Cancel all pending movement snack alarms.
     * This queries the database for all active (non-processed) snacks and cancels their alarms.
     *
     * @param context Application context
     */
    fun cancelAllAlarms(context: Context) {
        val db = resolveDatabase(context)
        val dao = db.movementSnackDao()

        // Get all active snacks (not done, missed, or dismissed)
        // We use a far-future threshold to get all pending snacks
        val farFuture = System.currentTimeMillis() + (365L * 24 * 60 * 60 * 1000) // 1 year ahead
        val activeSnacks = dao.getActiveScheduledBefore(farFuture)

        activeSnacks.forEach { snack ->
            cancelAlarm(context, snack.id)
        }
    }

    /**
     * Schedule the next movement snack alarm based on the current configuration.
     * Uses the existing scheduling logic to compute the next snack time.
     *
     * @param context Application context
     * @param fromMillis The time (in epoch milliseconds) from which to compute the next snack
     * @return The ID of the newly created snack, or null if snacks are disabled
     */
    suspend fun scheduleNextSnack(
        context: Context,
        fromMillis: Long,
    ): Long? {
        val prefs = PreferencesRepository(context)
        val config = prefs.movementSnackConfigFlow.first()
        val pauseUntil = prefs.movementSnackPauseUntilFlow.first()

        // Don't schedule if snacks are disabled
        if (!config.enabled) {
            return null
        }

        val nextInstant =
            MovementSnackSchedulingLogic.computeNextSnackTime(
                now = Instant.ofEpochMilli(fromMillis),
                config = config,
                pauseUntilEpochMillis = pauseUntil,
                zone = ZoneId.systemDefault(),
            )
        val nextAt = nextInstant.toEpochMilli()

        val db = resolveDatabase(context)
        val dao = db.movementSnackDao()

        val snackId =
            dao.insert(
                MovementSnack(
                    scheduledAtEpochMillis = nextAt,
                ),
            )

        scheduleAlarm(context, snackId, nextAt)
        return snackId
    }

    private fun canScheduleExactAlarms(alarmManager: AlarmManager): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager.canScheduleExactAlarms()
        } else {
            true
        }

    private fun scheduleInexactAlarm(
        alarmManager: AlarmManager,
        triggerAtMillis: Long,
        pendingIntent: PendingIntent,
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent,
            )
        }
    }
}
