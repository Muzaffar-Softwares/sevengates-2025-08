package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.R
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenButton
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Suppress("FunctionName")
@Composable
fun TodayScreen(
    state: TodayUiState,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onStartSession: () -> Unit,
    onScheduleSnack: () -> Unit,
) {
    SevenSection(
        title = "Today",
        titleStyle = SevenTextStyle.HeadlineMedium,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        ReadinessCard(state)
        SessionPreviewCard(state.sessionPreview, onStartSession)
        SnacksCard(snackCount = state.snackDueCount, onScheduleSnack = onScheduleSnack)
        DailyLogCard(state = state.dailyLog, onDailyLogChange = onDailyLogChange)
    }
}

// Backward-compatible overload for existing tests
@Suppress("FunctionName")
@Composable
fun TodayScreen(onStartSession: () -> Unit) {
    val stub =
        TodayUiState(
            readiness = ReadinessSummary(headline = "", details = emptyList()),
            sessionPreview = SessionPlanPreview(headline = "", bulletPoints = emptyList()),
            snackDueCount = 0,
            dailyLog = DailyLogEntry(),
        )
    TodayScreen(
        state = stub,
        onDailyLogChange = {},
        onStartSession = onStartSession,
        onScheduleSnack = {},
    )
}

@Suppress("FunctionName")
@Composable
private fun ReadinessCard(state: TodayUiState) {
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
            state.readiness.details.forEachIndexed { index, line ->
                SevenText(
                    text = line,
                    modifier = Modifier.testTag("ReadinessDetail-$index"),
                    sevenStyle = SevenTextStyle.BodyMedium,
                )
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SessionPreviewCard(
    preview: SessionPlanPreview,
    onStartSession: () -> Unit,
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
            preview.bulletPoints.forEachIndexed { index, bullet ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_bullet),
                        contentDescription = "Bullet",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    SevenText(
                        text = bullet,
                        modifier = Modifier.testTag("SessionPreview-Item-$index"),
                        sevenStyle = SevenTextStyle.BodyMedium,
                    )
                }
            }
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .requiredHeightIn(min = 48.dp)
                        .semantics(mergeDescendants = true) {
                            role = Role.Button
                            onClick {
                                onStartSession()
                                true
                            }
                        }
                        .testTag("Today-StartSession"),
            ) {
                SevenButton(
                    onClick = onStartSession,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    SevenText(
                        text = "Start strength session",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.onPrimary,
                    )
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun DailyLogCard(
    state: DailyLogEntry,
    onDailyLogChange: (DailyLogEntry) -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-DailyLog"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            SevenText(text = "Daily Log", sevenStyle = SevenTextStyle.TitleMedium)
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

@Suppress("FunctionName")
@Composable
private fun SnacksCard(
    snackCount: Int,
    onScheduleSnack: () -> Unit,
) {
    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-SnacksCard"),
    ) {
        Row(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
                SevenText(text = "Movement snacks", sevenStyle = SevenTextStyle.TitleSmall)
                SevenText(text = "$snackCount due", sevenStyle = SevenTextStyle.BodyMedium)
            }
            IconButton(
                onClick = onScheduleSnack,
                modifier =
                    Modifier
                        .testTag("Today-ScheduleSnack")
                        .minimumInteractiveComponentSize()
                        .semantics { contentDescription = "Schedule movement snack" },
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_alarm),
                    contentDescription = "Schedule movement snack",
                )
            }
        }
    }
}
