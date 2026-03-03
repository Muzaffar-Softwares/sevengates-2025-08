package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
fun TrainScreen(
    state: TrainUiState,
    modifier: Modifier = Modifier,
    onOpenLesson: () -> Unit = {},
) {
    val scrollState = rememberScrollState()
    BoxWithConstraints(
        modifier =
            modifier
                .fillMaxSize()
                .testTag("TrainScreen"),
    ) {
        val isWide = maxWidth >= 700.dp
        val contentWidthModifier =
            if (isWide) {
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = 960.dp)
            } else {
                Modifier.fillMaxWidth()
            }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            SevenSection(
                modifier = contentWidthModifier.verticalScroll(scrollState),
                title = "Train",
                titleStyle = SevenTextStyle.HeadlineMedium,
                verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            ) {
                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
                        ) {
                            state.programBuilder?.let {
                                ProgramBuilderCard(
                                    state = it,
                                    onSplitChange = {},
                                    onGoalChange = {},
                                    onDurationChange = {},
                                    onEquipmentChange = {},
                                )
                            }
                            PlannerCard(planner = state.planner)
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
                        ) {
                            WeekScorecard(
                                states = state.gateStates,
                                safetyFlags = state.safetyFlags,
                                plyoBudget = state.plyoBudget,
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .testTag("Train-WeekScorecard"),
                                scrollable = false,
                            )
                            state.lessonTeaser?.let {
                                LessonTeaserCard(teaser = it, onOpenLesson = onOpenLesson)
                            }
                        }
                    }
                } else {
                    state.programBuilder?.let {
                        ProgramBuilderCard(
                            state = it,
                            onSplitChange = {},
                            onGoalChange = {},
                            onDurationChange = {},
                            onEquipmentChange = {},
                        )
                    }
                    PlannerCard(planner = state.planner)
                    WeekScorecard(
                        states = state.gateStates,
                        safetyFlags = state.safetyFlags,
                        plyoBudget = state.plyoBudget,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .testTag("Train-WeekScorecard"),
                        scrollable = false,
                    )
                    state.lessonTeaser?.let {
                        LessonTeaserCard(teaser = it, onOpenLesson = onOpenLesson)
                    }
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun PlannerCard(planner: List<PlannerDayUi>) {
    if (planner.isEmpty()) return
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Train-Planner"),
    ) {
        LazyRow(
            modifier =
                Modifier
                    .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
            contentPadding = PaddingValues(SevenTheme.spacing.md),
        ) {
            items(planner) { day ->
                PlannerDayColumn(day = day)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun PlannerDayColumn(day: PlannerDayUi) {
    Column(
        modifier =
            Modifier
                .testTag("PlannerDay-${day.dayLabel}"),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SevenText(text = day.dayLabel, sevenStyle = SevenTextStyle.LabelMedium)
        StatusPill(status = day.status, dayLabel = day.dayLabel)
        day.gateBadges.forEachIndexed { index, badge ->
            PlannerBadge(
                text = badge,
                modifier = Modifier.testTag("PlannerDay-${day.dayLabel}-Badge-$index"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun StatusPill(
    status: PlannerDayStatus,
    dayLabel: String,
) {
    val (label, color) =
        when (status) {
            PlannerDayStatus.Completed -> "Done" to SevenTheme.colors.secondary
            PlannerDayStatus.Upcoming -> "Next" to SevenTheme.colors.primary
            PlannerDayStatus.Missed -> "Missed" to SevenTheme.colors.error
        }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        modifier = Modifier.testTag("PlannerDay-$dayLabel-Status"),
    ) {
        Box(
            modifier =
                Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
        )
        SevenText(text = label, sevenStyle = SevenTextStyle.LabelSmall, color = color)
    }
}

@Suppress("FunctionName")
@Composable
internal fun PlannerBadge(
    text: String,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .clip(RoundedCornerShape(12.dp))
                .background(SevenTheme.colors.surfaceVariant.copy(alpha = 0.4f))
                .padding(horizontal = SevenTheme.spacing.sm, vertical = SevenTheme.spacing.xs / 2),
    ) {
        SevenText(text = text, sevenStyle = SevenTextStyle.LabelSmall, color = SevenTheme.colors.onSurfaceVariant)
    }
}

@Suppress("FunctionName")
@Composable
fun ProgramBuilderCard(
    state: ProgramBuilderUiState,
    onSplitChange: (ProgramSplit) -> Unit,
    onGoalChange: (ProgramGoal) -> Unit,
    onDurationChange: (Int) -> Unit,
    onEquipmentChange: (EquipmentOption) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("ProgramBuilderCard"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenText(text = "Program builder", sevenStyle = SevenTextStyle.TitleMedium)
            ProgramBuilderSelections(
                state = state,
                onSplitChange = onSplitChange,
                onGoalChange = onGoalChange,
                onDurationChange = onDurationChange,
                onEquipmentChange = onEquipmentChange,
            )
            ProgramBuilderDetails(
                lockedMessage = state.lockedTemplatesMessage,
                gateProgress = state.gateProgress,
                warmupSets = state.warmupSets,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun LessonTeaserCard(
    teaser: LessonTeaserUi,
    onOpenLesson: () -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Train-LessonTeaser"),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = teaser.title, sevenStyle = SevenTextStyle.TitleMedium)
            SevenText(
                text = teaser.description,
                sevenStyle = SevenTextStyle.BodyMedium,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(SevenTheme.spacing.xs))
            TextButton(
                onClick = onOpenLesson,
                modifier = Modifier.align(Alignment.End),
            ) {
                SevenText(text = teaser.actionLabel, sevenStyle = SevenTextStyle.LabelLarge)
            }
        }
    }
}
