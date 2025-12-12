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
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenAccordion
import com.sevengates.designsystem.components.SevenAccordionState
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSlider
import com.sevengates.designsystem.components.SevenSliderConfig
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar
import kotlin.math.roundToInt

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
    onRpeChange: (Int) -> Unit,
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

            // RPE Card with anchor labels
            SessionLoggerRpeCard(
                overallRpe = state.overallRpe,
                onRpeChange = onRpeChange,
            )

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

@Suppress("FunctionName")
@Composable
private fun SessionLoggerRpeCard(
    overallRpe: Int,
    onRpeChange: (Int) -> Unit,
) {
    val showTooltip = remember { mutableStateOf(false) }

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("SessionLogger-RPECard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            // Title row with "Why this matters" help icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SevenText(
                    text = "Session RPE",
                    sevenStyle = SevenTextStyle.TitleMedium,
                )
                RpeWhyThisMattersIcon(
                    onClick = { showTooltip.value = !showTooltip.value },
                )
            }

            // "Why this matters" tooltip (Requirements: 13.1, 13.2, 13.3)
            if (showTooltip.value) {
                RpeWhyThisMattersTooltip()
            }

            SevenSlider(
                value = overallRpe.toFloat(),
                onValueChange = { onRpeChange(it.roundToInt().coerceIn(1, 10)) },
                valueRange = 1f..10f,
                config =
                    SevenSliderConfig(
                        steps = 8,
                        anchorLabels =
                            mapOf(
                                1f to "1 Very easy",
                                5f to "5 Hard",
                                10f to "10 Max",
                            ),
                    ),
                modifier = Modifier.testTag("SessionLogger-RPE"),
            )

            SevenText(
                text = "We will tune next session volume based on this",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )

            SevenText(
                text = "RPE $overallRpe",
                sevenStyle = SevenTextStyle.LabelLarge,
            )

            // RPE Impact Explanation (Requirements: 13.1)
            RpeImpactExplanation(overallRpe = overallRpe)

            // Connection to next session prescription (Requirements: 13.2)
            RpeNextSessionConnection(overallRpe = overallRpe)
        }
    }
}

/**
 * "Why this matters" help icon for RPE feedback loop.
 * Requirements: 13.1, 13.2, 13.3
 */
@Suppress("FunctionName")
@Composable
private fun RpeWhyThisMattersIcon(onClick: () -> Unit) {
    Box(
        modifier =
            Modifier
                .size(24.dp)
                .testTag("SessionLogger-RPE-WhyThisMatters"),
        contentAlignment = Alignment.Center,
    ) {
        SevenButton(
            onClick = onClick,
            colors =
                ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent,
                    contentColor = SevenTheme.colors.primary,
                ),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp),
            modifier = Modifier.size(24.dp),
        ) {
            SevenText(
                text = "?",
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.primary,
            )
        }
    }
}

/**
 * Tooltip content explaining why RPE matters.
 * Requirements: 13.1, 13.2, 13.3
 */
@Suppress("FunctionName")
@Composable
private fun RpeWhyThisMattersTooltip() {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("SessionLogger-RPE-WhyThisMattersTooltip"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.sm),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        ) {
            SevenText(
                text = "Why RPE matters",
                sevenStyle = SevenTextStyle.LabelMedium,
            )
            SevenText(
                text =
                    "Your RPE rating helps the Gate Engine understand how hard this session felt. " +
                        "This data is used to calculate your readiness and adjust future session volumes " +
                        "to optimize your training while preventing overtraining.",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

/**
 * Impact explanation showing how RPE affects future sessions.
 * Requirements: 13.1
 */
@Suppress("FunctionName")
@Composable
private fun RpeImpactExplanation(overallRpe: Int) {
    val impactText =
        when {
            overallRpe <= 3 -> "Session felt easy. Volume may increase next time."
            overallRpe <= 6 -> "Good effort level. Training is on track."
            overallRpe <= 8 -> "Challenging session. Recovery will be factored in."
            else -> "Very hard session. Volume will be reduced to aid recovery."
        }

    SevenText(
        text = impactText,
        sevenStyle = SevenTextStyle.BodySmall,
        color = SevenTheme.colors.onSurfaceVariant,
        modifier = Modifier.testTag("SessionLogger-RPE-ImpactExplanation"),
    )
}

/**
 * Connection to next session prescription based on RPE.
 * Requirements: 13.2
 */
@Suppress("FunctionName")
@Composable
private fun RpeNextSessionConnection(overallRpe: Int) {
    val connectionText =
        when {
            overallRpe >= 9 -> "Next session: Reduced volume recommended"
            overallRpe >= 7 -> "Next session: Standard progression"
            else -> "Next session: May include volume increase"
        }

    SevenText(
        text = connectionText,
        sevenStyle = SevenTextStyle.BodySmall,
        color = SevenTheme.colors.primary,
        modifier = Modifier.testTag("SessionLogger-RPE-NextSessionConnection"),
    )
}
