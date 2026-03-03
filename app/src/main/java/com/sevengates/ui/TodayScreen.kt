@file:Suppress("TooManyFunctions", "FunctionName")

package com.sevengates.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.FilterChip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextButton
import com.sevengates.designsystem.components.SevenTextStyle
import com.sevengates.domain.microdose.EnergyLevel
import com.sevengates.domain.microdose.PainLevel
import com.sevengates.domain.microdose.PainRegion

@Suppress("FunctionName", "LongParameterList", "LongMethod", "UnusedParameter")
@Composable
fun TodayScreen(
    state: TodayUiState,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onMicrodoseReadinessSubmitted: (painLevel: PainLevel, painRegion: PainRegion?, energy: EnergyLevel) -> Unit =
        { _, _, _ -> },
    onStartSession: () -> Unit,
    onScheduleSnack: () -> Unit,
    onSwapSession: () -> Unit = {},
    onViewSession: () -> Unit = onStartSession,
    onStartTest: () -> Unit = {},
    onViewWeek: () -> Unit = {},
    onFoundationDrillClick: (com.sevengates.data.FoundationDrill) -> Unit = {},
    onFoundationComplete: () -> Unit = {},
    onFoundationBalanceLog: (leftSeconds: Int, rightSeconds: Int) -> Unit = { _, _ -> },
    onFoundationCarryLog: (weightLbs: Int) -> Unit = {},
    onFoundationRegress: (com.sevengates.data.FoundationCategory) -> Unit = {},
    onToggleSnacksExpanded: () -> Unit = {},
    scrollState: ScrollState = rememberScrollState(),
    dailyLogOffsetProvider: ((Int) -> Unit)? = null,
) {
    var dailyLogOffset by rememberSaveable { mutableStateOf(0) }
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val contentWidthModifier =
            if (maxWidth >= 700.dp) {
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 860.dp)
            } else {
                Modifier.fillMaxWidth()
            }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            SevenSection(
                modifier = contentWidthModifier.verticalScroll(scrollState),
                title = "Today",
                titleStyle = SevenTextStyle.HeadlineMedium,
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            ) {
                state.focusCard?.let { focusCard ->
                    val heroAction =
                        focusCard.resolvePrimaryAction(
                            onStartSession = onStartSession,
                            onViewSession = onViewSession,
                            onStartTest = onStartTest,
                            onScrollToLog = { dailyLogOffsetProvider?.invoke(dailyLogOffset) },
                            onViewWeek = onViewWeek,
                        )
                    HeroFocusCard(
                        focus = focusCard,
                        onAction = heroAction,
                    )
                }

                // Foundation block - displayed before other session content (Requirements: 1.1, 3.1, 8.1)
                state.foundationState?.let { foundation ->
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

                if (state.readinessSignals.isNotEmpty()) {
                    ExpandableReadinessSection(signals = state.readinessSignals)
                }

                MicrodoseReadinessCard(
                    state = state.microdoseReadiness,
                    onSubmit = onMicrodoseReadinessSubmitted,
                )
                if (state.microdoseReadiness.submittedForToday) {
                    state.microdoseRecommendation?.let { recommendation ->
                        MicrodoseRecommendationCard(recommendation)
                    }
                }
                state.rollingTargets?.let { rollingTargets ->
                    RollingTargetsCard(rollingTargets)
                }

                state.weekSummary?.let { weekSummary ->
                    WeekAtAGlanceCard(weekSummary = weekSummary)
                }

                ReadinessCard(state)
                SessionPreviewCard(
                    preview = state.sessionPreview,
                    readiness = state.readiness,
                    onStartSession = onStartSession,
                    onSwapSession = onSwapSession,
                )
                CollapsibleSnacksCard(
                    completedCount = state.snackTimelineItems.count { it.status == SnackStatus.COMPLETED },
                    totalCount = state.snackTimelineItems.size,
                    isExpanded = state.snacksCardExpanded,
                    onToggleExpand = onToggleSnacksExpanded,
                    content = {
                        VerticalSnackTimeline(
                            snacks = state.snackTimelineItems,
                            startHour = 9,
                            endHour = 18,
                            currentTime = java.time.LocalTime.now(),
                        )
                    },
                )
                DailyLogCard(
                    state = state.dailyLog,
                    onDailyLogChange = onDailyLogChange,
                    onPositioned = { offset -> dailyLogOffset = offset },
                )
            }
        }
    }
}

// Backward-compatible overload for existing tests
@Suppress("FunctionName")
@Composable
fun TodayScreen(onStartSession: () -> Unit) {
    val stub =
        TodayUiState(
            readiness = ReadinessSummary(headline = "", details = emptyList()),
            sessionPreview =
                SessionPlanPreview(
                    headline = "",
                    bulletPoints = emptyList(),
                    primaryActionLabel = "Start session",
                ),
            snackDueCount = 0,
            dailyLog = DailyLogEntry(),
        )
    TodayScreen(
        state = stub,
        onDailyLogChange = {},
        onMicrodoseReadinessSubmitted = { _, _, _ -> },
        onStartSession = onStartSession,
        onScheduleSnack = {},
        onViewSession = onStartSession,
        onToggleSnacksExpanded = {},
    )
}

