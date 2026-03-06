package com.sevengates.domain

import com.sevengates.data.UnitSystem
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

/**
 * Pure Kotlin utility for validating height values stored in centimeters.
 */
object HeightValidator {
    const val MIN_HEIGHT_CM = 100f
    const val MAX_HEIGHT_CM = 250f

    val MIN_HEIGHT_FT: Float =
        ceil((MIN_HEIGHT_CM / HeightConverter.CM_PER_FOOT) * 10f) / 10f
    val MAX_HEIGHT_FT: Float =
        floor((MAX_HEIGHT_CM / HeightConverter.CM_PER_FOOT) * 10f) / 10f

    fun isValid(heightCm: Float): Boolean = heightCm in MIN_HEIGHT_CM..MAX_HEIGHT_CM

    fun getValidationError(
        heightCm: Float,
        unitSystem: UnitSystem,
    ): String? {
        return when {
            heightCm < MIN_HEIGHT_CM ->
                when (unitSystem) {
                    UnitSystem.Metric -> "Height must be at least ${MIN_HEIGHT_CM.toInt()} cm"
                    UnitSystem.Imperial -> "Height must be at least ${formatFeet(MIN_HEIGHT_FT)} ft"
                }

            heightCm > MAX_HEIGHT_CM ->
                when (unitSystem) {
                    UnitSystem.Metric -> "Height must be at most ${MAX_HEIGHT_CM.toInt()} cm"
                    UnitSystem.Imperial -> "Height must be at most ${formatFeet(MAX_HEIGHT_FT)} ft"
                }

            else -> null
        }
    }

    private fun formatFeet(value: Float): String = String.format(Locale.US, "%.1f", value)
}
