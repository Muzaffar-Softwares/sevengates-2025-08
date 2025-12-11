package com.sevengates.domain

import kotlin.math.roundToInt

/**
 * Pure Kotlin utility for weight unit conversion between kilograms and pounds.
 *
 * All weight values are stored internally in kilograms with two decimal places precision.
 * This utility handles conversion at the UI boundary.
 *
 * **Feature: onboarding-weight-input**
 * **Validates: Requirements 2.4, 2.5, 1.2, 1.4**
 */
object WeightConverter {
    /**
     * Conversion constant: pounds per kilogram.
     * Standard conversion factor: 1 kg = 2.20462 lbs
     */
    const val LBS_PER_KG = 2.20462f

    /**
     * Converts a weight value from kilograms to pounds.
     *
     * @param kg Weight in kilograms
     * @return Weight in pounds, rounded to two decimal places
     */
    fun kgToLbs(kg: Float): Float = roundToTwoDecimals(kg * LBS_PER_KG)

    /**
     * Converts a weight value from pounds to kilograms.
     *
     * @param lbs Weight in pounds
     * @return Weight in kilograms, rounded to two decimal places
     */
    fun lbsToKg(lbs: Float): Float = roundToTwoDecimals(lbs / LBS_PER_KG)

    /**
     * Rounds a floating-point value to two decimal places.
     *
     * Uses standard rounding (half-up) to ensure consistent precision
     * across all weight values.
     *
     * @param value The value to round
     * @return The value rounded to two decimal places
     */
    fun roundToTwoDecimals(value: Float): Float = (value * 100).roundToInt() / 100f
}
