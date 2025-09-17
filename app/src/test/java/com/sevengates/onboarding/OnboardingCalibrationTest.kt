package com.sevengates.onboarding

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class OnboardingCalibrationTest {
    private class InMemoryCalibrationStore : CalibrationStore {
        private var saved: CalibrationResult? = null

        override fun save(result: CalibrationResult) {
            saved = result
        }

        override fun current(): CalibrationResult? = saved
    }

    @Test
    fun test_calibratesZ2TargetFromTalkTest() {
        val store = InMemoryCalibrationStore()
        val service = OnboardingCalibrationService(store)

        val result =
            service.calibrateFromTalkTest(
                canSpeakInFullSentences = true,
                canSing = false,
            )

        assertEquals(135, result.z2HrBpm)
        assertEquals(135, store.current()?.z2HrBpm)
    }

    @Test
    fun test_riskAnswersTriggerSaferDefaults() {
        val store = InMemoryCalibrationStore()
        val service = OnboardingCalibrationService(store)

        val result =
            service.applyRiskAnswers(
                heartCondition = true,
                recentInjury = false,
                dizziness = false,
            )

        assertTrue(result.conservativeVolumes)
        assertEquals(2, result.plyoLevelCap)
        assertTrue(store.current()?.conservativeVolumes == true)
        assertEquals(2, store.current()?.plyoLevelCap)
    }
}
