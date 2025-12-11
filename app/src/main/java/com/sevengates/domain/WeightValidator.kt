package com.sevengates.domain

import com.sevengates.data.UnitSystem
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Pure Kotlin utility for validating weight values.
 *
 * Validates weight values against acceptable ranges and provides
 * localized error messages based on the user's unit preference.
 *
 * **Feature: onboarding-weight-input**
 * **Validates: Requirements 3.1, 3.2, 3.3, 3.4, 3.5**
 */
object WeightValidator {
    /**
     * Minimum acceptable weight in kilograms.
     * Values below this are considered invalid.
     */
    const val MIN_WEIGHT_KG = 20f

    /**
     * Maximum acceptable weight in kilograms.
     * Values above this are considered invalid.
     */
    const val MAX_WEIGHT_KG = 300f

    /**
     * Minimum acceptable weight in pounds (derived from MIN_WEIGHT_KG).
     * Uses ceiling to ensure the displayed limit is never below the actual kg threshold.
     * 20 kg * 2.20462 = 44.09 lbs -> ceiling -> 45 lbs
     */
    val MIN_WEIGHT_LBS: Int = ceil(MIN_WEIGHT_KG * WeightConverter.LBS_PER_KG).toInt()

    /**
     * Maximum acceptable weight in pounds (derived from MAX_WEIGHT_KG).
     * Uses floor to ensure the displayed limit is never above the actual kg threshold.
     * 300 kg * 2.20462 = 661.39 lbs -> floor -> 661 lbs
     */
    val MAX_WEIGHT_LBS: Int = floor(MAX_WEIGHT_KG * WeightConverter.LBS_PER_KG).toInt()

    /**
     * Validates whether a weight value in kilograms is within the acceptable range.
     *
     * @param weightKg Weight in kilograms to validate
     * @return true if the weight is within [MIN_WEIGHT_KG, MAX_WEIGHT_KG], false otherwise
     */
    fun isValid(weightKg: Float): Boolean = weightKg in MIN_WEIGHT_KG..MAX_WEIGHT_KG

    /**
     * Returns a validation error message if the weight is invalid, or null if valid.
     *
     * The error message is localized based on the user's unit preference.
     *
     * @param weightKg Weight in kilograms to validate
     * @param unitSystem The user's preferred unit system for error message formatting
     * @return Error message string if invalid, null if valid
     */
    fun getValidationError(
        weightKg: Float,
        unitSystem: UnitSystem,
    ): String? {
        return when {
            weightKg < MIN_WEIGHT_KG ->
                when (unitSystem) {
                    UnitSystem.Metric -> "Weight must be at least ${MIN_WEIGHT_KG.toInt()} kg"
                    UnitSystem.Imperial -> "Weight must be at least $MIN_WEIGHT_LBS lbs"
                }
            weightKg > MAX_WEIGHT_KG ->
                when (unitSystem) {
                    UnitSystem.Metric -> "Weight must be at most ${MAX_WEIGHT_KG.toInt()} kg"
                    UnitSystem.Imperial -> "Weight must be at most $MAX_WEIGHT_LBS lbs"
                }
            else -> null
        }
    }
}
