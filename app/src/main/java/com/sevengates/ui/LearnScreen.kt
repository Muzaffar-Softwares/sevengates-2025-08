@file:Suppress("FunctionName")

package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenSection
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle

@Composable
fun LearnScreen(
    state: LearnUiState,
    modifier: Modifier = Modifier,
    onCompleteLesson: (String) -> Unit = {},
) {
    val scrollState = rememberScrollState()
    SevenSection(
        modifier =
            modifier
                .verticalScroll(scrollState)
                .testTag("LearnScreen"),
        title = "Learn",
        titleStyle = SevenTextStyle.HeadlineMedium,
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        state.tracks.forEach { track ->
            LearnTrackCard(track = track, onCompleteLesson = onCompleteLesson)
        }
    }
}

@Composable
private fun LearnTrackCard(
    track: LessonTrackUi,
    onCompleteLesson: (String) -> Unit,
) {
    SevenCard(
        modifier = Modifier.fillMaxWidth().testTag("LearnTrack-${track.title}"),
    ) {
        Column(
            modifier = Modifier.padding(SevenTheme.spacing.md),
            verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    SevenText(text = track.title, sevenStyle = SevenTextStyle.TitleMedium)
                    SevenText(
                        text = "${(track.progressFraction * 100).toInt()}% complete",
                        sevenStyle = SevenTextStyle.BodySmall,
                        color = SevenTheme.colors.onSurfaceVariant,
                    )
                }
                CircularProgressIndicator(progress = { track.progressFraction.coerceIn(0f, 1f) })
            }
            track.lessons.forEach { lesson ->
                LessonRow(lesson = lesson, onCompleteLesson = onCompleteLesson)
            }
        }
    }
}

@Composable
private fun LessonRow(
    lesson: LessonUi,
    onCompleteLesson: (String) -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("Lesson-${lesson.id}"),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.xs),
        ) {
            SevenText(text = lesson.title, sevenStyle = SevenTextStyle.TitleSmall)
            if (lesson.isRequired) {
                AssistChip(
                    onClick = {},
                    label = {
                        Text(
                            text = lesson.requiredGateLabel ?: "Required",
                            style = MaterialTheme.typography.labelSmall,
                        )
                    },
                    colors = AssistChipDefaults.assistChipColors(),
                    modifier = Modifier.testTag("Lesson-${lesson.id}-Required"),
                )
            }
            if (lesson.completed) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = SevenTheme.colors.primary,
                    modifier = Modifier.testTag("Lesson-${lesson.id}-CompletedIcon"),
                )
            }
        }
        SevenText(text = lesson.description, sevenStyle = SevenTextStyle.BodySmall)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
        ) {
            Text(
                text = lesson.durationLabel,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            )
            if (!lesson.completed) {
                TextButton(onClick = { onCompleteLesson(lesson.id) }) {
                    Text(text = "Mark done")
                }
            }
        }
    }
}
