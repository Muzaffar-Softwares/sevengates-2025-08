package com.sevengates.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sevengates.R
import com.sevengates.data.ExerciseDemoAsset
import com.sevengates.data.ExerciseDemoCatalog
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.ui.components.BackTopAppBar

@Suppress("LongParameterList", "FunctionName")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogSessionScreen(
    draft: SessionLogDraft,
    foundationState: FoundationUiState? = null,
    exerciseDemoCatalog: ExerciseDemoCatalog? = null,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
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
            exerciseDemoCatalog = exerciseDemoCatalog,
            paddingValues = paddingValues,
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
            onRirChange = onRirChange,
            onSecondsChange = onSecondsChange,
            onToggleSide = onToggleSide,
            onAddSet = onAddSet,
            onCompleteExercise = onCompleteExercise,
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
    exerciseDemoCatalog: ExerciseDemoCatalog?,
    paddingValues: PaddingValues,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
    onRirChange: (String, Int) -> Unit,
    onSecondsChange: (String, Int) -> Unit,
    onToggleSide: (String) -> Unit,
    onAddSet: (String) -> Unit,
    onCompleteExercise: (String) -> Unit,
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
    val resolvedExerciseDemoCatalog = exerciseDemoCatalog ?: rememberExerciseDemoCatalog()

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
                exerciseDemoCatalog = resolvedExerciseDemoCatalog,
            )
        }
        if (draft.mode == StrengthSessionMode.MODIFIED) {
            ModifiedStrengthBanner(reason = draft.modeReason)
        }
        draft.activeToast?.let { CoachToastCard(it) }
        LogSessionExercises(
            groupedSets = groupedSets,
            exerciseDemoCatalog = resolvedExerciseDemoCatalog,
            expansionState = expansionState,
            missingRirIds = draft.missingRirSetIds,
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
            onRirChange = onRirChange,
            onSecondsChange = onSecondsChange,
            onToggleSide = onToggleSide,
            onAddSet = onAddSet,
            onCompleteExercise = onCompleteExercise,
        )
        MissingRirReminder(hasMissingRir = draft.missingRirSetIds.isNotEmpty())
        LogSessionActions(
            hasMissingRir = draft.missingRirSetIds.isNotEmpty(),
            onSave = onSave,
            onScheduleSnack = onScheduleSnack,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun ModifiedStrengthBanner(reason: String?) {
    SevenCard(
        modifier = Modifier.fillMaxWidth().testTag("LogSession-ModifiedBanner"),
        border = BorderStroke(1.dp, SevenTheme.colors.tertiary),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        ) {
            SevenText(
                text = "Modified for recovery",
                sevenStyle = SevenTextStyle.TitleSmall,
                color = SevenTheme.colors.tertiary,
            )
            SevenText(
                text = reason ?: "Lower volume/intensity today to protect recovery.",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenText(
                text = "Keep effort submaximal and avoid pushing grinders.",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("LongParameterList", "FunctionName")
@Composable
private fun LogSessionExercises(
    groupedSets: Map<String, List<SetLogDraft>>,
    exerciseDemoCatalog: ExerciseDemoCatalog,
    expansionState: MutableMap<String, Boolean>,
    missingRirIds: Set<String>,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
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
            demo = exerciseDemoCatalog.demoForExerciseName(exercise),
            sets = sets,
            missingRirIds = missingRirIds,
            isExpanded = isExpanded,
            onToggle = { expansionState[exercise] = !(expansionState[exercise] ?: true) },
            onRepsChange = onRepsChange,
            onWeightChange = onWeightChange,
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
    demo: ExerciseDemoAsset? = null,
    sets: List<SetLogDraft>,
    missingRirIds: Set<String>,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onRepsChange: (String, Int) -> Unit,
    onWeightChange: (String, Float) -> Unit,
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
            if (isExpanded) {
                demo?.let {
                    ExerciseDemoCard(demo = it)
                }
            }
            ExerciseSetList(
                isExpanded = isExpanded,
                sets = sets,
                missingRirIds = missingRirIds,
                onRepsChange = onRepsChange,
                onWeightChange = onWeightChange,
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
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            SevenText(
                text = exercise,
                sevenStyle = SevenTextStyle.TitleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            SevenText(
                text = summary,
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(start = SevenTheme.spacing.sm),
        ) {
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
