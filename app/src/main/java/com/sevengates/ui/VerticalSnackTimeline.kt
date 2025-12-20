package com.sevengates.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import com.sevengates.designsystem.components.SevenText
import com.sevengates.designsystem.components.SevenTextStyle
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/**
 * Vertical timeline displaying movement snacks throughout the day.
 *
 * @param snacks List of snack timeline items to display
 * @param startHour Start hour of the active window (e.g., 9 for 9 AM)
 * @param endHour End hour of the active window (e.g., 18 for 6 PM)
 * @param currentTime Current time for displaying the time indicator
 * @param modifier Optional modifier for the timeline
 */
@Suppress("FunctionName", "LongMethod")
@Composable
fun VerticalSnackTimeline(
    snacks: List<SnackTimelineItem>,
    startHour: Int,
    endHour: Int,
    currentTime: LocalTime,
    modifier: Modifier = Modifier,
) {
    val timelineHeight = 300.dp
    val markerSize = 12.dp
    val timeFormatter = DateTimeFormatter.ofPattern("h:mm a")

    // Calculate total minutes in the active window
    val totalMinutes = (endHour - startHour) * 60

    // Helper function to calculate vertical position based on time
    fun timeToPosition(time: LocalTime): Float {
        val minutesFromStart = (time.hour - startHour) * 60 + time.minute
        return minutesFromStart.toFloat() / totalMinutes.toFloat()
    }

    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .height(timelineHeight)
                .testTag("VerticalSnackTimeline"),
        horizontalArrangement = Arrangement.spacedBy(SevenTheme.spacing.md),
    ) {
        // Time labels column
        Column(
            modifier =
                Modifier
                    .fillMaxHeight()
                    .width(60.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Start time
            SevenText(
                text = LocalTime.of(startHour, 0).format(timeFormatter),
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
            // End time
            SevenText(
                text = LocalTime.of(endHour, 0).format(timeFormatter),
                sevenStyle = SevenTextStyle.LabelSmall,
                color = SevenTheme.colors.onSurfaceVariant,
            )
        }

        // Timeline visualization
        Box(
            modifier =
                Modifier
                    .width(40.dp)
                    .fillMaxHeight(),
        ) {
            // Vertical line
            Canvas(
                modifier =
                    Modifier
                        .width(2.dp)
                        .fillMaxHeight()
                        .align(Alignment.Center),
            ) {
                drawLine(
                    color = Color.Gray.copy(alpha = 0.3f),
                    start = Offset(size.width / 2, 0f),
                    end = Offset(size.width / 2, size.height),
                    strokeWidth = 2.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }

            // Snack markers
            snacks.forEach { snack ->
                val displayTime = snack.completedTime ?: snack.scheduledTime
                val position = timeToPosition(displayTime)

                if (position in 0f..1f) {
                    Box(
                        modifier =
                            Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = timelineHeight * position)
                                .testTag("SnackMarker-${snack.id}"),
                    ) {
                        SnackMarker(
                            status = snack.status,
                            size = markerSize,
                        )
                    }
                }
            }

            // Current time indicator (only if within active window)
            val currentPosition = timeToPosition(currentTime)
            if (currentPosition in 0f..1f) {
                Box(
                    modifier =
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = timelineHeight * currentPosition)
                            .testTag("CurrentTimeIndicator"),
                ) {
                    CurrentTimeIndicator()
                }
            }
        }
    }
}

/**
 * Marker representing a snack on the timeline.
 */
@Suppress("FunctionName")
@Composable
private fun SnackMarker(
    status: SnackStatus,
    size: androidx.compose.ui.unit.Dp,
) {
    val (backgroundColor, borderColor) =
        when (status) {
            SnackStatus.COMPLETED ->
                SevenTheme.colors.primary to SevenTheme.colors.primary

            SnackStatus.PENDING ->
                Color.Transparent to SevenTheme.colors.onSurfaceVariant

            SnackStatus.MISSED ->
                SevenTheme.colors.error.copy(alpha = 0.3f) to SevenTheme.colors.error

            SnackStatus.DISMISSED ->
                SevenTheme.colors.surfaceVariant to SevenTheme.colors.onSurfaceVariant
        }

    Box(
        modifier =
            Modifier
                .size(size)
                .clip(CircleShape)
                .background(backgroundColor)
                .then(
                    if (status == SnackStatus.PENDING) {
                        Modifier
                    } else {
                        Modifier
                    },
                ),
    ) {
        // For pending status, draw a border
        if (status == SnackStatus.PENDING) {
            Canvas(modifier = Modifier.matchParentSize()) {
                drawCircle(
                    color = borderColor,
                    radius = this.size.width / 2,
                    style =
                        androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 2.dp.toPx(),
                        ),
                )
            }
        }
    }
}

/**
 * Indicator showing the current time on the timeline.
 */
@Suppress("FunctionName")
@Composable
private fun CurrentTimeIndicator() {
    Box(
        modifier =
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(SevenTheme.colors.secondary),
    )
}
