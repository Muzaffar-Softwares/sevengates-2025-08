package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
internal fun HeroFocusCard(
    focus: DailyFocusCard,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    SevenCard(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("Today-HeroCard"),
    ) {
        Column(
            modifier = androidx.compose.foundation.layout.padding(SevenTheme.spacing.lg),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SevenText(
                    text = focus.icon,
                    sevenStyle = SevenTextStyle.DisplaySmall,
                )
                SevenText(
                    text = focus.headline,
                    sevenStyle = SevenTextStyle.TitleLarge,
                )
            }
            SevenText(
                text = focus.description,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenButton(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth(),
            ) {
                SevenText(
                    text = focus.primaryCtaLabel,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun ReadinessBadge(
    readiness: ReadinessSummary,
    modifier: Modifier = Modifier,
) {
    val (badge, color) =
        when {
            readiness.headline.contains("optimal", ignoreCase = true) ||
                readiness.headline.contains("ready", ignoreCase = true) ->
                "🟢 Optimal" to SevenTheme.colors.success

            readiness.headline.contains("caution", ignoreCase = true) ||
                readiness.headline.contains("advisory", ignoreCase = true) ||
                readiness.headline.contains("trim", ignoreCase = true) ->
                "🟡 Adjusted" to SevenTheme.colors.warning

            else -> "🔴 Recovery" to SevenTheme.colors.error
        }

    val summary = readiness.details.firstOrNull() ?: "All signals green"

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(SevenTheme.spacing.xs))
                .background(color.copy(alpha = 0.12f))
                .androidx.compose.foundation.layout.padding(
                    horizontal = SevenTheme.spacing.sm,
                    vertical = SevenTheme.spacing.xs,
                ),
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SevenText(text = badge, sevenStyle = SevenTextStyle.LabelMedium)
        SevenText(
            text = "• $summary",
            sevenStyle = SevenTextStyle.LabelSmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )
    }
}

@Suppress("FunctionName")
@Composable
internal fun SessionPreviewBulletList(bullets: List<String>) {
    bullets.forEachIndexed { index, bullet ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_bullet),
                contentDescription = "Bullet",
                tint = SevenTheme.colors.primary,
            )
            SevenText(
                text = bullet,
                modifier = Modifier.testTag("SessionPreview-Item-$index"),
                sevenStyle = SevenTextStyle.BodyMedium,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun SessionPreviewActions(
    primaryLabel: String,
    secondaryLabel: String,
    onStartSession: () -> Unit,
    onSwapSession: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .requiredHeightIn(min = TodayTokens.primaryActionMinHeight)
                    .semantics(mergeDescendants = true) {
                        role = Role.Button
                        onClick {
                            onStartSession()
                            true
                        }
                    }
                    .testTag("Today-StartSession"),
        ) {
            SevenButton(onClick = onStartSession, modifier = Modifier.fillMaxWidth()) {
                SevenText(
                    text = primaryLabel,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
        ) {
            TextButton(onClick = onSwapSession) {
                Text(text = secondaryLabel)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun SwapFilterChips(filters: List<SwapFilterUi>) {
    if (filters.isEmpty()) return
    Row(
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth(),
    ) {
        filters.forEach { filter ->
            AssistChip(
                onClick = {},
                label = { Text(text = "${filter.label} (${filter.count})") },
                colors = AssistChipDefaults.assistChipColors(),
                modifier = Modifier.testTag("SwapFilter-${filter.id}"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun SnackProgressRow(
    completed: Int,
    remaining: Int,
    target: Int,
    progressFraction: Float,
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SnackProgressRing(completed = completed, target = target, progressFraction = progressFraction)
        Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
            SevenText(text = "Movement snacks", sevenStyle = SevenTextStyle.TitleSmall)
            SevenText(
                text = "$remaining remaining today",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun SnackProgressRing(
    completed: Int,
    target: Int,
    progressFraction: Float,
) {
    Box(
        modifier =
            Modifier
                .size(TodayTokens.snackProgressOuterSize)
                .clip(CircleShape)
                .background(SevenTheme.colors.secondary.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center,
    ) {
        CircularProgressIndicator(
            progress = { progressFraction },
            strokeWidth = TodayTokens.snackProgressStroke,
            modifier = Modifier.size(TodayTokens.snackProgressInnerSize),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = completed.toString(), style = MaterialTheme.typography.titleMedium)
            Text(text = "of $target", style = MaterialTheme.typography.labelSmall)
        }
    }
}

@Suppress("FunctionName")
@Composable
internal fun SnackScheduleButton(
    snackCount: Int,
    onScheduleSnack: () -> Unit,
) {
    SevenButton(
        onClick = onScheduleSnack,
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-ScheduleSnack"),
    ) {
        val label = if (snackCount <= 0) "Log a recovery snack" else "Schedule movement snack"
        SevenText(
            text = label,
            sevenStyle = SevenTextStyle.LabelLarge,
            color = SevenTheme.colors.onPrimary,
        )
    }
}
