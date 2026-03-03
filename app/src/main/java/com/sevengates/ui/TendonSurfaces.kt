package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenChip
import com.sevengates.designsystem.components.SevenChipState
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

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
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenText(text = state.weekLabel, sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(text = state.readinessLabel, sevenStyle = SevenTextStyle.BodyMedium)
            if (state.gatingChips.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    state.gatingChips.forEach { chipLabel ->
                        SevenChip(
                            text = chipLabel,
                            state = SevenChipState(selected = false),
                            onClick = {},
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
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
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                ) {
                    SevenText(text = exposure.dateLabel, sevenStyle = SevenTextStyle.LabelMedium)
                    SevenText(text = exposure.drillName, sevenStyle = SevenTextStyle.TitleSmall)
                    SevenText(text = exposure.focus, sevenStyle = SevenTextStyle.BodyMedium)
                    SevenText(text = exposure.prescription, sevenStyle = SevenTextStyle.BodySmall)
                    SevenText(
                        text = exposure.notes,
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                }
                if (index < state.exposures.lastIndex) {
                    HorizontalDivider(modifier = Modifier.padding(vertical = SevenTheme.spacing.sm))
                }
            }

            SevenButton(onClick = onLogClick, modifier = Modifier.fillMaxWidth()) {
                SevenText(
                    text = "Log Exposure",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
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
    SevenCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenText(text = "Log Tendon Exposure", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = "Next: ${state.suggestedExposure}",
                sevenStyle = SevenTextStyle.BodyMedium,
            )

            Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
                SevenText(text = "Pain (0-3)", sevenStyle = SevenTextStyle.BodyMedium)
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

            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            SevenButton(onClick = onSubmit, modifier = Modifier.fillMaxWidth()) {
                SevenText(
                    text = "Save Log",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
    }
}
