package com.sevengates.onboarding

/** Minimal persistence contract for onboarding calibration results. */
interface CalibrationStore {
    fun save(result: CalibrationResult)

    fun current(): CalibrationResult?
}
