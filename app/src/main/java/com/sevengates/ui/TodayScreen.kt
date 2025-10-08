package com.sevengates.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredHeightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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

private const val SNACK_TARGET = 3

@Suppress("FunctionName")
@Composable
fun TodayScreen(
    state: TodayUiState,
    onDailyLogChange: (DailyLogEntry) -> Unit,
    onStartSession: () -> Unit,
    onScheduleSnack: () -> Unit,
    onSwapSession: () -> Unit = {},
) {
    SevenSection(
        title = "Today",
        titleStyle = SevenTextStyle.HeadlineMedium,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        ReadinessCard(state)
        SessionPreviewCard(
            preview = state.sessionPreview,
            onStartSession = onStartSession,
            onSwapSession = onSwapSession,
        )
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
            sessionPreview = SessionPlanPreview(headline = "", bulletPoints = emptyList(), primaryActionLabel = "Start session"),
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
                SevenText(text = "We will nudge you when new signals come in.", sevenStyle = SevenTextStyle.BodySmall, color = SevenTheme.colors.onSurfaceVariant)
            } else {
                visibleDetails.forEachIndexed { index, line ->
                    ReadinessDetailChip(detail = parseReadinessDetail(line, index), modifier = Modifier.testTag("ReadinessDetail-$index"))
                }
            }
            if (details.size > 3) {
                TextButton(onClick = { expanded = !expanded }, modifier = Modifier.align(Alignment.End)) {
                    Text(text = if (expanded) "Show less" else "Show more")
                }
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun ReadinessDetailChip(detail: ReadinessDetailUi, modifier: Modifier = Modifier) {
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(detail.tint.copy(alpha = 0.12f))
                .padding(horizontal = SevenTheme.spacing.sm, vertical = SevenTheme.spacing.xs),
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier =
                Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(detail.tint),
            contentAlignment = Alignment.Center,
        ) {
            SevenText(text = detail.monogram, sevenStyle = SevenTextStyle.LabelMedium, color = SevenTheme.colors.onPrimary)
        }
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            SevenText(text = detail.title, sevenStyle = SevenTextStyle.BodyMedium)
            SevenText(text = detail.subtitle, sevenStyle = SevenTextStyle.BodySmall, color = detail.subduedTint)
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SessionPreviewCard(
    preview: SessionPlanPreview,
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
            preview.bulletPoints.forEachIndexed { index, bullet ->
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
            Spacer(modifier = Modifier.height(SevenTheme.spacing.sm))
            Column(verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs)) {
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
                    SevenButton(onClick = onStartSession, modifier = Modifier.fillMaxWidth()) {
                        SevenText(
                            text = preview.primaryActionLabel,
                            sevenStyle = SevenTextStyle.LabelLarge,
                            color = SevenTheme.colors.onPrimary,
                        )
                    }
                }
                TextButton(onClick = onSwapSession, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text(text = preview.secondaryActionLabel)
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
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            SevenText(text = "Daily log", sevenStyle = SevenTextStyle.TitleMedium)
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
    val completed = (SNACK_TARGET - snackCount).coerceIn(0, SNACK_TARGET)
    val progress = if (SNACK_TARGET == 0) 1f else completed.toFloat() / SNACK_TARGET.toFloat()

    SevenCard(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Today-SnacksCard"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier =
                        Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(SevenTheme.colors.secondary.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        progress = { progress },
                        strokeWidth = 6.dp,
                        modifier = Modifier.size(60.dp),
                    )
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(text = completed.toString(), style = MaterialTheme.typography.titleMedium)
                        Text(text = "of $SNACK_TARGET", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    SevenText(text = "Movement snacks", sevenStyle = SevenTextStyle.TitleSmall)
                    SevenText(text = "${SNACK_TARGET - completed} remaining today", sevenStyle = SevenTextStyle.BodySmall, color = SevenTheme.colors.onSurfaceVariant)
                }
            }
            SevenButton(
                onClick = onScheduleSnack,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .testTag("Today-ScheduleSnack"),
            ) {
                SevenText(
                    text = if (snackCount <= 0) "Log a recovery snack" else "Schedule movement snack",
                    sevenStyle = SevenTextStyle.LabelLarge,
                    color = SevenTheme.colors.onPrimary,
                )
            }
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

private fun parseReadinessDetail(raw: String, index: Int): ReadinessDetailUi {
    val normalized = raw.lowercase()
    return when {
        normalized.startsWith("sleep") -> {
            val value = raw.substringAfter(": ", raw)
            ReadinessDetailUi(title = "Sleep", subtitle = value, monogram = "Z", tint = Color(0xFF3B82F6))
        }
        normalized.contains("protein") ->
            ReadinessDetailUi(title = "Protein", subtitle = raw.substringAfter(": ", raw), monogram = "P", tint = Color(0xFF16A34A))
        normalized.contains("creatine") ->
            ReadinessDetailUi(title = "Creatine", subtitle = raw.substringAfter(": ", raw), monogram = "C", tint = Color(0xFF8B5CF6))
        normalized.contains("acwr") ->
            ReadinessDetailUi(title = "ACWR", subtitle = raw, monogram = "A", tint = Color(0xFFF97316))
        else ->
            ReadinessDetailUi(title = "Signal ${index + 1}", subtitle = raw, monogram = "S", tint = Color(0xFF2563EB))
    }
}
