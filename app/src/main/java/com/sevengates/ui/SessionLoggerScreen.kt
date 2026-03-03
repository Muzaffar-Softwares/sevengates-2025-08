@file:Suppress("TooManyFunctions")

package com.sevengates.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenAccordion
import com.sevengates.designsystem.components.SevenAccordionState
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar

/**
 * SessionLogger screen for logging completed sessions with deviation tracking.
 *
 * Requirements: 6.1, 6.4
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
fun SessionLoggerScreen(
    state: SessionLogState,
    onSetUpdate: (Int, SetLog) -> Unit,
    onSave: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    onToggleExpand: ((String) -> Unit)? = null,
    onSecondaryAction: (() -> Unit)? = null,
    onScheduleSnack: (() -> Unit)? = null,
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Log Session",
                onBack = onBack,
                navigationTestTag = "SessionLogger-Back",
            )
        },
        modifier = modifier,
    ) { paddingValues ->
        Column(
            modifier =
                Modifier
                    .padding(paddingValues)
                    .padding(horizontal = SevenTheme.spacing.md)
                    .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            // Exercise accordions
            state.exercises.forEachIndexed { exerciseIndex, exercise ->
                SessionLoggerExerciseAccordion(
                    exercise = exercise,
                    exerciseIndex = exerciseIndex,
                    deviations = state.deviations,
                    onSetUpdate = onSetUpdate,
                    onToggleExpand = onToggleExpand,
                )
            }

            // Action bar with hierarchy (Requirements: 6.5)
            SessionLoggerActionBar(
                onSave = onSave,
                onSecondaryAction = onSecondaryAction,
                showSnackSuggestion = state.showSnackSchedulingSuggestion,
                onScheduleSnack = onScheduleSnack,
            )
        }
    }
}

/**
 * Action bar with proper button hierarchy.
 * Primary action (Save) uses filled styling, secondary actions use outlined styling.
 * Requirements: 6.5
 */
@Suppress("FunctionName", "LongMethod")
@Composable
private fun SessionLoggerActionBar(
    onSave: () -> Unit,
    onSecondaryAction: (() -> Unit)?,
    showSnackSuggestion: Boolean,
    onScheduleSnack: (() -> Unit)?,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
    ) {
        // Primary action: Save session (filled styling)
        Box(modifier = Modifier.testTag("SessionLogger-Save-Filled")) {
            SevenButton(
                onClick = onSave,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("SessionLogger-Save"),
            ) {
                SevenText(
                    text = "Save session",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }

        // Secondary action (outlined styling)
        if (onSecondaryAction != null) {
            Box(modifier = Modifier.testTag("SessionLogger-SecondaryAction-Outlined")) {
                SevenButton(
                    onClick = onSecondaryAction,
                    colors =
                        ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = SevenTheme.colors.primary,
                        ),
                    border = BorderStroke(1.dp, SevenTheme.colors.primary),
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("SessionLogger-SecondaryAction"),
                ) {
                    SevenText(
                        text = "Add notes",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.primary,
                    )
                }
            }
        }

        // Snack scheduling suggestion (post-save flow)
        if (showSnackSuggestion && onScheduleSnack != null) {
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            SevenCard(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("SessionLogger-SnackSuggestion"),
            ) {
                Column(
                    modifier = Modifier.padding(SevenTheme.spacing.md),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    SevenText(
                        text = "Great session! Schedule a movement snack?",
                        sevenStyle = SevenTextStyle.BodyMedium,
                    )
                    SevenButton(
                        onClick = onScheduleSnack,
                        colors =
                            ButtonDefaults.buttonColors(
                                containerColor = Color.Transparent,
                                contentColor = SevenTheme.colors.primary,
                            ),
                        border = BorderStroke(1.dp, SevenTheme.colors.primary),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        SevenText(
                            text = "Schedule snack",
                            sevenStyle = SevenTextStyle.LabelLarge,
                            color = SevenTheme.colors.primary,
                        )
                    }
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SessionLoggerExerciseAccordion(
    exercise: ExerciseLog,
    exerciseIndex: Int,
    deviations: List<Deviation>,
    onSetUpdate: (Int, SetLog) -> Unit,
    onToggleExpand: ((String) -> Unit)?,
) {
    val expandedState = remember { mutableStateOf(exercise.expanded) }
    val exerciseTag = exercise.exerciseName.replace(" ", "-")

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("SessionLogger-Accordion-$exerciseTag"),
    ) {
        SevenAccordion(
            title = exercise.exerciseName,
            state =
                SevenAccordionState(
                    expanded = expandedState.value,
                    onExpandChange = { newExpanded ->
                        expandedState.value = newExpanded
                        onToggleExpand?.invoke(exercise.exerciseId)
                    },
                ),
            modifier = Modifier.padding(SevenTheme.spacing.sm),
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            ) {
                exercise.sets.forEachIndexed { setIndex, set ->
                    val deviation =
                        deviations.find {
                            it.exerciseId == exercise.exerciseId && it.setIndex == setIndex
                        }
                    SessionLoggerSetRow(
                        set = set,
                        setIndex = setIndex,
                        exerciseId = exercise.exerciseId,
                        deviation = deviation,
                        onSetUpdate = { updatedSet ->
                            onSetUpdate(exerciseIndex, updatedSet)
                        },
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName", "UnusedParameter")
@Composable
private fun SessionLoggerSetRow(
    set: SetLog,
    setIndex: Int,
    exerciseId: String,
    deviation: Deviation?,
    onSetUpdate: (SetLog) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("SessionLogger-SetRow-$setIndex"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SevenText(
                text = "Set ${set.setNumber}",
                sevenStyle = SevenTextStyle.LabelMedium,
                modifier = Modifier.weight(1f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SevenText(
                    text = "${set.actualReps} reps",
                    sevenStyle = SevenTextStyle.BodyMedium,
                )
                SevenText(
                    text = "${set.actualWeight}kg",
                    sevenStyle = SevenTextStyle.BodyMedium,
                )
                // Deviation indicator for rep deviations > 2
                if (deviation != null && deviation.type == DeviationType.REPS && deviation.magnitude > 2) {
                    DeviationIndicator(
                        exerciseId = exerciseId,
                        setIndex = setIndex,
                    )
                }
            }
        }

        // Coaching feedback for weight deviations > 10%
        if (deviation != null && deviation.type == DeviationType.WEIGHT && deviation.magnitude > 10) {
            CoachingFeedback(
                exerciseId = exerciseId,
                setIndex = setIndex,
                magnitude = deviation.magnitude,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun DeviationIndicator(
    exerciseId: String,
    setIndex: Int,
) {
    Box(
        modifier =
            Modifier
                .size(12.dp)
                .background(
                    color = SevenTheme.colors.error,
                    shape = CircleShape,
                )
                .testTag("SessionLogger-DeviationIndicator-$exerciseId-$setIndex"),
    )
}

@Suppress("FunctionName")
@Composable
private fun CoachingFeedback(
    exerciseId: String,
    setIndex: Int,
    magnitude: Int,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = SevenTheme.spacing.xs)
                .testTag("SessionLogger-CoachingFeedback-$exerciseId-$setIndex"),
    ) {
        SevenText(
            text = "Weight deviation of $magnitude% detected. Consider adjusting for next session.",
            sevenStyle = SevenTextStyle.BodySmall,
            color = SevenTheme.colors.onSurfaceVariant,
            modifier = Modifier.padding(SevenTheme.spacing.sm),
        )
    }
}
