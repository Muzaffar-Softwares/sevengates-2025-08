package com.sevengates.ui

import java.time.LocalTime

/**
 * Status of a movement snack in the timeline.
 */
enum class SnackStatus {
    PENDING,
    COMPLETED,
    MISSED,
    DISMISSED,
}

/**
 * Represents a movement snack item for display in the vertical timeline.
 *
 * @property id Unique identifier for the snack
 * @property scheduledTime The time the snack was scheduled for
 * @property completedTime The time the snack was actually completed (if applicable)
 * @property status Current status of the snack
 */
data class SnackTimelineItem(
    val id: Long,
    val scheduledTime: LocalTime,
    val completedTime: LocalTime?,
    val status: SnackStatus,
)
