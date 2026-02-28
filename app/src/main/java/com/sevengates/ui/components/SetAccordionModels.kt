package com.sevengates.ui.components

import androidx.compose.runtime.Immutable
import kotlin.math.abs

/**
 * Data model for an exercise log containing multiple sets.
 * Used by SetAccordion to display and manage exercise logging.
 *
 * @param exerciseId Unique identifier for the exercise
 * @param exerciseName Display name of the exercise
 * @param sets List of set logs for this exercise
 * @param expanded Whether the accordion is currently expanded
 */
@Immutable
data class ExerciseLog(
    val exerciseId: String,
    val exerciseName: String,
    val sets: List<SetLog>,
    val expanded: Boolean,
)

/**
 * Data model for a single set log within an exercise.
 * Tracks target vs completed values for reps and weight.
 *
 * Requirements: 6.1, 6.2
 * - Supports deviation detection for reps (>2 from target)
 * - Supports deviation detection for weight (>10% from target)
 *
 * @param setId Unique identifier for the set
 * @param setNumber The set number (1, 2, 3, etc.)
 * @param targetReps Target number of reps for this set
 * @param completedReps Actual completed reps
 * @param targetWeightKg Target weight in kilograms
 * @param completedWeightKg Actual weight used in kilograms
 */
@Immutable
data class SetLog(
    val setId: String,
    val setNumber: Int,
    val targetReps: Int,
    val completedReps: Int,
    val targetWeightKg: Float,
    val completedWeightKg: Float,
) {
    /**
     * Calculates the absolute deviation between completed and target reps.
     * Used for highlighting when deviation > 2 (Requirement 6.1)
     */
    val repDeviation: Int
        get() = abs(completedReps - targetReps)

    /**
     * Calculates the weight deviation as a percentage of target weight.
     * Used for coaching feedback when deviation > 10% (Requirement 6.2)
     * Returns 0 for bodyweight exercises (targetWeightKg = 0)
     */
    val weightDeviationPercent: Float
        get() =
            if (targetWeightKg > 0f) {
                abs(completedWeightKg - targetWeightKg) / targetWeightKg
            } else {
                0f
            }
}

/**
 * Utility object for detecting significant deviations in set logs.
 * Implements the threshold logic from Requirements 6.1 and 6.2.
 */
object DeviationDetector {
    /**
     * Threshold for significant rep deviation (Requirement 6.1)
     * WHEN the User enters rep values that deviate more than two units from the target
     */
    const val REP_DEVIATION_THRESHOLD = 2

    /**
     * Threshold for significant weight deviation as a percentage (Requirement 6.2)
     * WHEN the User enters weight values that deviate more than 10% from the target
     */
    const val WEIGHT_DEVIATION_THRESHOLD = 0.10f

    /**
     * Checks if the set has a significant rep deviation (>2 from target).
     * Requirement 6.1: THE SevenDomains System SHALL highlight the deviation with a visual indicator
     */
    fun hasSignificantRepDeviation(setLog: SetLog): Boolean = setLog.repDeviation > REP_DEVIATION_THRESHOLD

    /**
     * Checks if the set has a significant weight deviation (>10% from target).
     * Requirement 6.2: THE SevenDomains System SHALL display coaching feedback explaining the impact
     */
    fun hasSignificantWeightDeviation(setLog: SetLog): Boolean {
        // Bodyweight exercises (0 target weight) don't have weight deviations
        if (setLog.targetWeightKg <= 0f) return false
        return setLog.weightDeviationPercent > WEIGHT_DEVIATION_THRESHOLD
    }
}
