package com.sevengates.domain

import kotlin.math.roundToInt

/**
 * Pure Kotlin utility for height conversion between centimeters and feet.
 *
 * Height is stored internally in centimeters; feet is a display/input unit for onboarding.
 */
object HeightConverter {
    const val CM_PER_FOOT = 30.48f

    fun cmToFeet(cm: Float): Float = roundToTwoDecimals(cm / CM_PER_FOOT)

    fun feetToCm(feet: Float): Float = roundToTwoDecimals(feet * CM_PER_FOOT)

    fun roundToTwoDecimals(value: Float): Float = (value * 100).roundToInt() / 100f
}
