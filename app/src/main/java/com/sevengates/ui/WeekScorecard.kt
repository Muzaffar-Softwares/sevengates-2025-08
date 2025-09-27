package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
fun WeekScorecard(
    states: List<GateTileState>,
    safetyFlags: Set<String> = emptySet(),
    modifier: Modifier = Modifier,
) {
    val selected: MutableState<GateTileState?> = remember { mutableStateOf(null) }

    SevenSection(modifier = modifier) {
        PlyoBudgetCard(used = 0, target = 0)
        SevenText(
            text = "Sharpness trend",
            modifier = Modifier.testTag("Sharpness-WeeklyTrend"),
            sevenStyle = SevenTextStyle.BodyMedium,
        )
        if ("NO_STACK_L4_L5_MAXSPEED" in safetyFlags) {
            SevenText(text = Copy.Cards.Safety.noStack, sevenStyle = SevenTextStyle.BodyMedium)
        }
        states.forEach { state ->
            GateTile(state = state, onClick = { selected.value = state })
        }
    }

    val current = selected.value
    if (current != null) {
        AlertDialog(
            onDismissRequest = { selected.value = null },
            title = { SevenText(text = "Unlock criteria", sevenStyle = SevenTextStyle.TitleMedium) },
            text = { SevenText(text = current.unlockCriteria, sevenStyle = SevenTextStyle.BodyMedium) },
            confirmButton = {
                TextButton(
                    modifier =
                        Modifier
                            .testTag("WeekScorecard-AlertClose")
                            .minimumInteractiveComponentSize(),
                    onClick = { selected.value = null },
                ) {
                    SevenText(text = "Close", sevenStyle = SevenTextStyle.LabelLarge, color = SevenTheme.colors.primary)
                }
            },
        )
    }
}

@Suppress("FunctionName")
@Composable
fun GreenWeekCard(
    rangesMet: Boolean,
    accomplishments: List<String>,
) {
    if (!rangesMet) return
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(SevenTheme.spacing.xs)
                .testTag("GreenWeekCard"),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Green Week!", sevenStyle = SevenTextStyle.TitleMedium)
            accomplishments.take(3).forEachIndexed { index, item ->
                SevenText(
                    text = item,
                    modifier = Modifier.testTag("GreenWeek-Accomplishment-" + index),
                    sevenStyle = SevenTextStyle.BodyMedium,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun GateTile(
    state: GateTileState,
    onClick: () -> Unit,
) {
    val tagName = "GateTile-" + state.gateName.replace(" ", "")
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("GateTile")
                .minimumInteractiveComponentSize()
                .padding(SevenTheme.spacing.xs),
        onClick = onClick,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .testTag(tagName),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            ) {
                SevenText(text = state.gateName, sevenStyle = SevenTextStyle.TitleMedium)
                val statusText =
                    when (state.status) {
                        GateStatus.Unlocked -> "Unlocked"
                        GateStatus.Locked -> "Locked"
                        GateStatus.Suggested -> "Suggested"
                    }
                SevenText(text = statusText, sevenStyle = SevenTextStyle.BodyMedium)
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            LinearProgressIndicator(
                progress = { state.progress },
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            val conciseReason =
                when {
                    state.reason.contains(";") -> state.reason.substringBefore(';').trim()
                    state.reason.contains(" or ") -> state.reason.substringBefore(" or ").trim()
                    else -> state.reason
                }
            SevenText(text = conciseReason, sevenStyle = SevenTextStyle.BodyMedium)
            val statusTag =
                when (state.status) {
                    GateStatus.Unlocked -> "Green"
                    GateStatus.Locked -> "Red"
                    GateStatus.Suggested -> "Yellow"
                }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.xs))
            SevenText(
                text = "",
                modifier = Modifier.testTag(tagName + "-Status-" + statusTag),
                sevenStyle = SevenTextStyle.LabelSmall,
            )
        }
    }
}

enum class GateStatus { Unlocked, Locked, Suggested }

data class GateTileState(
    val gateName: String,
    val status: GateStatus,
    val progress: Float,
    val reason: String,
    val recommendedSession: String,
    val unlockCriteria: String,
)

@Suppress("FunctionName")
@Composable
fun PlyoBudgetCard(
    used: Int,
    target: Int,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(SevenTheme.spacing.xs),
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = Copy.Cards.PlyoBudget.title, sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(text = Copy.Cards.PlyoBudget.subtitle, sevenStyle = SevenTextStyle.BodyMedium)
            SevenText(text = Copy.Cards.PlyoBudget.tallyText(used, target), sevenStyle = SevenTextStyle.BodyMedium)
            SevenText(text = Copy.Cards.PlyoBudget.tip, sevenStyle = SevenTextStyle.BodyMedium)
        }
    }
}
