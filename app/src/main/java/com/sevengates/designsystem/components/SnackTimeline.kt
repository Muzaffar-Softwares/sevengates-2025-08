package com.sevengates.designsystem.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlin.math.abs

/**
 * Data class representing a movement snack marker on the timeline.
 */
@Immutable
data class SnackMarker(
    val scheduledTime: LocalTime,
    val completedTime: LocalTime?,
    val isCompleted: Boolean,
)

/**
 * Configuration for the SnackTimeline component.
 */
@Immutable
data class SnackTimelineConfig(
    val wakeTime: LocalTime,
    val bedTime: LocalTime,
    val currentTime: LocalTime,
    val snacks: List<SnackMarker>,
)

private val TIME_FORMATTER = DateTimeFormatter.ofPattern("h:mm a")

/**
 * Layout dimensions for timeline marker positioning.
 */
@Immutable
private data class MarkerLayout(
    val trackWidth: Dp,
    val markerSize: Dp,
)

@Immutable
internal data class MarkerPlacement(
    val touchTargetOffset: Dp,
    val markerOffsetInTouchTarget: Dp,
)

@Immutable
private data class SnackTapTarget(
    val snack: SnackMarker,
    val centerOffset: Dp,
)

/**
 * SnackTimeline displays a horizontal timeline representing the user's waking hours
 * with markers for scheduled and completed movement snacks.
 */
@Suppress("FunctionName")
@Composable
fun SnackTimeline(
    config: SnackTimelineConfig,
    modifier: Modifier = Modifier,
    onSnackTap: (SnackMarker) -> Unit = {},
) {
    val completedCount = config.snacks.count { it.isCompleted }
    val totalCount = config.snacks.size

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(SevenTheme.spacing.sm),
    ) {
        TimelineTrack(config = config, onSnackTap = onSnackTap)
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
    config: SnackTimelineConfig,
    onSnackTap: (SnackMarker) -> Unit,
) {
    val timeCalc = TimelineCalculation(config.wakeTime, config.bedTime, config.currentTime)

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        TimelineBar(config = config, timeCalc = timeCalc, onSnackTap = onSnackTap)
        TimeLabels(wakeTime = config.wakeTime, bedTime = config.bedTime)
    }
}

private data class TimelineCalculation(
    val wakeTime: LocalTime,
    val bedTime: LocalTime,
    val currentTime: LocalTime,
) {
    val wakeMinutes = wakeTime.toSecondOfDay() / 60
    val bedMinutes = bedTime.toSecondOfDay() / 60
    val totalMinutes = bedMinutes - wakeMinutes
    val currentMinutes = currentTime.toSecondOfDay() / 60
    val isWithinWakingHours = currentMinutes in wakeMinutes..bedMinutes

    fun calculatePosition(time: LocalTime): Float {
        val minutes = time.toSecondOfDay() / 60
        return ((minutes - wakeMinutes).toFloat() / totalMinutes).coerceIn(0f, 1f)
    }
}

internal fun calculateMarkerPlacement(
    position: Float,
    trackWidth: Dp,
    markerSize: Dp,
    minTouchTarget: Dp,
): MarkerPlacement {
    val clampedPosition = position.coerceIn(0f, 1f)
    val markerOffset = trackWidth * clampedPosition
    val timelineWidth = trackWidth + markerSize
    val markerCenter = markerOffset + (markerSize / 2)
    val maxTouchTargetOffset = (timelineWidth - minTouchTarget).coerceAtLeast(0.dp)
    val touchTargetOffset = (markerCenter - (minTouchTarget / 2)).coerceIn(0.dp, maxTouchTargetOffset)
    val maxMarkerOffsetInTouchTarget = (minTouchTarget - markerSize).coerceAtLeast(0.dp)
    val markerOffsetInTouchTarget =
        (markerCenter - touchTargetOffset - (markerSize / 2)).coerceIn(0.dp, maxMarkerOffsetInTouchTarget)

    return MarkerPlacement(
        touchTargetOffset = touchTargetOffset,
        markerOffsetInTouchTarget = markerOffsetInTouchTarget,
    )
}

