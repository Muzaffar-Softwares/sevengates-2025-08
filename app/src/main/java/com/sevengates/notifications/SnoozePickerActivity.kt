package com.sevengates.notifications

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sevengates.db.DatabaseProvider
import com.sevengates.db.MovementSnack
import com.sevengates.snacks.MovementSnackScheduler

class SnoozePickerActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val snackId = intent.getLongExtra(MovementSnackNotificationManager.EXTRA_SNACK_ID, -1L)
        if (snackId <= 0L) {
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }

        val preselected = intent.getLongExtra(EXTRA_SNOOZE_DURATION_MILLIS, -1L)
        if (preselected > 0) {
            applySnooze(snackId, preselected)
            return
        }

        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxSize()
                                .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement =
                            Arrangement.spacedBy(
                                16.dp,
                                Alignment.CenterVertically,
                            ),
                    ) {
                        Text(text = "Snooze movement snack")
                        Button(onClick = { applySnooze(snackId, ONE_HOUR) }) { Text("Snooze 1h") }
                        Button(onClick = { applySnooze(snackId, TWO_HOURS) }) { Text("Snooze 2h") }
                        Button(onClick = { applySnooze(snackId, FOUR_HOURS) }) { Text("Snooze 4h") }
                    }
                }
            }
        }
    }

    private fun applySnooze(
        snackId: Long,
        durationMillis: Long,
    ) {
        val dao = DatabaseProvider.get(this).movementSnackDao()
        val current = dao.getById(snackId)
        if (!current.canSnooze()) {
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }

        val now = System.currentTimeMillis()
        val newWhen = now + durationMillis
        dao.markSnoozed(snackId, newWhen)
        MovementSnackScheduler.enqueueSnack(
            context = this,
            snackId = snackId,
            showAtEpochMillis = newWhen,
            followUpDelayMillis = MovementSnackActionsReceiver.FOLLOW_UP_DELAY_MILLIS,
            existingPolicy = androidx.work.ExistingWorkPolicy.REPLACE,
        )
        setResult(Activity.RESULT_OK)
        finish()
    }

    companion object {
        const val EXTRA_SNOOZE_DURATION_MILLIS = "extra_snooze_duration_millis"

        private const val ONE_HOUR = 60 * 60 * 1000L
        private const val TWO_HOURS = 2 * 60 * 60 * 1000L
        private const val FOUR_HOURS = 4 * 60 * 60 * 1000L
    }
}

private fun MovementSnack?.canSnooze(): Boolean =
    this != null &&
        doneAtEpochMillis == null &&
        missedAtEpochMillis == null &&
        dismissedAtEpochMillis == null
