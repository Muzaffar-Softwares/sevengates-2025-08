package com.sevengates.onboarding

/**
 * Result of onboarding calibration.
 * - z2HrBpm: Z2 heart-rate surrogate (bpm), derived from talk-test
 * - conservativeVolumes: whether to bias toward safer volumes
 * - plyoLevelCap: upper bound on plyometric level allowed by defaults
 */
data class CalibrationResult(
    val z2HrBpm: Int? = null,
    val conservativeVolumes: Boolean = false,
    val plyoLevelCap: Int = 5,
)
