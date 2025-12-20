package com.sevengates.snacks

import android.content.Context
import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.annotation.VisibleForTesting
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.sevengates.data.AlarmMode
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.AppDatabase
import com.sevengates.db.DatabaseProvider
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Full-screen alarm activity for movement snacks.
 * Displays a two-phase UI:
 * - Ringing: Silent, Snooze, Dismiss buttons
 * - Silenced: Done, Snooze, Dismiss buttons
 *
 * Auto-snoozes after 60 seconds of inactivity.
 */
class MovementSnackAlarmActivity : ComponentActivity() {
    private var snackId: Long = -1L
    private var soundUri: String? = null
    private var alarmMode: AlarmMode = AlarmMode.SOUND_AND_VIBRATE
    private var alarmHandled: Boolean = false

    private val database: AppDatabase
        get() = MovementSnackAlarmScheduler.databaseOverride ?: DatabaseProvider.get(this)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Show over lock screen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON,
            )
        }

        // Extract snack ID from intent
        snackId = intent.getLongExtra(EXTRA_SNACK_ID, -1L)
        if (snackId == -1L) {
            finish()
            return
        }

        // Load alarm configuration
        lifecycleScope.launch {
            val prefsRepo = PreferencesRepository(this@MovementSnackAlarmActivity)
            val config = prefsRepo.movementSnackConfigFlow.first()
            soundUri = config.soundUri
            alarmMode = config.alarmMode

            // Start the alarm service
            MovementSnackAlarmService.startAlarm(
                this@MovementSnackAlarmActivity,
                soundUri,
                alarmMode,
            )
        }

        setContent {
            MaterialTheme {
                AlarmScreen(
                    onSilent = { handleSilent() },
                    onDone = { handleDone() },
                    onSnooze = { handleSnooze() },
                    onDismiss = { handleDismiss() },
                )
            }
        }
    }

    private fun handleSilent() {
        MovementSnackAlarmService.stopAlarm(this)
    }

    private fun handleDone() {
        lifecycleScope.launch {
            try {
                val dao = database.movementSnackDao()
                val snack = dao.getById(snackId)
                val now = System.currentTimeMillis()
                if (snack != null) {
                    dao.markDone(snackId, now)
                }

                // Schedule next alarm using canonical spacing
                MovementSnackAlarmScheduler.scheduleNextSnack(
                    this@MovementSnackAlarmActivity,
                    now,
                )
            } finally {
                alarmHandled = true
                MovementSnackAlarmService.stopAlarm(this@MovementSnackAlarmActivity)
                finish()
            }
        }
    }

    private fun handleSnooze() {
        lifecycleScope.launch {
            try {
                val dao = database.movementSnackDao()
                val snack = dao.getById(snackId)
                if (snack != null) {
                    // Reschedule current snack 5 minutes later
                    val snoozeTime = System.currentTimeMillis() + FIVE_MINUTES_MILLIS
                    dao.markSnoozed(snackId, snoozeTime)
                    MovementSnackAlarmScheduler.scheduleAlarm(
                        this@MovementSnackAlarmActivity,
                        snackId,
                        snoozeTime,
                    )
                }
            } finally {
                alarmHandled = true
                MovementSnackAlarmService.stopAlarm(this@MovementSnackAlarmActivity)
                finish()
            }
        }
    }

    private fun handleDismiss() {
        lifecycleScope.launch {
            try {
                val dao = database.movementSnackDao()
                val snack = dao.getById(snackId)
                val now = System.currentTimeMillis()
                if (snack != null) {
                    dao.markDismissed(snackId, now)
                }

                // Schedule next alarm using canonical spacing
                MovementSnackAlarmScheduler.scheduleNextSnack(
                    this@MovementSnackAlarmActivity,
                    now,
                )
            } finally {
                alarmHandled = true
                MovementSnackAlarmService.stopAlarm(this@MovementSnackAlarmActivity)
                finish()
            }
        }
    }

    override fun onStop() {
        super.onStop()
        if (alarmHandled || isChangingConfigurations) return

        lifecycleScope.launch {
            val rescheduledAt =
                rescheduleAbandonedSnack(
                    context = this@MovementSnackAlarmActivity,
                    snackId = snackId,
                    database = database,
                )
            if (rescheduledAt != null) {
                alarmHandled = true
                MovementSnackAlarmService.stopAlarm(this@MovementSnackAlarmActivity)
                if (!isFinishing) {
                    finish()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        MovementSnackAlarmService.stopAlarm(this)
    }

    companion object {
        const val EXTRA_SNACK_ID = "snack_id"
        private const val FIVE_MINUTES_MILLIS = 5 * 60 * 1000L

        @VisibleForTesting
        internal suspend fun rescheduleAbandonedSnack(
            context: Context,
            snackId: Long,
            nowProvider: () -> Long = { System.currentTimeMillis() },
            database: AppDatabase =
                MovementSnackAlarmScheduler.databaseOverride ?: DatabaseProvider.get(context),
        ): Long? {
            if (snackId <= 0) return null
            val dao = database.movementSnackDao()
            val snack = dao.getById(snackId)
            val shouldReschedule =
                snack?.let {
                    it.doneAtEpochMillis == null &&
                        it.dismissedAtEpochMillis == null &&
                        it.missedAtEpochMillis == null
                } ?: false

            return if (shouldReschedule) {
                val snoozeTime = nowProvider() + FIVE_MINUTES_MILLIS
                dao.markSnoozed(snackId, snoozeTime)
                MovementSnackAlarmScheduler.scheduleAlarm(context, snackId, snoozeTime)
                snoozeTime
            } else {
                null
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun AlarmScreen(
    onSilent: () -> Unit,
    onDone: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
) {
    var uiState by remember { mutableStateOf<AlarmUiState>(AlarmUiState.Ringing) }
    var secondsRemaining by remember { mutableStateOf(60) }

    AutoSnoozeTimer(
        uiState = uiState,
        secondsRemaining = secondsRemaining,
        onTick = { secondsRemaining-- },
        onTimeout = onSnooze,
    )

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        AlarmContent(
            uiState = uiState,
            secondsRemaining = secondsRemaining,
            onSilent = {
                onSilent()
                uiState = AlarmUiState.Silenced
            },
            onDone = onDone,
            onSnooze = onSnooze,
            onDismiss = onDismiss,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun AutoSnoozeTimer(
    uiState: AlarmUiState,
    secondsRemaining: Int,
    onTick: () -> Unit,
    onTimeout: () -> Unit,
) {
    LaunchedEffect(uiState) {
        if (uiState is AlarmUiState.Ringing) {
            var remaining = secondsRemaining
            while (remaining > 0) {
                delay(1000)
                onTick()
                remaining--
            }
            onTimeout()
        }
    }
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun AlarmContent(
    uiState: AlarmUiState,
    secondsRemaining: Int,
    onSilent: () -> Unit,
    onDone: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "Movement Snack",
            style = MaterialTheme.typography.headlineLarge,
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Time for a movement break!",
            style = MaterialTheme.typography.bodyLarge,
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (uiState is AlarmUiState.Ringing) {
            Text(
                text = "Auto-snooze in ${secondsRemaining}s",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        when (uiState) {
            is AlarmUiState.Ringing -> {
                RingingButtons(
                    onSilent = onSilent,
                    onSnooze = onSnooze,
                    onDismiss = onDismiss,
                )
            }
            is AlarmUiState.Silenced -> {
                SilencedButtons(
                    onDone = onDone,
                    onSnooze = onSnooze,
                    onDismiss = onDismiss,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun RingingButtons(
    onSilent: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Button(
            onClick = onSilent,
            modifier = Modifier.fillMaxWidth(0.7f),
        ) {
            Text("Silent")
        }

        Row(
            modifier = Modifier.fillMaxWidth(0.7f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Button(
                onClick = onSnooze,
                modifier = Modifier.weight(1f),
            ) {
                Text("Snooze")
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            ) {
                Text("Dismiss")
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SilencedButtons(
    onDone: () -> Unit,
    onSnooze: () -> Unit,
    onDismiss: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Button(
            onClick = onDone,
            modifier = Modifier.fillMaxWidth(0.7f),
        ) {
            Text("Done")
        }

        Row(
            modifier = Modifier.fillMaxWidth(0.7f),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Button(
                onClick = onSnooze,
                modifier = Modifier.weight(1f),
            ) {
                Text("Snooze")
            }

            Button(
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            ) {
                Text("Dismiss")
            }
        }
    }
}

private sealed class AlarmUiState {
    object Ringing : AlarmUiState()

    object Silenced : AlarmUiState()
}
