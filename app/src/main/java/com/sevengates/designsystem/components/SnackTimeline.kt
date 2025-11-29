package com.sevengates.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Data class representing a movement snack marker on the timeline.
 *
 * @param scheduledTime The time the snack was scheduled for
 * @param completedTime The time the snack was completed (null if not completed)
 * @param isCompleted Whether the snack has been completed
 */
@Immutable
data class SnackMarker(
    val scheduledTime: LocalTime,
    val completedTime: LocalTime?,
    val isCompleted: Boolean,
)

private val TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a")

/**
 * SnackTimeline displays a horizontal timeline representing the user's waking hours
 * with markers for scheduled and completed movement snacks.
 *
 * @param wakeTime The user's wake time (start of timeline)
 * @param bedTime The user's bedtime (end of timeline)
 * @param currentTime The current time for displaying the "now" marker
 * @param snacks List of snack markers to display on the timeline
 * @param modifier Optional modifier for the timeline
 * @param onSnackTap Callback invoked when a snack marker is tapped
 */
@Suppress("FunctionName")
@Composable
fun SnackTimeline(
    wakeTime: LocalTime,
    bedTime: LocalTime,
    currentTime: LocalTime,
    snacks: List<SnackMarker>,
    modifier: Modifier = Modifier,
    onSnackTap: (SnackMarker) -> Unit = {},
) {
    val completedCount = snacks.count { it.isCompleted }
    val totalCount = snacks.size

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
    ) {
        // Timeline with markers
        TimelineTrack(
            wakeTime = wakeTime,
            bedTime = bedTime,
            currentTime = currentTime,
            snacks = snacks,
            onSnackTap = onSnackTap,
        )

        // Numerical summary
        Text(
            text = "$completedCount/$totalCount completed",
            style = SevenTheme.typography.bodySmall,
            color = SevenTheme.colors.onSurfaceVariant,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun TimelineTrack(
    wakeTime: LocalTime,
    bedTime: LocalTime,
    currentTime: LocalTime,
    snacks: List<SnackMarker>,
    onSnackTap: (SnackMarker) -> Unit,
) {
    val wakeMinutes = wakeTime.toSecondOfDay() / 60
    val bedMinutes = bedTime.toSecondOfDay() / 60
    val totalMinutes = bedMinutes - wakeMinutes
    val currentMinutes = currentTime.toSecondOfDay() / 60
    val isWithinWakingHours = currentMinutes in wakeMinutes..bedMinutes

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        // Timeline bar with markers
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .testTag("snack_timeline_track"),
        ) {
            // Background track
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(4.dp)
                        .align(Alignment.Center)
                        .background(
                            color = SevenTheme.colors.surfaceVariant,
                            shape = CircleShape,
                        ),
            )

            // Snack markers
            snacks.forEachIndexed { index, snack ->
                val markerTime =
                    if (snack.isCompleted && snack.completedTime != null) {
                        snack.completedTime
                    } else {
                        snack.scheduledTime
                    }
                val markerMinutes = markerTime.toSecondOfDay() / 60
                val position =
                    ((markerMinutes - wakeMinutes).toFloat() / totalMinutes).coerceIn(0f, 1f)

                SnackMarkerIndicator(
                    snack = snack,
                    index = index,
                    position = position,
                    onTap = { onSnackTap(snack) },
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }

            // Current time marker (only visible during waking hours)
            if (isWithinWakingHours) {
                val currentPosition = ((currentMinutes - wakeMinutes).toFloat() / totalMinutes).coerceIn(0f, 1f)
                CurrentTimeMarker(
                    currentTime = currentTime,
                    position = currentPosition,
                    modifier = Modifier.align(Alignment.CenterStart),
                )
            }
        }

        // Time labels
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = wakeTime.format(TIME_FORMATTER),
                style = SevenTheme.typography.labelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            Text(
                text = bedTime.format(TIME_FORMATTER),
                style = SevenTheme.typography.labelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SnackMarkerIndicator(
    snack: SnackMarker,
    index: Int,
    position: Float,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val markerSize = 16.dp
    val displayTime =
        if (snack.isCompleted && snack.completedTime != null) {
            snack.completedTime
        } else {
            snack.scheduledTime
        }
    val formattedTime = displayTime.format(TIME_FORMATTER)
    val contentDesc =
        if (snack.isCompleted) {
            "Completed snack at $formattedTime"
        } else {
            "Scheduled snack at $formattedTime"
        }
    val testTag =
        if (snack.isCompleted) {
            "snack_marker_filled_$index"
        } else {
            "snack_marker_unfilled_$index"
        }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = markerSize / 2),
    ) {
        Box(
            modifier =
                Modifier
                    .offset(x = (position * 100).dp * 2.5f) // Approximate positioning
                    .size(markerSize)
                    .clip(CircleShape)
                    .then(
                        if (snack.isCompleted) {
                            Modifier.background(SevenTheme.colors.primary)
                        } else {
                            Modifier
                                .background(SevenTheme.colors.surface)
                                .border(2.dp, SevenTheme.colors.outline, CircleShape)
                        },
                    )
                    .clickable { onTap() }
                    .testTag(testTag)
                    .semantics { contentDescription = contentDesc },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun CurrentTimeMarker(
    currentTime: LocalTime,
    position: Float,
    modifier: Modifier = Modifier,
) {
    val formattedTime = currentTime.format(TIME_FORMATTER)

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp),
    ) {
        Box(
            modifier =
                Modifier
                    .offset(x = (position * 100).dp * 2.5f) // Approximate positioning
                    .width(2.dp)
                    .height(24.dp)
                    .background(SevenTheme.colors.tertiary)
                    .testTag("current_time_marker")
                    .semantics { contentDescription = "Current time: $formattedTime" },
        )
    }
}
