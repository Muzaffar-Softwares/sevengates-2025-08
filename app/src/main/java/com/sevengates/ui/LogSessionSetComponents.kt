package com.sevengates.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import java.util.Locale

@Suppress("LongParameterList", "FunctionName")
@Composable
internal fun ExerciseSetList(
    isExpanded: Boolean,
    sets: List<SetLogDraft>,
    missingRirIds: Set<String>,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onWeightDelta: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
) {
    if (!isExpanded) return
    sets.sortedBy { it.setNumber }.forEach { set ->
        SetEditorCard(
            set = set,
            missingRir = set.id in missingRirIds,
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
            onWeightDelta = onWeightDelta,
            onRirChange = onRirChange,
            onSecondsChange = onSecondsChange,
            onToggleSide = onToggleSide,
        )
    }
}

@Suppress("FunctionName", "LongParameterList")
@Composable
internal fun SetEditorCard(
    set: SetLogDraft,
    missingRir: Boolean,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onWeightDelta: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .testTag("LogSession-Set-${set.id}"),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
    ) {
        SetEditorHeader(set = set, missingRir = missingRir)
        PrevBubbleRow(set)
        SetTargetSummary(set)
        SetControlRows(
            set = set,
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
            onWeightDelta = onWeightDelta,
            onRirChange = onRirChange,
            onSecondsChange = onSecondsChange,
            onToggleSide = onToggleSide,
        )
        SetFeedback(set)
    }
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun SetControlRows(
    set: SetLogDraft,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onWeightDelta: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
) {
    if (set.isTimed) {
        StepperRow(
            label = "Seconds",
            valueLabel = (set.completedSeconds ?: 0).toString(),
            decrement = { onSecondsChange(set.id, ((set.completedSeconds ?: 0) - 5).coerceAtLeast(0)) },
            increment = { onSecondsChange(set.id, (set.completedSeconds ?: 0) + 5) },
            rowDescription = "Adjust seconds for ${set.exercise} set ${set.setNumber}",
            tag = "Seconds",
        )
    } else {
        StepperRow(
            label = "Reps",
            valueLabel = set.completedReps.toString(),
            decrement = { onRepsChange(set.id, (set.completedReps - 1).coerceAtLeast(0)) },
            increment = { onRepsChange(set.id, set.completedReps + 1) },
            rowDescription = "Adjust reps for ${set.exercise} set ${set.setNumber}",
            tag = "Reps",
        )
    }

    StepperRow(
        label = "Weight",
        valueLabel = formatWeight(set.weightKg),
        decrement = { onWeightChange(set.id, (set.weightKg - 2.5f).coerceAtLeast(0f)) },
        increment = { onWeightChange(set.id, set.weightKg + 2.5f) },
        rowDescription = "Adjust weight for ${set.exercise} set ${set.setNumber}",
        tag = "Weight",
    )
    WeightQuickAdjustRow(setId = set.id, onWeightDelta = onWeightDelta)

    if (set.rirRequired) {
        RirChipRow(
            set = set,
            onRirChange = onRirChange,
        )
    }

    UnilateralToggleRow(set = set, onToggleSide = onToggleSide)
}

@Suppress("FunctionName")
@Composable
private fun PrevBubbleRow(set: SetLogDraft) {
    if (set.previousWeightKg == null && set.previousReps == null) return
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        SevenCard(
            border = BorderStroke(1.dp, SevenTheme.colors.outline),
            modifier = Modifier.testTag("LogSession-Prev-${set.id}"),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = SevenTheme.spacing.sm, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                SevenText("Prev", sevenStyle = SevenTextStyle.LabelSmall)
                set.previousWeightKg?.let {
                    SevenText(
                        text = formatWeight(it),
                        sevenStyle = SevenTextStyle.LabelSmall,
                    )
                }
                set.previousReps?.let {
                    SevenText(
                        text = "$it reps",
                        sevenStyle = SevenTextStyle.LabelSmall,
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun WeightQuickAdjustRow(
    setId: String,
    onWeightDelta: (String, Float) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SevenText(text = "Quick adjust", sevenStyle = SevenTextStyle.LabelSmall)
        listOf(-5f, -2.5f, 2.5f, 5f).forEach { delta ->
            val formattedDelta = String.format(Locale.US, "%.1f kg", delta)
            val label = if (delta > 0f) "+$formattedDelta" else formattedDelta
            AssistChip(
                onClick = { onWeightDelta(setId, delta) },
                label = { Text(label) },
                modifier = Modifier.testTag("LogSession-WeightDelta-$setId-$delta"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun RirChipRow(
    set: SetLogDraft,
    onRirChange: (String, Int) -> Unit,
) {
    SevenText(text = "RIR", sevenStyle = SevenTextStyle.LabelSmall)
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        for (rir in 0..5) {
            val selected = set.rir == rir
            AssistChip(
                onClick = { onRirChange(set.id, rir) },
                label = { Text("RIR $rir") },
                colors =
                    AssistChipDefaults.assistChipColors(
                        containerColor = if (selected) SevenTheme.colors.primary else SevenTheme.colors.surfaceVariant,
                        labelColor = if (selected) SevenTheme.colors.onPrimary else SevenTheme.colors.onSurfaceVariant,
                    ),
                modifier = Modifier.testTag("LogSession-RIR-${set.id}-$rir"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun UnilateralToggleRow(
    set: SetLogDraft,
    onToggleSide: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SevenText(text = "Effort applies", sevenStyle = SevenTextStyle.LabelSmall)
        val label =
            when (set.unilateralSide?.name) {
                "Left" -> "Left only"
                "Right" -> "Right only"
                else -> "Both sides"
            }
        AssistChip(
            onClick = { onToggleSide(set.id) },
            label = { Text(label) },
            modifier = Modifier.testTag("LogSession-Side-${set.id}"),
        )
    }
}
