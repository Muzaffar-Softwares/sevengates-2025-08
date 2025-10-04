package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import java.util.Locale
import kotlin.math.roundToInt

@Suppress("FunctionName", "LongParameterList", "LongMethod")
@Composable
fun LogSessionScreen(
    draft: SessionLogDraft,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onRpeChange: (Int) -> Unit,
    onSave: () -> Unit,
    onScheduleSnack: () -> Unit,
) {
    SevenSection(
        title = "Log strength session",
        titleStyle = SevenTextStyle.HeadlineMedium,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        draft.sets.forEach { set ->
            SetEditorCard(
                set = set,
                onRepsChange = onRepsChange,
                onWeightChange = onWeightChange,
            )
        }

        SevenCard(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag("LogSession-RPECard"),
        ) {
            Column(
                modifier = Modifier.padding(SevenTheme.spacing.md),
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            ) {
                SevenText(text = "Session RPE", sevenStyle = SevenTextStyle.TitleMedium)
                Text(text = "How hard did it feel today?", style = SevenTheme.typography.bodySmall)
                Slider(
                    value = draft.perceivedExertion.toFloat(),
                    onValueChange = { onRpeChange(it.roundToInt()) },
                    valueRange = 1f..10f,
                    steps = 8,
                    modifier = Modifier.testTag("LogSession-RPE"),
                )
                SevenText(text = "RPE ${draft.perceivedExertion}", sevenStyle = SevenTextStyle.LabelLarge)
            }
        }

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .requiredHeight(48.dp),
            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(modifier = Modifier.weight(1f)) {
                SevenButton(
                    onClick = onScheduleSnack,
                    modifier = Modifier.fillMaxWidth().testTag("LogSession-ScheduleSnack"),
                ) {
                    SevenText(
                        text = "Schedule movement snack",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.onPrimary,
                    )
                }
            }

            Box(modifier = Modifier.weight(1f)) {
                SevenButton(
                    onClick = onSave,
                    modifier = Modifier.fillMaxWidth().testTag("LogSession-Save"),
                ) {
                    SevenText(
                        text = "Save session",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.onPrimary,
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SetEditorCard(
    set: SetLogDraft,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("LogSession-Set-${set.id}"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "${set.exercise} — Set ${set.setNumber}", sevenStyle = SevenTextStyle.TitleSmall)
            SevenText(
                text = "Target ${set.targetReps} reps @ ${formatWeight(set.targetWeightKg)}",
                sevenStyle = SevenTextStyle.BodySmall,
            )
            StepperRow(
                label = "Reps",
                valueLabel = set.completedReps.toString(),
                decrement = { onRepsChange(set.id, (set.completedReps - 1).coerceAtLeast(0)) },
                increment = { onRepsChange(set.id, set.completedReps + 1) },
                tag = "Reps",
            )
            StepperRow(
                label = "Weight",
                valueLabel = formatWeight(set.weightKg),
                decrement = { onWeightChange(set.id, (set.weightKg - 2.5f).coerceAtLeast(0f)) },
                increment = { onWeightChange(set.id, set.weightKg + 2.5f) },
                tag = "Weight",
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun StepperRow(
    label: String,
    valueLabel: String,
    decrement: () -> Unit,
    increment: () -> Unit,
    tag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Stepper-$tag"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(text = label, sevenStyle = SevenTextStyle.BodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
                onClick = decrement,
                modifier =
                    Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("Stepper-$tag-Down"),
            ) {
                Icon(painter = painterResource(id = R.drawable.ic_stepper_minus), contentDescription = "$label minus")
            }
            Text(text = valueLabel, modifier = Modifier.padding(horizontal = SevenTheme.spacing.sm))
            IconButton(
                onClick = increment,
                modifier =
                    Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("Stepper-$tag-Up"),
            ) {
                Icon(painter = painterResource(id = R.drawable.ic_stepper_plus), contentDescription = "$label plus")
            }
        }
    }
}

private fun formatWeight(weightKg: Float): String =
    if (weightKg <= 0f) "Bodyweight" else String.format(Locale.US, "%.1f kg", weightKg)
