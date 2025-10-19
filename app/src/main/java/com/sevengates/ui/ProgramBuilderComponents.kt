package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
internal fun ProgramBuilderSelections(
    state: ProgramBuilderUiState,
    onSplitChange: (ProgramSplit) -> Unit,
    onGoalChange: (ProgramGoal) -> Unit,
    onDurationChange: (Int) -> Unit,
    onEquipmentChange: (EquipmentOption) -> Unit,
) {
    SelectionRow(
        label = "Split",
        options = state.splitOptions,
        selected = state.selectedSplit,
        labelFor = { it.label },
        onSelect = onSplitChange,
    )
    SelectionRow(
        label = "Goal",
        options = state.goalOptions,
        selected = state.selectedGoal,
        labelFor = { it.label },
        onSelect = onGoalChange,
    )
    SelectionRow(
        label = "Duration",
        options = state.durationMinutesOptions,
        selected = state.selectedDurationMinutes,
        labelFor = { "$it min" },
        onSelect = onDurationChange,
    )
    SelectionRow(
        label = "Equipment",
        options = state.equipmentOptions,
        selected = state.selectedEquipment,
        labelFor = {
            it.name
                .lowercase()
                .replace('_', ' ')
                .replaceFirstChar { ch -> ch.titlecase() }
        },
        onSelect = onEquipmentChange,
    )
}

@Suppress("FunctionName")
@Composable
internal fun ProgramBuilderDetails(
    lockedMessage: String?,
    gateProgress: List<GateProgressUi>,
    warmupSets: List<WarmupSetUi>,
) {
    if (!lockedMessage.isNullOrBlank()) {
        SevenText(
            text = lockedMessage,
            modifier = Modifier.testTag("ProgramBuilder-LockedMessage"),
            sevenStyle = SevenTextStyle.BodySmall,
            color = SevenTheme.colors.error,
        )
    }
    if (gateProgress.isNotEmpty()) {
        Row(horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm)) {
            gateProgress.forEach { gate ->
                PlannerBadge(
                    text = gate.badgeLabel,
                    modifier = Modifier.testTag("ProgramBuilder-Gate-${gate.gateId}"),
                )
            }
        }
    }
    SevenText(text = "Warm-up ladder", sevenStyle = SevenTextStyle.LabelMedium)
    warmupSets.forEachIndexed { index, warmup ->
        WarmupRow(index = index, warmup = warmup)
    }
}

@Suppress("FunctionName")
@Composable
internal fun WarmupRow(
    index: Int,
    warmup: WarmupSetUi,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        modifier = Modifier.testTag("ProgramBuilder-Warmup-$index"),
    ) {
        SevenText(text = warmup.title, sevenStyle = SevenTextStyle.BodyMedium)
        SevenText(
            text = warmup.subtitle,
            sevenStyle = SevenTextStyle.BodySmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun <T> SelectionRow(
    label: String,
    options: List<T>,
    selected: T,
    labelFor: (T) -> String,
    onSelect: (T) -> Unit,
) {
    if (options.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
        SevenText(text = label, sevenStyle = SevenTextStyle.LabelMedium)
        Row(
            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        ) {
            options.forEach { option ->
                val isSelected = option == selected
                Surface(
                    color =
                        if (isSelected) {
                            SevenTheme.colors.primary.copy(alpha = 0.12f)
                        } else {
                            SevenTheme.colors.surfaceVariant.copy(alpha = 0.4f)
                        },
                    shape = RoundedCornerShape(12.dp),
                    modifier =
                        Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { onSelect(option) },
                ) {
                    SevenText(
                        text = labelFor(option),
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = if (isSelected) SevenTheme.colors.primary else SevenTheme.colors.onSurfaceVariant,
                        modifier =
                            Modifier.padding(
                                horizontal = SevenTheme.spacing.sm,
                                vertical = SevenTheme.spacing.xs / 2,
                            ),
                    )
                }
            }
        }
    }
}
