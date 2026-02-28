package com.sevengates.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

/**
 * SetAccordion is a composite component for logging exercise sets with inline validation.
 * Reduces scroll fatigue by collapsing multi-set exercises and provides immediate feedback
 * when logged values differ significantly from targets.
 *
 * Requirements: 6.1, 6.2
 * - 6.1: Highlights rep deviations >2 from target with visual indicator
 * - 6.2: Shows coaching feedback for weight deviations >10% from target
 *
 * @param exerciseLog The exercise log containing sets to display
 * @param onSetUpdate Callback when a set is updated (setId, updatedSetLog)
 * @param onExpandChange Callback when expand/collapse state changes
 * @param modifier Optional modifier for the component
 */
@Suppress("FunctionName")
@Composable
fun SetAccordion(
    exerciseLog: ExerciseLog,
    onSetUpdate: (String, SetLog) -> Unit,
    onExpandChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rotationAngle by animateFloatAsState(
        targetValue = if (exerciseLog.expanded) 180f else 0f,
        label = "set_accordion_rotation",
    )

    SevenCard(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("SetAccordion-${exerciseLog.exerciseId}"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            // Header row with exercise name, set count badge, and expand icon
            SetAccordionHeader(
                exerciseName = exerciseLog.exerciseName,
                setCount = exerciseLog.sets.size,
                expanded = exerciseLog.expanded,
                rotationAngle = rotationAngle,
                onToggle = { onExpandChange(!exerciseLog.expanded) },
            )

            // Expandable content with sets
            AnimatedVisibility(
                visible = exerciseLog.expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut(),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    exerciseLog.sets.forEach { setLog ->
                        SetRow(
                            setLog = setLog,
                            onSetUpdate = { updatedSet -> onSetUpdate(setLog.setId, updatedSet) },
                        )
                    }
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SetAccordionHeader(
    exerciseName: String,
    setCount: Int,
    expanded: Boolean,
    rotationAngle: Float,
    onToggle: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SevenText(
            text = exerciseName,
            sevenStyle = SevenTextStyle.TitleMedium,
            modifier = Modifier.weight(1f),
        )

        Spacer(modifier = Modifier.width(SevenTheme.spacing.sm))

        // Set count badge
        SevenText(
            text = "$setCount sets",
            sevenStyle = SevenTextStyle.LabelSmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )

        Spacer(modifier = Modifier.width(SevenTheme.spacing.sm))

        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = if (expanded) "Collapse" else "Expand",
            tint = SevenTheme.colors.onSurfaceVariant,
            modifier = Modifier.rotate(rotationAngle),
        )
    }
}

@Suppress("FunctionName", "UnusedParameter")
@Composable
private fun SetRow(
    setLog: SetLog,
    onSetUpdate: (SetLog) -> Unit,
) {
    val hasRepDeviation = DeviationDetector.hasSignificantRepDeviation(setLog)
    val hasWeightDeviation = DeviationDetector.hasSignificantWeightDeviation(setLog)

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("SetAccordion-SetRow-${setLog.setId}"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Set header with number and target info
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SevenText(
                text = "Set ${setLog.setNumber}",
                sevenStyle = SevenTextStyle.TitleSmall,
            )
            SevenText(
                text = "Target: ${setLog.targetReps} reps @ ${formatWeightDisplay(setLog.targetWeightKg)}",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }

        // Completed values with deviation highlighting
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            SevenText(
                text = "Completed: ${setLog.completedReps} reps @ ${formatWeightDisplay(setLog.completedWeightKg)}",
                sevenStyle = SevenTextStyle.BodyMedium,
            )
        }

        // Rep deviation indicator (Requirement 6.1)
        if (hasRepDeviation) {
            DeviationIndicator(
                setId = setLog.setId,
                deviation = setLog.repDeviation,
                isOverTarget = setLog.completedReps > setLog.targetReps,
            )
        }

        // Weight deviation coaching tooltip (Requirement 6.2)
        if (hasWeightDeviation) {
            CoachingTooltip(
                setId = setLog.setId,
                deviationPercent = setLog.weightDeviationPercent,
                isOverTarget = setLog.completedWeightKg > setLog.targetWeightKg,
            )
        }
    }
}

/**
 * Visual indicator for significant rep deviations (>2 from target).
 * Requirement 6.1: THE SevenDomains System SHALL highlight the deviation with a visual indicator
 */
@Suppress("FunctionName")
@Composable
private fun DeviationIndicator(
    setId: String,
    deviation: Int,
    isOverTarget: Boolean,
) {
    val message =
        if (isOverTarget) {
            "Over target by $deviation reps"
        } else {
            "Under target by $deviation reps"
        }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = SevenTheme.colors.error.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp),
                )
                .padding(horizontal = SevenTheme.spacing.sm, vertical = 4.dp)
                .testTag("SetAccordion-Deviation-$setId"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = "Deviation warning",
            tint = SevenTheme.colors.error,
        )
        Spacer(modifier = Modifier.width(SevenTheme.spacing.xs))
        SevenText(
            text = message,
            sevenStyle = SevenTextStyle.LabelSmall,
            color = SevenTheme.colors.error,
        )
    }
}

/**
 * Coaching tooltip for significant weight deviations (>10% from target).
 * Requirement 6.2: THE SevenDomains System SHALL display coaching feedback explaining the impact
 */
@Suppress("FunctionName")
@Composable
private fun CoachingTooltip(
    setId: String,
    deviationPercent: Float,
    isOverTarget: Boolean,
) {
    val percentDisplay = (deviationPercent * 100).toInt()
    val direction = if (isOverTarget) "above" else "below"
    val impact =
        if (isOverTarget) {
            "This may increase fatigue. Consider adjusting next session."
        } else {
            "This may reduce training stimulus. Consider adjusting next session."
        }

    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .background(
                    color = SevenTheme.colors.secondary.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(4.dp),
                )
                .padding(SevenTheme.spacing.sm)
                .testTag("SetAccordion-CoachingTooltip-$setId"),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        SevenText(
            text = "Weight differs from target by $percentDisplay% ($direction)",
            sevenStyle = SevenTextStyle.LabelSmall,
            color = SevenTheme.colors.secondary,
        )
        SevenText(
            text = impact,
            sevenStyle = SevenTextStyle.BodySmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )
    }
}

private fun formatWeightDisplay(weightKg: Float): String =
    if (weightKg <= 0f) "Bodyweight" else String.format(java.util.Locale.US, "%.1f kg", weightKg)
