package com.sevengates.ui

/**
 * State model for the SessionLogger screen.
 * Tracks exercises, sets, deviations, and overall session RPE.
 *
 * Requirements: 6.1, 6.4
 */
data class SessionLogState(
    val exercises: List<ExerciseLog>,
    val currentExercise: Int,
    val overallRpe: Int,
    val autoTrimApplied: Boolean,
    val deviations: List<Deviation>,
    val showSnackSchedulingSuggestion: Boolean = false,
)

/**
 * Represents a logged exercise with its sets and expansion state.
 */
data class ExerciseLog(
    val exerciseId: String,
    val exerciseName: String,
    val sets: List<SetLog>,
    val expanded: Boolean,
)

/**
 * Represents a single set within an exercise log.
 * Tracks target vs actual values and deviation from target.
 */
data class SetLog(
    val setNumber: Int,
    val targetReps: Int,
    val actualReps: Int,
    val targetWeight: Float,
    val actualWeight: Float,
    val rpe: Int,
    val deviationFromTarget: Int,
)

/**
 * Represents a deviation from target values that requires highlighting.
 */
data class Deviation(
    val exerciseId: String,
    val setIndex: Int,
    val type: DeviationType,
    val magnitude: Int,
)

/**
 * Types of deviations that can occur during session logging.
 */
enum class DeviationType {
    REPS,
    WEIGHT,
    RPE,
}
