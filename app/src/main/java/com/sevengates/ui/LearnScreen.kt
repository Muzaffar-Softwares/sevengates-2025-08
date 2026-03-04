@file:Suppress("FunctionName")

package com.sevengates.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenCard
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextButton
import com.sevengates.designsystem.components.SevenTextStyle

@Composable
fun LearnScreen(
    state: LearnUiState,
    modifier: Modifier = Modifier,
    onCompleteLesson: (String) -> Unit = {},
) {
    LazyColumn(
        modifier =
            modifier
                .fillMaxSize()
                .testTag("LearnScreen"),
        contentPadding = PaddingValues(SevenTheme.spacing.lg),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        item {
            SevenText(text = "Learn", sevenStyle = SevenTextStyle.HeadlineMedium)
        }
        items(state.tracks, key = { it.title }) { track ->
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
                        SevenText(
                            text = lesson.requiredGateLabel ?: "Required",
                            sevenStyle = SevenTextStyle.LabelSmall,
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
            SevenText(
                text = lesson.durationLabel,
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            if (!lesson.completed) {
                SevenTextButton(onClick = { onCompleteLesson(lesson.id) }) {
                    SevenText(
                        text = "Mark done",
                        sevenStyle = SevenTextStyle.LabelLarge,
                        color = SevenTheme.colors.primary,
                    )
                }
            }
        }
    }
}
