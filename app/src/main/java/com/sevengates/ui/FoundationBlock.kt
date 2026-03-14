@file:Suppress("TooManyFunctions")

package com.sevengates.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sevengates.data.ExerciseDemoCatalog
import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrill
import com.sevengates.data.FoundationProgress
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

/**
 * Displays a single drill with expandable coaching cues.
 * Long-press to access regress level option.
 *
 * Requirements: 2.1, 2.2, 2.3, 2.4, 3.1
 */
@OptIn(ExperimentalFoundationApi::class)
@Suppress("FunctionName")
@Composable
fun DrillCard(
    drill: FoundationDrill,
    isExpanded: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    SevenCard(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("DrillCard-${drill.id}")
                .combinedClickable(
                    onClick = onClick,
                    onLongClick = onLongClick,
                ),
    ) {
        DrillCardHeader(
            name = drill.name,
            level = drill.level,
            prescription = drill.prescription,
            isExpanded = isExpanded,
        )
        DrillCardExpandedContent(
            drill = drill,
            isExpanded = isExpanded,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun DrillCardHeader(
    name: String,
    level: Int,
    prescription: String,
    isExpanded: Boolean,
) {
    val rotationAngle = if (isExpanded) 180f else 0f
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            ) {
                SevenText(
                    text = name,
                    sevenStyle = SevenTextStyle.TitleMedium,
                )
                LevelBadge(level = level)
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.xs))
            SevenText(
                text = prescription,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }

        Icon(
            imageVector = Icons.Default.KeyboardArrowDown,
            contentDescription = if (isExpanded) "Collapse" else "Expand",
            tint = SevenTheme.colors.onSurfaceVariant,
            modifier = Modifier.rotate(rotationAngle),
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun DrillCardExpandedContent(
    drill: FoundationDrill,
    isExpanded: Boolean,
) {
    AnimatedVisibility(
        visible = isExpanded,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(top = SevenTheme.spacing.md),
        ) {
            drill.demo?.let { demo ->
                ExerciseDemoCard(
                    demo = demo,
                    modifier = Modifier.padding(bottom = SevenTheme.spacing.md),
                )
            }
            DrillCuesList(cues = drill.cues)
        }
    }
}

/**
 * Displays a level badge (L1/L2/L3) for a drill.
 */
@Suppress("FunctionName")
@Composable
private fun LevelBadge(
    level: Int,
    modifier: Modifier = Modifier,
) {
    val badgeText = "L$level"
    val badgeColor =
        when (level) {
            1 -> SevenTheme.colors.primary
            2 -> SevenTheme.colors.secondary
            3 -> SevenTheme.colors.tertiary
            else -> SevenTheme.colors.primary
        }

    androidx.compose.foundation.layout.Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(4.dp))
                .background(badgeColor.copy(alpha = 0.12f))
                .padding(horizontal = SevenTheme.spacing.sm, vertical = 2.dp)
                .semantics { contentDescription = "Level $level" }
                .testTag("LevelBadge-$level"),
    ) {
        SevenText(
            text = badgeText,
            sevenStyle = SevenTextStyle.LabelSmall,
            color = badgeColor,
        )
    }
}

/**
 * Displays coaching cues as a numbered list.
 *
 * Requirements: 2.3, 2.4
 */
