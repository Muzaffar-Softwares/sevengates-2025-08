package com.sevengates.domain.logger

/**
 * Deterministic coaching advice surfaced after logging a strength set.
 *
 * The enum names intentionally align with analytics payload values for
 * compatibility with downstream dashboards.
 */
enum class SetAdvice(val analyticsValue: String) {
    ScheduleUp("schedule_up"),
    AddWeightNow("add_weight_now"),
    KeepWeightAddReps("keep_weight_add_reps"),
    ReduceWeight("reduce_weight"),
    Maintain("maintain"),
}

/**
 * Represents which side of a unilateral movement the set captures.
 *
 * When `null`, the set applies to both sides (bilateral movement).
 */
enum class UnilateralSide {
    Left,
    Right,
}
