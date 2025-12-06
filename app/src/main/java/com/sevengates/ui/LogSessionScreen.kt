package com.sevengates.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.dp
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar
import kotlin.math.roundToInt

@Suppress("LongParameterList", "FunctionName")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSessionScreen(
    draft: SessionLogDraft,
    foundationState: FoundationUiState? = null,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onWeightDelta: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
    onRpeChange: (Int) -> Unit,
    onSave: () -> Unit,
    onScheduleSnack: () -> Unit,
    onBack: () -> Unit,
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit = {},
    onFoundationComplete: () -> Unit = {},
    onFoundationBalanceLog: (Int, Int) -> Unit = { _, _ -> },
    onFoundationCarryLog: (Int) -> Unit = {},
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit = {},
) {
    Scaffold(
        topBar = {
            BackTopAppBar(
                title = "Log strength session",
                onBack = onBack,
                navigationTestTag = "LogSession-Back",
            )
        },
    ) { paddingValues ->
        LogSessionContent(
            draft = draft,
            foundationState = foundationState,
            paddingValues = paddingValues,
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
            onWeightDelta = onWeightDelta,
            onRirChange = onRirChange,
            onSecondsChange = onSecondsChange,
            onToggleSide = onToggleSide,
            onAddSet = onAddSet,
            onCompleteExercise = onCompleteExercise,
            onRpeChange = onRpeChange,
            onSave = onSave,
            onScheduleSnack = onScheduleSnack,
            onFoundationDrillClick = onFoundationDrillClick,
            onFoundationComplete = onFoundationComplete,
            onFoundationBalanceLog = onFoundationBalanceLog,
            onFoundationCarryLog = onFoundationCarryLog,
            onFoundationRegress = onFoundationRegress,
        )
    }
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun LogSessionContent(
    draft: SessionLogDraft,
    foundationState: FoundationUiState?,
    paddingValues: PaddingValues,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onWeightDelta: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
    onRpeChange: (Int) -> Unit,
    onSave: () -> Unit,
    onScheduleSnack: () -> Unit,
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit,
    onFoundationComplete: () -> Unit,
    onFoundationBalanceLog: (Int, Int) -> Unit,
    onFoundationCarryLog: (Int) -> Unit,
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit,
) {
    val groupedSets = draft.sets.groupBy { it.exercise }
    val expansionState = remember { mutableStateMapOf<String, Boolean>() }
    val scrollState = rememberScrollState()

    SevenSection(
        title = null,
        titleStyle = SevenTextStyle.HeadlineMedium,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        modifier = Modifier.padding(paddingValues).verticalScroll(scrollState),
    ) {
        foundationState?.let { foundation ->
            FoundationBlock(
                drills = foundation.drills,
                progress = foundation.progress,
                tagline = foundation.tagline,
                isCompleted = foundation.isCompleted,
                expandedDrillId = foundation.expandedDrillId,
                onDrillClick = onFoundationDrillClick,
                onComplete = onFoundationComplete,
                onBalanceLog = onFoundationBalanceLog,
                onCarryLog = onFoundationCarryLog,
                onRegress = onFoundationRegress,
            )
        }
        draft.activeToast?.let { CoachToastCard(it) }
        LogSessionExercises(
            groupedSets = groupedSets,
            expansionState = expansionState,
            missingRirIds = draft.missingRirSetIds,
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
            onWeightDelta = onWeightDelta,
            onRirChange = onRirChange,
            onSecondsChange = onSecondsChange,
            onToggleSide = onToggleSide,
            onAddSet = onAddSet,
            onCompleteExercise = onCompleteExercise,
        )
        RpeCard(perceivedExertion = draft.perceivedExertion, onRpeChange = onRpeChange)
        MissingRirReminder(hasMissingRir = draft.missingRirSetIds.isNotEmpty())
        LogSessionActions(
            hasMissingRir = draft.missingRirSetIds.isNotEmpty(),
            onSave = onSave,
            onScheduleSnack = onScheduleSnack,
        )
    }
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun LogSessionExercises(
    groupedSets: Map<String, List<SetLogDraft>>,
    expansionState: MutableMap<String, Boolean>,
    missingRirIds: Set<String>,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onWeightDelta: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
) {
    groupedSets.forEach { (exercise, sets) ->
        val isExpanded = expansionState.getOrPut(exercise) { true }
        ExerciseAccordion(
            exercise = exercise,
            sets = sets,
            missingRirIds = missingRirIds,
            isExpanded = isExpanded,
            onToggle = { expansionState[exercise] = !(expansionState[exercise] ?: true) },
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
            onWeightDelta = onWeightDelta,
            onRirChange = onRirChange,
            onSecondsChange = onSecondsChange,
            onToggleSide = onToggleSide,
            onAddSet = onAddSet,
            onCompleteExercise = onCompleteExercise,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun MissingRirReminder(hasMissingRir: Boolean) {
    if (!hasMissingRir) return
    SevenText(
        text = "Select RIR for all sets to enable Save.",
        sevenStyle = SevenTextStyle.BodySmall,
        color = SevenTheme.colors.error,
        modifier = Modifier.testTag("LogSession-RIRReminder"),
    )
}

@Suppress("FunctionName")
@Composable
private fun LogSessionActions(
    hasMissingRir: Boolean,
    onSave: () -> Unit,
    onScheduleSnack: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm)) {
        SevenButton(
            onClick = onSave,
            enabled = !hasMissingRir,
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

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun ExerciseAccordion(
    exercise: String,
    sets: List<SetLogDraft>,
    missingRirIds: Set<String>,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onWeightDelta: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
) {
    val pendingRirCount = sets.count { missingRirIds.contains(it.id) }
    val summary = "${sets.size} sets • $pendingRirCount pending RIR"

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
            ExerciseAccordionHeader(
                exercise = exercise,
                summary = summary,
                onToggle = onToggle,
                onAddSet = { onAddSet(exercise) },
                onCompleteExercise = { onCompleteExercise(exercise) },
            )
            ExerciseSetList(
                isExpanded = isExpanded,
                sets = sets,
                missingRirIds = missingRirIds,
                onRepsChange = onRepsChange,
                onWeightChange = onWeightChange,
                onWeightDelta = onWeightDelta,
                onRirChange = onRirChange,
                onSecondsChange = onSecondsChange,
                onToggleSide = onToggleSide,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun ExerciseAccordionHeader(
    exercise: String,
    summary: String,
    onToggle: () -> Unit,
    onAddSet: () -> Unit,
    onCompleteExercise: () -> Unit,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(role = Role.Button, onClick = onToggle),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            SevenText(text = exercise, sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = summary,
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
                onClick = onAddSet,
                label = { Text("Add set") },
                leadingIcon = {
                    Icon(painter = painterResource(id = R.drawable.ic_stepper_plus), contentDescription = null)
                },
                modifier = Modifier.testTag("LogSession-AddSet-${exercise.replace(' ', '-')}"),
            )
            AssistChip(
                onClick = onCompleteExercise,
                label = { Text("Complete") },
                modifier = Modifier.testTag("LogSession-Complete-${exercise.replace(' ', '-')}"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun CoachToastCard(toast: CoachToastUi) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("LogSession-CoachToast"),
        border = BorderStroke(1.dp, SevenTheme.colors.secondary),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SevenText(
                text = toast.headline,
                sevenStyle = SevenTextStyle.TitleSmall,
                color = SevenTheme.colors.secondary,
            )
            SevenText(
                text = toast.detail,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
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
