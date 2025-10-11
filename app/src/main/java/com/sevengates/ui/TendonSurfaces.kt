package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp

/**
 * Tendon plan/log surfaces backed by TendonExposurePlanner outputs.
 */
data class TendonExposureUiModel(
    val dateLabel: String,
    val drillName: String,
    val focus: String,
    val prescription: String,
    val notes: String,
)

data class TendonPlanUiState(
    val weekLabel: String,
    val readinessLabel: String,
    val gatingChips: List<String>,
    val exposures: List<TendonExposureUiModel>,
)

data class TendonLogUiState(
    val suggestedExposure: String,
    val painScore: Float,
    val notes: String,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun tendonPlanCard(
    state: TendonPlanUiState,
    onLogClick: () -> Unit = {},
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = state.weekLabel, style = MaterialTheme.typography.titleMedium)
            Text(text = state.readinessLabel, style = MaterialTheme.typography.bodyMedium)
            if (state.gatingChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.gatingChips.forEach { chipLabel ->
                        AssistChip(
                            onClick = {},
                            label = { Text(text = chipLabel, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            modifier = Modifier.testTag("TendonPlan-Chip-$chipLabel"),
                        )
                    }
                }
            }

            state.exposures.forEachIndexed { index, exposure ->
                Column(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("TendonPlan-Exposure-$index"),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(text = exposure.dateLabel, style = MaterialTheme.typography.labelMedium)
                    Text(text = exposure.drillName, style = MaterialTheme.typography.titleSmall)
                    Text(text = exposure.focus, style = MaterialTheme.typography.bodyMedium)
                    Text(text = exposure.prescription, style = MaterialTheme.typography.bodySmall)
                    Text(
                        text = exposure.notes,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (index < state.exposures.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                }
            }

            Button(onClick = onLogClick, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Log Exposure")
            }
        }
    }
}

@Composable
fun tendonLogCard(
    state: TendonLogUiState,
    onPainChange: (Float) -> Unit,
    onNotesChange: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(text = "Log Tendon Exposure", style = MaterialTheme.typography.titleMedium)
            Text(text = "Next: ${state.suggestedExposure}", style = MaterialTheme.typography.bodyMedium)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(text = "Pain (0-3)", style = MaterialTheme.typography.bodyMedium)
                Slider(
                    value = state.painScore.coerceIn(0f, 3f),
                    onValueChange = { onPainChange(it.coerceIn(0f, 3f)) },
                    valueRange = 0f..3f,
                    modifier = Modifier.testTag("TendonLog-PainSlider"),
                )
            }

            OutlinedTextField(
                value = state.notes,
                onValueChange = onNotesChange,
                label = { Text(text = "Notes (optional)") },
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("TendonLog-Notes"),
                minLines = 3,
            )

            Spacer(modifier = Modifier.height(8.dp))
            Button(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) {
                Text(text = "Save Log")
            }
        }
    }
}
