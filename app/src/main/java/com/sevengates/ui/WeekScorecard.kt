@file:OptIn(ExperimentalFoundationApi::class)

package com.sevengates.ui

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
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
    plyoBudget: PlyoBudgetUi = PlyoBudgetUi(),
    modifier: Modifier = Modifier,
    scrollable: Boolean = true,
) {
    var expandedGate by rememberSaveable { mutableStateOf<String?>(null) }

    val sectionModifier =
        if (scrollable) {
            modifier.verticalScroll(rememberScrollState())
        } else {
            modifier
        }

    SevenSection(
        modifier = sectionModifier,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        PlyoBudgetCard(budget = plyoBudget)
        SevenText(
            text = "Sharpness trend",
            modifier = Modifier.testTag("Sharpness-WeeklyTrend"),
            sevenStyle = SevenTextStyle.BodyMedium,
        )
        if (safetyFlags.isNotEmpty()) {
            SafetyGuidance(flags = safetyFlags)
        }
        states.forEach { state ->
            key(state.gateName) {
                val bringIntoViewRequester = remember { BringIntoViewRequester() }
                GateTile(
                    state = state,
                    expanded = expandedGate == state.gateName,
                    bringIntoViewRequester = bringIntoViewRequester,
                    onToggle = {
                        expandedGate = if (expandedGate == state.gateName) null else state.gateName
                    },
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
fun GreenWeekCard(
    rangesMet: Boolean,
    accomplishments: List<String>,
    trendSummary: String? = null,
    nextFocus: String? = null,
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
            modifier = Modifier.padding(SevenTheme.spacing.md),
        ) {
            SevenText(text = "Green Week!", sevenStyle = SevenTextStyle.TitleMedium)
            trendSummary?.let {
                SevenText(text = it, sevenStyle = SevenTextStyle.BodyMedium, color = SevenTheme.colors.secondary)
            }
            accomplishments.take(3).forEachIndexed { index, item ->
                SevenText(
                    text = item,
                    modifier = Modifier.testTag("GreenWeek-Accomplishment-" + index),
                    sevenStyle = SevenTextStyle.BodyMedium,
                )
            }
            nextFocus?.let {
                SevenText(
                    text = "Next focus: $it",
                    sevenStyle = SevenTextStyle.BodySmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun GateTile(
    state: GateTileState,
    expanded: Boolean,
    bringIntoViewRequester: BringIntoViewRequester,
    onToggle: () -> Unit,
) {
    LaunchedEffect(expanded) {
        if (expanded) {
            bringIntoViewRequester.bringIntoView()
        }
    }
    val tagName = "GateTile-" + state.gateName.replace(" ", "")
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("GateTile")
                .minimumInteractiveComponentSize()
                .padding(SevenTheme.spacing.xs)
                .bringIntoViewRequester(bringIntoViewRequester)
                .animateContentSize(),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(SevenTheme.spacing.md)
                    .testTag(tagName),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            GateTileHeader(
                state = state,
                tagName = tagName,
                onToggle = onToggle,
            )
            val progress = state.progress.coerceIn(0f, 1f)
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            SevenText(
                text = "Progress ${(progress * 100).toInt()}%",
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            if (expanded) {
                GateTileExpandedContent(state = state)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SafetyGuidance(flags: Set<String>) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("WeekScorecard-SafetyGuidance"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Safety guidance", sevenStyle = SevenTextStyle.TitleSmall)
            if ("NO_STACK_L4_L5_MAXSPEED" in flags) {
                SevenText(
                    text = Copy.Cards.Safety.noStack,
                    sevenStyle = SevenTextStyle.BodyMedium,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            }
            SevenText(
                text = Copy.Cards.Safety.reassurance,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            Copy.Onboarding.cautionAlternatives.forEachIndexed { index, guidance ->
                SevenText(
                    text = "${index + 1}. $guidance",
                    sevenStyle = SevenTextStyle.BodySmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun GateTileHeader(
    state: GateTileState,
    tagName: String,
    onToggle: () -> Unit,
) {
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("$tagName-Header")
                .clickable { onToggle() },
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
            SevenText(text = state.gateName, sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = state.reason,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
        StatusBadge(status = state.status, gateTag = tagName)
    }
}

@Suppress("FunctionName")
@Composable
private fun GateTileExpandedContent(state: GateTileState) {
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
        SevenText(text = "What you did", sevenStyle = SevenTextStyle.LabelMedium)
        SevenText(text = state.reason, sevenStyle = SevenTextStyle.BodyMedium)
        SevenText(text = "What's next", sevenStyle = SevenTextStyle.LabelMedium)
        SevenText(text = state.unlockCriteria, sevenStyle = SevenTextStyle.BodyMedium)
        SevenText(
            text = "Recommended: ${state.recommendedSession}",
            sevenStyle = SevenTextStyle.BodySmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )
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
    PlyoBudgetCard(budget = PlyoBudgetUi(used = used, target = target))
}

data class PlyoBudgetUi(
    val used: Int = 0,
    val target: Int = 0,
)

@Suppress("FunctionName")
@Composable
private fun StatusBadge(
    status: GateStatus,
    gateTag: String,
) {
    val (text, color) =
        when (status) {
            GateStatus.Unlocked -> "Unlocked" to SevenTheme.colors.secondary
            GateStatus.Locked -> "Locked" to SevenTheme.colors.error
            GateStatus.Suggested -> "Suggested" to SevenTheme.colors.tertiary
        }
    val statusTag =
        when (status) {
            GateStatus.Unlocked -> "Green"
            GateStatus.Locked -> "Red"
            GateStatus.Suggested -> "Yellow"
        }
    Surface(
        color = color.copy(alpha = 0.12f),
        shape = RoundedCornerShape(12.dp),
        modifier =
            Modifier.testTag("$gateTag-Status-$statusTag"),
    ) {
        SevenText(
            text = text,
            sevenStyle = SevenTextStyle.LabelSmall,
            color = color,
            modifier =
                Modifier.padding(horizontal = SevenTheme.spacing.sm, vertical = SevenTheme.spacing.xs / 2),
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun PlyoBudgetCard(budget: PlyoBudgetUi) {
    var showTip by rememberSaveable { mutableStateOf(false) }
    val safeTarget = budget.target.coerceAtLeast(0)
    val safeUsed = budget.used.coerceAtLeast(0)
    val progress = if (safeTarget == 0) 0f else (safeUsed.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(SevenTheme.spacing.xs),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(
                text = Copy.Cards.PlyoBudget.title,
                sevenStyle = SevenTextStyle.TitleMedium,
            )
            SevenText(
                text = Copy.Cards.PlyoBudget.subtitle,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenText(
                text = Copy.Cards.PlyoBudget.tallyText(safeUsed, safeTarget),
                sevenStyle = SevenTextStyle.BodyMedium,
            )
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth(),
            )
            SevenText(
                text = Copy.Cards.PlyoBudget.tip,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            TextButton(onClick = { showTip = !showTip }) {
                SevenText(
                    text = Copy.Cards.PlyoBudget.whyItMatters,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.primary,
                )
            }
            if (showTip) {
                Surface(
                    color = SevenTheme.colors.surfaceVariant,
                    shape = RoundedCornerShape(12.dp),
                ) {
                    SevenText(
                        text = Copy.Cards.PlyoBudget.safetyTooltip,
                        sevenStyle = SevenTextStyle.BodySmall,
                        modifier = Modifier.padding(SevenTheme.spacing.sm),
                    )
                }
            }
        }
    }
}