@Suppress("FunctionName")
@Composable
private fun TimelineBar(
    config: SnackTimelineConfig,
    timeCalc: TimelineCalculation,
    onSnackTap: (SnackMarker) -> Unit,
) {
    BoxWithConstraints(
        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("snack_timeline_track"),
    ) {
        val markerSize = 16.dp
        val layout =
            MarkerLayout(
                trackWidth = maxWidth - markerSize, // Account for marker size padding
                markerSize = markerSize,
            )
        TrackBackground()
        SnackMarkers(
            snacks = config.snacks,
            timeCalc = timeCalc,
            layout = layout,
            onSnackTap = onSnackTap,
        )
        if (timeCalc.isWithinWakingHours) {
            CurrentTimeMarker(
                currentTime = config.currentTime,
                position = timeCalc.calculatePosition(config.currentTime),
                trackWidth = layout.trackWidth,
                modifier = Modifier.align(Alignment.CenterStart),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun BoxScope.TrackBackground() {
    Box(
        modifier =
            Modifier
                .fillMaxWidth()
                .height(4.dp)
                .align(Alignment.Center)
                .background(color = SevenTheme.colors.surfaceVariant, shape = CircleShape),
    )
}

@Suppress("FunctionName")
@Composable
private fun BoxScope.SnackMarkers(
    snacks: List<SnackMarker>,
    timeCalc: TimelineCalculation,
    layout: MarkerLayout,
    onSnackTap: (SnackMarker) -> Unit,
) {
    val minTouchTarget = 48.dp
    val density = LocalDensity.current
    val tapTargets =
        snacks.map { snack ->
            val markerTime = snack.completedTime?.takeIf { snack.isCompleted } ?: snack.scheduledTime
            val position = timeCalc.calculatePosition(markerTime)
            val markerPlacement =
                calculateMarkerPlacement(
                    position = position,
                    trackWidth = layout.trackWidth,
                    markerSize = layout.markerSize,
                    minTouchTarget = minTouchTarget,
                )
            SnackTapTarget(
                snack = snack,
                centerOffset = markerPlacement.touchTargetOffset + (minTouchTarget / 2),
            )
        }

    snacks.forEachIndexed { index, snack ->
        val markerTime = snack.completedTime?.takeIf { snack.isCompleted } ?: snack.scheduledTime
        val position = timeCalc.calculatePosition(markerTime)
        SnackMarkerIndicator(
            snack = snack,
            index = index,
            position = position,
            layout = layout,
            onTap = { onSnackTap(snack) },
            modifier = Modifier.align(Alignment.CenterStart),
        )
    }

    if (tapTargets.isNotEmpty()) {
        Box(
            modifier =
                Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxWidth()
                    .height(minTouchTarget)
                    .pointerInput(tapTargets) {
                        detectTapGestures { tapOffset ->
                            val nearestTarget =
                                tapTargets.minByOrNull { target ->
                                    abs(tapOffset.x - with(density) { target.centerOffset.toPx() })
                                } ?: return@detectTapGestures
                            val nearestCenterPx = with(density) { nearestTarget.centerOffset.toPx() }
                            val touchRadiusPx = with(density) { (minTouchTarget / 2).toPx() }
                            if (abs(tapOffset.x - nearestCenterPx) <= touchRadiusPx) {
                                onSnackTap(nearestTarget.snack)
                            }
                        }
                    },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun TimeLabels(
    wakeTime: LocalTime,
    bedTime: LocalTime,
) {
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

@Suppress("FunctionName", "LongParameterList")
@Composable
private fun SnackMarkerIndicator(
    snack: SnackMarker,
    index: Int,
    position: Float,
    layout: MarkerLayout,
    onTap: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val minTouchTarget = 48.dp
    val markerPlacement =
        calculateMarkerPlacement(
            position = position,
            trackWidth = layout.trackWidth,
            markerSize = layout.markerSize,
            minTouchTarget = minTouchTarget,
        )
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
                .offset(x = markerPlacement.touchTargetOffset)
                .size(minTouchTarget)
                .clickable { onTap() }
                .testTag(testTag)
                .semantics { contentDescription = contentDesc },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier =
                Modifier
                    .offset(x = markerPlacement.markerOffsetInTouchTarget)
                    .size(layout.markerSize)
                    .clip(CircleShape)
                    .then(
                        if (snack.isCompleted) {
                            Modifier.background(SevenTheme.colors.primary)
                        } else {
                            Modifier
                                .background(SevenTheme.colors.surface)
                                .border(2.dp, SevenTheme.colors.outline, CircleShape)
                        },
                    ),
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun CurrentTimeMarker(
    currentTime: LocalTime,
    position: Float,
    trackWidth: Dp,
    modifier: Modifier = Modifier,
) {
    val density = LocalDensity.current
    val offsetX = with(density) { (trackWidth.toPx() * position).toDp() }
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
                    .offset(x = offsetX)
                    .width(2.dp)
                    .height(24.dp)
                    .background(SevenTheme.colors.tertiary)
                    .testTag("current_time_marker")
                    .semantics { contentDescription = "Current time: $formattedTime" },
        )
    }
}
