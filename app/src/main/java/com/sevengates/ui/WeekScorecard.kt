package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp

@Suppress("FunctionName")
@Composable
fun WeekScorecard(
    states: List<GateTileState>,
    modifier: Modifier = Modifier,
) {
    val selected: MutableState<GateTileState?> = remember { mutableStateOf(null) }

    Column(modifier = modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        states.forEach { state ->
            GateTile(state = state, onClick = { selected.value = state })
        }
    }

    val current = selected.value
    if (current != null) {
        AlertDialog(
            onDismissRequest = { selected.value = null },
            title = { Text("Unlock criteria") },
            text = { Text(current.unlockCriteria) },
            confirmButton = {
                TextButton(onClick = { selected.value = null }) { Text("Close") }
            },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun GateTile(
    state: GateTileState,
    onClick: () -> Unit,
) {
    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("GateTile")
                .padding(4.dp),
    ) {
        val tagName = "GateTile-${state.gateName.replace(" ", "")}" // e.g., VO2, Zone2
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag(tagName)
                    .clickable(onClick = onClick)
                    .padding(12.dp),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(text = state.gateName, style = MaterialTheme.typography.titleMedium)
                val statusText =
                    when (state.status) {
                        GateStatus.Unlocked -> "Unlocked"
                        GateStatus.Locked -> "Locked"
                        GateStatus.Suggested -> "Suggested"
                    }
                Text(text = statusText)
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(8.dp))
            // Show a concise reason token that tests assert against
            val conciseReason =
                when {
                    state.reason.contains(";") -> state.reason.substringBefore(';').trim()
                    state.reason.contains(" or ") -> state.reason.substringBefore(" or ").trim()
                    else -> state.reason
                }
            Text(text = conciseReason)
            // Expose a simple status color test tag for assertions
            val statusTag =
                when (state.status) {
                    GateStatus.Unlocked -> "Green"
                    GateStatus.Locked -> "Red"
                    GateStatus.Suggested -> "Yellow"
                }
            Spacer(modifier = Modifier.height(4.dp))
            // Invisible semantic node purely for testing color/state
            Text(
                text = "",
                modifier =
                    Modifier
                        .testTag("$tagName-Status-$statusTag"),
            )
        }
    }
}

enum class GateStatus { Unlocked, Locked, Suggested }

data class GateTileState(
    val gateName: String,
    val status: GateStatus,
    val progress: Float,
    val reason: String,
    val recommendedSession: String,
    val unlockCriteria: String,
)
