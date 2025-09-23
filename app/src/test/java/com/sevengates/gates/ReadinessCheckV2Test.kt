package com.sevengates.gates

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ReadinessCheckV2Test {
    @Test
    fun `reduces questions when signals agree`() {
        val gate = ReadinessCheckV2()
        val signals =
            ReadinessSignals(
                srpeXtimeJump = 0.05,
                recentImpactDoseOk = true,
                tendonPainNow = 1,
            )
        val q = gate.questionsFor(signals)
        assertTrue(q.size <= 2)
    }

    @Test
    fun `prompts when signals disagree`() {
        val gate = ReadinessCheckV2()
        val signals =
            ReadinessSignals(
                srpeXtimeJump = 0.2,
                recentImpactDoseOk = false,
                tendonPainNow = 3,
            )
        val q = gate.questionsFor(signals)
        assertTrue(q.size >= 3)
    }
}