@Suppress("FunctionName")
@Composable
fun DrillCuesList(
    cues: List<String>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("DrillCuesList"),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
    ) {
        cues.forEachIndexed { index, cue ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
            ) {
                SevenText(
                    text = "${index + 1}.",
                    sevenStyle = SevenTextStyle.BodyMedium,
                    color = SevenTheme.colors.primary,
                    modifier = Modifier.width(24.dp),
                )
                SevenText(
                    text = cue,
                    sevenStyle = SevenTextStyle.BodyMedium,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/**
 * Dialog for logging carry drill performance (total weight carried).
 *
 * Requirements: 5.1, 5.2
 */
@Suppress("FunctionName", "LongMethod")
@Composable
fun CarryLogDialog(
    onSave: (weightLbs: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var weightInput by remember { mutableStateOf("") }
    var weightError by remember { mutableStateOf<String?>(null) }

    fun validateWeight(input: String): Pair<Int?, String?> {
        if (input.isBlank()) return null to "Required"
        val value = input.toIntOrNull()
        return when {
            value == null -> null to "Enter a number"
            value < 0 -> null to "Must be 0 or more"
            value > 500 -> null to "Max 500 lbs"
            else -> value to null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("CarryLogDialog"),
        title = {
            SevenText(
                text = Copy.Foundation.carryPromptTitle,
                sevenStyle = SevenTextStyle.TitleLarge,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            ) {
                SevenText(
                    text = Copy.Foundation.carryGuidanceHint,
                    sevenStyle = SevenTextStyle.BodySmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                    modifier = Modifier.testTag("CarryLogDialog-GuidanceHint"),
                )
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = {
                        weightInput = it
                        weightError = validateWeight(it).second
                    },
                    label = { SevenText(text = Copy.Foundation.carryWeightLabel) },
                    isError = weightError != null,
                    supportingText = weightError?.let { { SevenText(text = it, color = SevenTheme.colors.error) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("CarryLogDialog-WeightInput"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val (weightValue, weightErr) = validateWeight(weightInput)
                    weightError = weightErr
                    if (weightValue != null) {
                        onSave(weightValue)
                    }
                },
                modifier = Modifier.testTag("CarryLogDialog-SaveButton"),
            ) {
                SevenText(text = Copy.Foundation.carrySaveButton)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("CarryLogDialog-CancelButton"),
            ) {
                SevenText(text = Copy.Foundation.carryCancelButton)
            }
        },
    )
}

/**
 * Dialog for logging balance drill performance (left and right leg duration).
 *
 * Requirements: 3.1, 3.2
 */
@Suppress("FunctionName", "LongMethod")
@Composable
fun BalanceLogDialog(
    onSave: (leftSeconds: Int, rightSeconds: Int) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var leftInput by remember { mutableStateOf("") }
    var rightInput by remember { mutableStateOf("") }
    var leftError by remember { mutableStateOf<String?>(null) }
    var rightError by remember { mutableStateOf<String?>(null) }

    fun validateInput(input: String): Pair<Int?, String?> {
        if (input.isBlank()) return null to "Required"
        val value = input.toIntOrNull()
        return when {
            value == null -> null to "Enter a number"
            value < 0 -> null to "Must be 0 or more"
            value > 300 -> null to "Max 300 seconds"
            else -> value to null
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("BalanceLogDialog"),
        title = {
            SevenText(
                text = Copy.Foundation.balancePromptTitle,
                sevenStyle = SevenTextStyle.TitleLarge,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            ) {
                OutlinedTextField(
                    value = leftInput,
                    onValueChange = {
                        leftInput = it
                        leftError = validateInput(it).second
                    },
                    label = { SevenText(text = Copy.Foundation.balanceLeftLabel) },
                    isError = leftError != null,
                    supportingText = leftError?.let { { SevenText(text = it, color = SevenTheme.colors.error) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("BalanceLogDialog-LeftInput"),
                )
                OutlinedTextField(
                    value = rightInput,
                    onValueChange = {
                        rightInput = it
                        rightError = validateInput(it).second
                    },
                    label = { SevenText(text = Copy.Foundation.balanceRightLabel) },
                    isError = rightError != null,
                    supportingText = rightError?.let { { SevenText(text = it, color = SevenTheme.colors.error) } },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .testTag("BalanceLogDialog-RightInput"),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val (leftValue, leftErr) = validateInput(leftInput)
                    val (rightValue, rightErr) = validateInput(rightInput)
                    leftError = leftErr
                    rightError = rightErr
                    if (leftValue != null && rightValue != null) {
                        onSave(leftValue, rightValue)
                    }
                },
                modifier = Modifier.testTag("BalanceLogDialog-SaveButton"),
            ) {
                SevenText(text = Copy.Foundation.balanceSaveButton)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("BalanceLogDialog-CancelButton"),
            ) {
                SevenText(text = Copy.Foundation.balanceCancelButton)
            }
        },
    )
}

/**
 * Dialog for confirming level regression for a Foundation category.
 *
 * Requirements: 3.1
 */
@Suppress("FunctionName")
@Composable
fun RegressLevelDialog(
    category: FoundationCategory,
    currentLevel: Int,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val categoryName = category.name.lowercase().replaceFirstChar { it.uppercase() }.replace("_", " ")
    val canRegress = currentLevel > 1

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = modifier.testTag("RegressLevelDialog"),
        title = {
            SevenText(
                text = Copy.Foundation.regressDialogTitle,
                sevenStyle = SevenTextStyle.TitleLarge,
            )
        },
        text = {
            SevenText(
                text = Copy.Foundation.regressDialogMessage(categoryName, currentLevel),
                sevenStyle = SevenTextStyle.BodyMedium,
                modifier = Modifier.testTag("RegressLevelDialog-Message"),
            )
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (canRegress) {
                        onConfirm()
                    }
                    onDismiss()
                },
                enabled = canRegress,
                modifier = Modifier.testTag("RegressLevelDialog-ConfirmButton"),
            ) {
                SevenText(text = Copy.Foundation.regressDialogConfirm)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("RegressLevelDialog-CancelButton"),
            ) {
                SevenText(text = Copy.Foundation.regressDialogCancel)
            }
        },
    )
}

/**
 * The main Foundation block UI component displaying the daily stability routine.
 *
 * Requirements: 1.1, 3.1, 4.1, 5.1, 5.3, 9.1, 9.2
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
fun FoundationBlock(
    drills: List<FoundationDrill>,
    progress: FoundationProgress,
    tagline: String,
    isCompleted: Boolean,
    expandedDrillId: String?,
    onDrillClick: (FoundationDrill) -> Unit,
    onComplete: () -> Unit,
    onBalanceLog: (leftSeconds: Int, rightSeconds: Int) -> Unit,
    onCarryLog: (weightLbs: Int) -> Unit,
    onRegress: (FoundationCategory) -> Unit = {},
    exerciseDemoCatalog: ExerciseDemoCatalog? = null,
    modifier: Modifier = Modifier,
) {
    var showBalanceDialog by remember { mutableStateOf(false) }
    var showCarryDialog by remember { mutableStateOf(false) }
    var regressDrill by remember { mutableStateOf<FoundationDrill?>(null) }

    FoundationBlockContent(
        drills = drills,
        progress = progress,
        tagline = tagline,
        isCompleted = isCompleted,
        expandedDrillId = expandedDrillId,
        onDrillClick = onDrillClick,
        onComplete = onComplete,
        onShowBalanceDialog = { showBalanceDialog = true },
        onShowCarryDialog = { showCarryDialog = true },
        onShowRegressDialog = { regressDrill = it },
        exerciseDemoCatalog = exerciseDemoCatalog,
        modifier = modifier,
    )

    FoundationDialogs(
        showBalanceDialog = showBalanceDialog,
        showCarryDialog = showCarryDialog,
        regressDrill = regressDrill,
        onBalanceLog = onBalanceLog,
        onCarryLog = onCarryLog,
        onRegress = onRegress,
        onDismissBalance = { showBalanceDialog = false },
        onDismissCarry = { showCarryDialog = false },
        onDismissRegress = { regressDrill = null },
    )
}

/**
 * Main content layout for the Foundation block.
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
private fun FoundationBlockContent(
    drills: List<FoundationDrill>,
    progress: FoundationProgress,
    tagline: String,
    isCompleted: Boolean,
    expandedDrillId: String?,
    onDrillClick: (FoundationDrill) -> Unit,
    onComplete: () -> Unit,
    onShowBalanceDialog: () -> Unit,
    onShowCarryDialog: () -> Unit,
    onShowRegressDialog: (FoundationDrill) -> Unit,
    exerciseDemoCatalog: ExerciseDemoCatalog? = null,
    modifier: Modifier = Modifier,
) {
    val resolvedExerciseDemoCatalog = exerciseDemoCatalog ?: rememberExerciseDemoCatalog()
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("FoundationBlock"),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        FoundationHeader(tagline = tagline, streakDays = progress.streakDays)

        drills.forEach { drill ->
            val enrichedDrill =
                if (drill.demo != null) {
                    drill
                } else {
                    drill.copy(demo = resolvedExerciseDemoCatalog.demoForDrill(drill.id))
                }
            DrillCard(
                drill = enrichedDrill,
                isExpanded = expandedDrillId == enrichedDrill.id,
                onClick = {
                    val willExpand = expandedDrillId != enrichedDrill.id
                    onDrillClick(enrichedDrill)
                    if (willExpand && enrichedDrill.category == FoundationCategory.BALANCE) {
                        onShowBalanceDialog()
                    }
                    if (willExpand && enrichedDrill.category == FoundationCategory.CARRIES) {
                        onShowCarryDialog()
                    }
                },
                onLongClick = { onShowRegressDialog(enrichedDrill) },
            )
        }

        SevenButton(
            onClick = onComplete,
            enabled = !isCompleted,
            modifier = Modifier.fillMaxWidth().testTag("FoundationBlock-CompleteButton"),
        ) {
            SevenText(text = if (isCompleted) "✓ Completed" else Copy.Foundation.completeButton)
        }
    }
}

/**
 * Dialogs for balance logging, carry logging, and level regression.
 */
@Suppress("FunctionName", "LongParameterList")
@Composable
private fun FoundationDialogs(
    showBalanceDialog: Boolean,
    showCarryDialog: Boolean,
    regressDrill: FoundationDrill?,
    onBalanceLog: (leftSeconds: Int, rightSeconds: Int) -> Unit,
    onCarryLog: (weightLbs: Int) -> Unit,
    onRegress: (FoundationCategory) -> Unit,
    onDismissBalance: () -> Unit,
    onDismissCarry: () -> Unit,
    onDismissRegress: () -> Unit,
) {
    if (showBalanceDialog) {
        BalanceLogDialog(
            onSave = { left, right ->
                onBalanceLog(left, right)
                onDismissBalance()
            },
            onDismiss = onDismissBalance,
        )
    }

    if (showCarryDialog) {
        CarryLogDialog(
            onSave = { weightLbs ->
                onCarryLog(weightLbs)
                onDismissCarry()
            },
            onDismiss = onDismissCarry,
        )
    }

    regressDrill?.let { drill ->
        RegressLevelDialog(
            category = drill.category,
            currentLevel = drill.level,
            onConfirm = { onRegress(drill.category) },
            onDismiss = onDismissRegress,
        )
    }
}

/**
 * Header section with title, tagline, and streak display.
 */
@Suppress("FunctionName")
@Composable
private fun FoundationHeader(
    tagline: String,
    streakDays: Int,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("FoundationBlock-Header"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SevenText(
                text = Copy.Foundation.title,
                sevenStyle = SevenTextStyle.HeadlineMedium,
            )
            if (streakDays > 0) {
                StreakBadge(streakDays = streakDays)
            }
        }
        Spacer(modifier = Modifier.height(SevenTheme.spacing.xs))
        SevenText(
            text = tagline,
            sevenStyle = SevenTextStyle.BodyMedium,
            color = SevenTheme.colors.onSurfaceVariant,
            modifier = Modifier.testTag("FoundationBlock-Tagline"),
        )
    }
}

/**
 * Displays the streak count badge.
 */
@Suppress("FunctionName")
@Composable
private fun StreakBadge(
    streakDays: Int,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .clip(RoundedCornerShape(16.dp))
                .background(SevenTheme.colors.primaryContainer)
                .padding(horizontal = SevenTheme.spacing.md, vertical = SevenTheme.spacing.sm)
                .testTag("FoundationBlock-StreakBadge"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
    ) {
        SevenText(
            text = "🔥",
            sevenStyle = SevenTextStyle.LabelMedium,
        )
        SevenText(
            text = "$streakDays ${Copy.Foundation.streakLabel}",
            sevenStyle = SevenTextStyle.LabelMedium,
            color = SevenTheme.colors.onPrimaryContainer,
        )
    }
}
