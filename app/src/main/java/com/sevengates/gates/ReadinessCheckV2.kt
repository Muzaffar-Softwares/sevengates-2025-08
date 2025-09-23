package com.sevengates.gates

/**
 * Readiness Check v2: asks fewer questions when key load/tendon signals agree,
 * and expands the questionnaire when they disagree.
 */
class ReadinessCheckV2 {
    fun questionsFor(signals: ReadinessSignals): List<String> {
        return if (signals.areLowRiskAgreeing()) {
            listOf(
                "Any soreness lingering today?",
                "Any unusual fatigue this morning?",
            )
        } else {
            listOf(
                "Rate overall fatigue (1–5)",
                "Was yesterday's impact dose high?",
                "Current tendon pain (0–10)?",
                "Any red flags (dizziness, illness)?",
            )
        }
    }

    private fun ReadinessSignals.areLowRiskAgreeing(): Boolean {
        val jumpOk = srpeXtimeJump <= JUMP_OK_THRESHOLD
        val impactOk = recentImpactDoseOk
        val tendonOk = tendonPainNow <= TENDON_OK_MAX
        return jumpOk && impactOk && tendonOk
    }

    private companion object {
        private const val JUMP_OK_THRESHOLD: Double = 0.10
        private const val TENDON_OK_MAX: Int = 1
    }
}

/**
 * Minimal signal set required by the readiness check.
 */
data class ReadinessSignals(
    val srpeXtimeJump: Double,
    val recentImpactDoseOk: Boolean,
    val tendonPainNow: Int,
)
