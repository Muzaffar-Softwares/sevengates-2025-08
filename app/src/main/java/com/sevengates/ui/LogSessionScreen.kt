package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import java.util.Locale
import kotlin.math.abs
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
    val groupedSets = draft.sets.groupBy { it.exercise }
    val expansionState = remember { mutableStateMapOf<String, Boolean>() }

    SevenSection(
        title = "Log strength session",
        titleStyle = SevenTextStyle.HeadlineMedium,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        groupedSets.forEach { (exercise, sets) ->
            ExerciseAccordion(
                exercise = exercise,
                sets = sets,
                isExpanded = expansionState.getOrPut(exercise) { true },
                onToggle = { expansionState[exercise] = !(expansionState[exercise] ?: true) },
                onRepsChange = onRepsChange,
                onWeightChange = onWeightChange,
            )
        }

        RpeCard(perceivedExertion = draft.perceivedExertion, onRpeChange = onRpeChange)

        Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm)) {
            SevenButton(
                onClick = onSave,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .requiredHeight(48.dp)
                        .testTag("LogSession-Save"),
            ) {
                SevenText(
                    text = "Save session",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
            SevenText(
                text = "Need to move a snack instead?",
                sevenStyle = SevenTextStyle.LabelMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenButton(
                onClick = onScheduleSnack,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .requiredHeight(48.dp)
                        .testTag("LogSession-ScheduleSnack"),
                colors =
                    ButtonDefaults.buttonColors(
                        containerColor = SevenTheme.colors.secondaryContainer,
                        contentColor = SevenTheme.colors.onSecondaryContainer,
                    ),
            ) {
                SevenText(
                    text = "Schedule movement snack",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onSecondaryContainer,
                )
            }
        }
    }
}

@Suppress("FunctionName", "LongParameterList")
@Composable
private fun ExerciseAccordion(
    exercise: String,
    sets: List<SetLogDraft>,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("LogSession-Exercise-${exercise.replace(' ', '-')}"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.Button, onClick = onToggle),
            ) {
                SevenText(text = exercise, sevenStyle = SevenTextStyle.TitleMedium)
                SevenText(
                    text = if (isExpanded) "Hide" else "Show",
                    sevenStyle = SevenTextStyle.LabelMedium,
                    color = SevenTheme.colors.secondary,
                )
            }
            if (isExpanded) {
                sets.forEach { set ->
                    SetEditorRow(
                        set = set,
                        onRepsChange = onRepsChange,
                        onWeightChange = onWeightChange,
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SetEditorRow(
    set: SetLogDraft,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
        SevenText(text = "Set ${set.setNumber}", sevenStyle = SevenTextStyle.TitleSmall)
        SevenText(
            text = "Target ${set.targetReps} reps @ ${formatWeight(set.targetWeightKg)}",
            sevenStyle = SevenTextStyle.BodySmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )
        StepperRow(
            label = "Reps",
            valueLabel = set.completedReps.toString(),
            decrement = { onRepsChange(set.id, (set.completedReps - 1).coerceAtLeast(0)) },
            increment = { onRepsChange(set.id, set.completedReps + 1) },
            rowDescription = "Adjust reps for ${set.exercise} set ${set.setNumber}",
            tag = "Reps",
        )
        StepperRow(
            label = "Weight",
            valueLabel = formatWeight(set.weightKg),
            decrement = { onWeightChange(set.id, (set.weightKg - 2.5f).coerceAtLeast(0f)) },
            increment = { onWeightChange(set.id, set.weightKg + 2.5f) },
            rowDescription = "Adjust weight for ${set.exercise} set ${set.setNumber}",
            tag = "Weight",
        )
        val repDelta = abs(set.completedReps - set.targetReps)
        if (repDelta > 2) {
            val feedbackMessage =
                if (set.completedReps > set.targetReps) {
                    "Over target by $repDelta reps. Consider trimming to stay fresh."
                } else {
                    "Under target by $repDelta reps. Logging it here will help us adjust next time."
                }
            SevenText(
                text = feedbackMessage,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.error,
            )
        }
    }
}

@Suppress("FunctionName", "LongParameterList")
@Composable
private fun StepperRow(
    label: String,
    valueLabel: String,
    decrement: () -> Unit,
    increment: () -> Unit,
    rowDescription: String,
    tag: String,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Stepper-$tag")
                .semantics { contentDescription = rowDescription },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        SevenText(text = label, sevenStyle = SevenTextStyle.BodyMedium)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AccessibleStepperButton(
                onClick = decrement,
                description = "Decrease $label",
                modifier = Modifier.testTag("Stepper-$tag-Down"),
                icon = R.drawable.ic_stepper_minus,
            )
            Text(
                text = valueLabel,
                modifier = Modifier.padding(horizontal = SevenTheme.spacing.sm),
            )
            AccessibleStepperButton(
                onClick = increment,
                description = "Increase $label",
                modifier = Modifier.testTag("Stepper-$tag-Up"),
                icon = R.drawable.ic_stepper_plus,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun AccessibleStepperButton(
    onClick: () -> Unit,
    description: String,
    modifier: Modifier = Modifier,
    icon: Int,
) {
    IconButton(
        onClick = onClick,
        modifier =
            modifier
                .minimumInteractiveComponentSize()
                .semantics { contentDescription = description }
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = {
                            repeat(3) { onClick() }
                        },
                    )
                },
    ) {
        Icon(painter = painterResource(id = icon), contentDescription = description)
    }
}

@Suppress("FunctionName")
@Composable
private fun RpeCard(
    perceivedExertion: Int,
    onRpeChange: (Int) -> Unit,
) {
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
            SevenText(
                text = "How hard did it feel today?",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            Slider(
                value = perceivedExertion.toFloat(),
                onValueChange = { onRpeChange(it.roundToInt().coerceIn(1, 10)) },
                valueRange = 1f..10f,
                steps = 8,
                modifier = Modifier.testTag("LogSession-RPE"),
                colors = SliderDefaults.colors(thumbColor = SevenTheme.colors.primary),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SevenText(text = "1 Very easy", sevenStyle = SevenTextStyle.LabelSmall)
                SevenText(text = "5 Hard", sevenStyle = SevenTextStyle.LabelSmall)
                SevenText(text = "10 Max", sevenStyle = SevenTextStyle.LabelSmall)
            }
            SevenText(
                text = "We will tune next session volume based on this",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenText(text = "RPE $perceivedExertion", sevenStyle = SevenTextStyle.LabelLarge)
        }
    }
}

private fun formatWeight(weightKg: Float): String =
    if (weightKg <= 0f) "Bodyweight" else String.format(Locale.US, "%.1f kg", weightKg)
