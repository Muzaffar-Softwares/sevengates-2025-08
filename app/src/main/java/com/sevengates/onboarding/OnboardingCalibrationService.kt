package com.sevengates.onboarding

/**
 * OnboardingCalibrationService derives initial training parameters from simple inputs.
 * Pure Kotlin, device-only. Keeps logic deterministic and minimal to satisfy tests.
 */
class OnboardingCalibrationService(
    private val store: CalibrationStore,
) {
    /**
     * Maps talk-test answers to a Z2 HR surrogate.
     * Simplest deterministic mapping to satisfy acceptance:
     *  - Can speak in full sentences but cannot sing -> ~mid Z2 (135 bpm)
     *  - Can sing -> lower target (120 bpm)
     *  - Otherwise -> slightly higher surrogate (145 bpm)
     */
    fun calibrateFromTalkTest(
        canSpeakInFullSentences: Boolean,
        canSing: Boolean,
    ): CalibrationResult {
        val z2 =
            when {
                canSpeakInFullSentences && !canSing -> 135
                canSing -> 120
                else -> 145
            }
        val merged = merge(store.current(), CalibrationResult(z2HrBpm = z2))
        store.save(merged)
        return merged
    }

    /**
     * Risk answers apply safer defaults when any risky condition is present.
     */
    fun applyRiskAnswers(
        heartCondition: Boolean,
        recentInjury: Boolean,
        dizziness: Boolean,
    ): CalibrationResult {
        val risky = heartCondition || recentInjury || dizziness
        val adjustment =
            if (risky) {
                CalibrationResult(conservativeVolumes = true, plyoLevelCap = 2)
            } else {
                CalibrationResult()
            }
        val merged = merge(store.current(), adjustment)
        store.save(merged)
        return merged
    }

    private fun merge(
        base: CalibrationResult?,
        delta: CalibrationResult,
    ): CalibrationResult {
        if (base == null) return delta
        return base.copy(
            z2HrBpm = delta.z2HrBpm ?: base.z2HrBpm,
            conservativeVolumes = base.conservativeVolumes || delta.conservativeVolumes,
            plyoLevelCap = kotlin.math.min(base.plyoLevelCap, delta.plyoLevelCap),
        )
    }
}