private fun DailyFocusCard.resolvePrimaryAction(
    onStartSession: () -> Unit,
    onViewSession: () -> Unit,
    onStartTest: () -> Unit,
    onScrollToLog: () -> Unit,
    onViewWeek: () -> Unit,
): () -> Unit =
    when (primaryCtaAction) {
        CtaAction.StartSession -> onStartSession
        CtaAction.ViewSession -> onViewSession
        CtaAction.StartTest -> onStartTest
        CtaAction.ScrollToLog -> onScrollToLog
        CtaAction.ViewWeek -> onViewWeek
    }

@Suppress("FunctionName")
@Composable
private fun ReadinessCard(state: TodayUiState) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val details = state.readiness.details
    val visibleDetails = if (expanded) details else details.take(3)

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-ReadinessCard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = state.readiness.headline, sevenStyle = SevenTextStyle.TitleMedium)
            if (visibleDetails.isEmpty()) {
                SevenText(
                    text = "We will nudge you when new signals come in.",
                    sevenStyle = SevenTextStyle.BodySmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
            } else {
                visibleDetails.forEachIndexed { index, line ->
                    ReadinessDetailChip(
                        detail = parseReadinessDetail(line, index),
                        modifier = Modifier.testTag("ReadinessDetail-$index"),
                    )
                }
            }
            if (details.size > 3) {
                SevenTextButton(
                    onClick = { expanded = !expanded },
                    modifier =
                        Modifier
                            .align(Alignment.End)
                            .testTag("ReadinessCard-ExpandButton"),
                ) {
                    SevenText(
                        text = if (expanded) "Show less" else "Show more",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.primary,
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun ReadinessDetailChip(
    detail: ReadinessDetailUi,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(SevenTheme.spacing.md))
                .background(detail.tint.copy(alpha = 0.12f))
                .padding(horizontal = SevenTheme.spacing.sm, vertical = SevenTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(TodayTokens.readinessMonogramSize)
                    .clip(CircleShape)
                    .background(detail.tint),
            contentAlignment = Alignment.Center,
        ) {
            SevenText(
                text = detail.monogram,
                sevenStyle = SevenTextStyle.LabelMedium,
                color = SevenTheme.colors.onPrimary,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(TodayTokens.readinessDetailSpacing)) {
            SevenText(text = detail.title, sevenStyle = SevenTextStyle.BodyMedium)
            SevenText(
                text = detail.subtitle,
                sevenStyle = SevenTextStyle.BodySmall,
                color = detail.subduedTint,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SessionPreviewCard(
    preview: SessionPlanPreview,
    readiness: ReadinessSummary,
    onStartSession: () -> Unit,
    onSwapSession: () -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-SessionPreview"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = preview.headline, sevenStyle = SevenTextStyle.TitleMedium)
            ReadinessBadge(readiness = readiness)
            SessionPreviewBulletList(preview.bulletPoints)
            if (preview.swapFilters.isNotEmpty()) {
                SwapFilterChips(preview.swapFilters)
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            SessionPreviewActions(
                primaryLabel = preview.primaryActionLabel,
                secondaryLabel = preview.secondaryActionLabel,
                onStartSession = onStartSession,
                onSwapSession = onSwapSession,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun DailyLogCard(
    state: DailyLogEntry,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onPositioned: (Int) -> Unit = {},
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-DailyLog")
                .onGloballyPositioned { coordinates ->
                    onPositioned(coordinates.positionInParent().y.toInt())
                },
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
                    text = "Daily log",
                    sevenStyle = SevenTextStyle.TitleMedium,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (state.weeklyStreak > 0) {
                    Row(
                        modifier =
                            Modifier
                                .testTag("DailyLog-StreakBadge")
                                .clip(RoundedCornerShape(SevenTheme.spacing.xs))
                                .background(SevenTheme.colors.primary.copy(alpha = 0.12f))
                                .padding(
                                    horizontal = SevenTheme.spacing.sm,
                                    vertical = SevenTheme.spacing.xs,
                                ),
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SevenText(
                            text = "🔥 ${state.weeklyStreak} day streak",
                            sevenStyle = SevenTextStyle.LabelMedium,
                            color = SevenTheme.colors.primary,
                        )
                    }
                }
            }
            DailyLogScreen(
                proteinMet = state.proteinMet,
                creatineTaken = state.creatineTaken,
                sleepHours = state.sleepHours,
                onProteinChange = { onDailyLogChange(state.copy(proteinMet = it)) },
                onCreatineChange = { onDailyLogChange(state.copy(creatineTaken = it)) },
                onSleepChange = { onDailyLogChange(state.copy(sleepHours = it)) },
            )
        }
    }
}

private data class ReadinessDetailUi(
    val title: String,
    val subtitle: String,
    val monogram: String,
    val tint: Color,
) {
    val subduedTint: Color get() = tint.copy(alpha = 0.7f)
}

private fun parseReadinessDetail(
    raw: String,
    index: Int,
): ReadinessDetailUi {
    val normalized = raw.lowercase()
    return when {
        normalized.startsWith("sleep") -> {
            val value = raw.substringAfter(": ", raw)
            ReadinessDetailUi(
                title = "Sleep",
                subtitle = value,
                monogram = "Z",
                tint = TodayTokens.ReadinessTint.Sleep,
            )
        }
        normalized.contains("protein") ->
            ReadinessDetailUi(
                title = "Protein",
                subtitle = raw.substringAfter(": ", raw),
                monogram = "P",
                tint = TodayTokens.ReadinessTint.Protein,
            )
        normalized.contains("creatine") ->
            ReadinessDetailUi(
                title = "Creatine",
                subtitle = raw.substringAfter(": ", raw),
                monogram = "C",
                tint = TodayTokens.ReadinessTint.Creatine,
            )
        normalized.contains("acwr") ->
            ReadinessDetailUi(
                title = "ACWR",
                subtitle = raw,
                monogram = "A",
                tint = TodayTokens.ReadinessTint.Acwr,
            )
        else ->
            ReadinessDetailUi(
                title = "Signal ${index + 1}",
                subtitle = raw,
                monogram = "S",
                tint = TodayTokens.ReadinessTint.Fallback,
            )
    }
}

@Suppress("LongMethod")
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MicrodoseReadinessCard(
    state: MicrodoseReadinessUiState,
    onSubmit: (PainLevel, PainRegion?, EnergyLevel) -> Unit,
) {
    var painLevel by
        rememberSaveable(state.submittedForToday, state.painLevel) {
            mutableStateOf(state.painLevel)
        }
    var painRegion by
        rememberSaveable(state.submittedForToday, state.painRegion) {
            mutableStateOf(state.painRegion)
        }
    var energy by
        rememberSaveable(state.submittedForToday, state.energy) {
            mutableStateOf(state.energy)
        }

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-MicrodoseReadinessCard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText("Readiness check", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                "Pain",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
            ) {
                PainLevel.entries.forEach { level ->
                    FilterChip(
                        selected = painLevel == level,
                        onClick = {
                            painLevel = level
                            if (level == PainLevel.NONE) {
                                painRegion = null
                            }
                        },
                        label = { SevenText(level.name.toReadableLabel(), sevenStyle = SevenTextStyle.LabelSmall) },
                    )
                }
            }
            if (painLevel != PainLevel.NONE) {
                SevenText(
                    "Pain region",
                    sevenStyle = SevenTextStyle.BodySmall,
                    color = SevenTheme.colors.onSurfaceVariant,
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                    verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                ) {
                    PainRegion.entries
                        .filter { it != PainRegion.NONE }
                        .forEach { region ->
                            FilterChip(
                                selected = painRegion == region,
                                onClick = { painRegion = region },
                                label = {
                                    SevenText(
                                        region.name.toReadableLabel(),
                                        sevenStyle = SevenTextStyle.LabelSmall,
                                    )
                                },
                            )
                        }
                }
            }
            SevenText("Energy", sevenStyle = SevenTextStyle.BodySmall, color = SevenTheme.colors.onSurfaceVariant)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
            ) {
                EnergyLevel.entries.forEach { level ->
                    FilterChip(
                        selected = energy == level,
                        onClick = { energy = level },
                        label = { SevenText(level.name.toReadableLabel(), sevenStyle = SevenTextStyle.LabelSmall) },
                    )
                }
            }
            SevenButton(
                onClick = { onSubmit(painLevel, painRegion, energy) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                SevenText(
                    text = if (state.submittedForToday) "Update readiness" else "Save readiness",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
        }
    }
}

private fun String.toReadableLabel(): String {
    val normalized = lowercase().replace('_', ' ')
    return normalized.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
}

@Composable
private fun MicrodoseRecommendationCard(recommendation: MicrodoseRecommendationUiState) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-MicrodoseRecommendationCard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText("Today recommendation", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                recommendation.sessionTypeLabel,
                sevenStyle = SevenTextStyle.TitleSmall,
            )
            SevenText(
                "${recommendation.durationMinutes} min estimate",
                sevenStyle = SevenTextStyle.BodySmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            SevenText(recommendation.reasonText, sevenStyle = SevenTextStyle.BodySmall)
        }
    }
}

@Composable
private fun RollingTargetsCard(rollingTargets: RollingTargetsUiState) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-RollingTargetsCard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        ) {
            SevenText("Rolling 7-day targets", sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                "Strength ${rollingTargets.strengthDone}/${rollingTargets.strengthTarget}",
                sevenStyle = SevenTextStyle.BodySmall,
            )
            SevenText(
                "Zone 2 ${rollingTargets.zone2Done}/${rollingTargets.zone2Target}",
                sevenStyle = SevenTextStyle.BodySmall,
            )
            SevenText(
                "Mobility ${rollingTargets.mobilityDone}/${rollingTargets.mobilityTarget}",
                sevenStyle = SevenTextStyle.BodySmall,
            )
            SevenText(
                "Zone 5 ${rollingTargets.zone5Done}/${rollingTargets.zone5Target}",
                sevenStyle = SevenTextStyle.BodySmall,
            )
        }
    }
}
