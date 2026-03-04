@file:Suppress("TooManyFunctions")

package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextButton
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
            modifier = Modifier.padding(SevenTheme.spacing.lg),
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
                "🟢 Optimal" to SevenTheme.colors.primary

            readiness.headline.contains("caution", ignoreCase = true) ||
                readiness.headline.contains("advisory", ignoreCase = true) ||
                readiness.headline.contains("trim", ignoreCase = true) ->
                "🟡 Adjusted" to SevenTheme.colors.tertiary

            else -> "🔴 Recovery" to SevenTheme.colors.error
        }

    val summary = readiness.details.firstOrNull() ?: "All signals green"

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(SevenTheme.spacing.xs))
                .background(color.copy(alpha = 0.12f))
                .padding(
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
internal fun ExpandableReadinessSection(
    signals: List<ReadinessSignal>,
    modifier: Modifier = Modifier,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }

    SevenCard(
        modifier =
            modifier
                .fillMaxWidth()
                .testTag("Today-ReadinessSection"),
    ) {
        Column(modifier = Modifier.padding(SevenTheme.spacing.md)) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SevenText(
                    text = "Readiness snapshot",
                    sevenStyle = SevenTextStyle.TitleMedium,
                )
                Icon(
                    painter =
                        painterResource(
                            id =
                                if (expanded) {
                                    android.R.drawable.arrow_up_float
                                } else {
                                    android.R.drawable.arrow_down_float
                                },
                        ),
                    contentDescription = if (expanded) "Collapse readiness section" else "Expand readiness section",
                    tint = SevenTheme.colors.onSurfaceVariant,
                )
            }

            if (!expanded) {
                Spacer(modifier = Modifier.height(SevenTheme.spacing.xs))
                val summary =
                    when {
                        signals.all { it.status == SignalStatus.GREEN } -> "🟢 All signals green"
                        signals.any { it.status == SignalStatus.RED } -> "🔴 Recovery recommended"
                        else -> "🟡 Some signals cautionary"
                    }
                SevenText(
                    text = summary,
                    sevenStyle = SevenTextStyle.BodyMedium,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            } else {
                Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
                signals.forEach { signal ->
                    ReadinessSignalCard(signal = signal)
                    Spacer(modifier = Modifier.height(SevenTheme.spacing.xs))
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun ReadinessSignalCard(signal: ReadinessSignal) {
    val tintColor =
        when (signal.status) {
            SignalStatus.GREEN -> SevenTheme.colors.primary
            SignalStatus.YELLOW -> SevenTheme.colors.tertiary
            SignalStatus.RED -> SevenTheme.colors.error
        }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(SevenTheme.spacing.sm))
                .background(tintColor.copy(alpha = 0.12f))
                .padding(SevenTheme.spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(TodayTokens.readinessMonogramSize)
                    .clip(CircleShape)
                    .background(tintColor),
            contentAlignment = Alignment.Center,
        ) {
            SevenText(
                text = signal.monogram,
                sevenStyle = SevenTextStyle.LabelMedium,
                color = SevenTheme.colors.onPrimary,
            )
        }

        Column {
            SevenText(text = signal.label, sevenStyle = SevenTextStyle.BodyMedium)
            SevenText(
                text = signal.value,
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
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
            SevenTextButton(onClick = onSwapSession) {
                SevenText(
                    text = secondaryLabel,
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.primary,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SwapFilterChips(filters: List<SwapFilterUi>) {
    if (filters.isEmpty()) return
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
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

@Suppress("FunctionName")
@Composable
fun WeekAtAGlanceCard(weekSummary: WeekSummary) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-WeekAtAGlance"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SevenText(
                    text = "Week at a glance",
                    sevenStyle = SevenTextStyle.TitleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                SevenText(
                    text = weekSummary.weekLabel,
                    sevenStyle = SevenTextStyle.BodySmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                    modifier = Modifier.padding(start = SevenTheme.spacing.sm),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                weekSummary.days.forEach { day ->
                    WeekDayIndicator(day = day)
                }
            }
            SevenText(
                text = "${weekSummary.trainingDaysCount}/7 training days this week",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun WeekDayIndicator(day: DaySummary) {
    val backgroundColor =
        when {
            day.isToday && day.hasTrained -> SevenTheme.colors.primary
            day.isToday -> SevenTheme.colors.secondary
            day.hasTrained -> SevenTheme.colors.primary.copy(alpha = 0.6f)
            else -> SevenTheme.colors.surfaceVariant
        }
    val textColor =
        if (day.hasTrained || day.isToday) {
            SevenTheme.colors.onPrimary
        } else {
            SevenTheme.colors.onSurfaceVariant
        }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
    ) {
        SevenText(
            text = day.dayOfWeek,
            sevenStyle = SevenTextStyle.LabelSmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )
        Box(
            modifier =
                Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(backgroundColor),
            contentAlignment = Alignment.Center,
        ) {
            SevenText(
                text = day.dayOfMonth.toString(),
                sevenStyle = SevenTextStyle.LabelMedium,
                color = textColor,
            )
        }
    }
}
