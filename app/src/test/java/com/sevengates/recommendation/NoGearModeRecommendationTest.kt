package com.sevengates.recommendation

import com.sevengates.gates.AgeBand
import com.sevengates.gates.BodyMassBand
import com.sevengates.gates.TrainingAge
import com.sevengates.gates.UserProfile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

private fun defaultProfile(): UserProfile =
    UserProfile(
        ageBand = AgeBand.AGE_35_55,
        trainingAge = TrainingAge.INTERMEDIATE,
        bodyMassBand = BodyMassBand.KG_70_90,
    )

class NoGearModeRecommendationTest {
    @Test
    fun `no-gear mode maps to bodyweight and talk-test protocols`() {
        val svc = RecommendationService(noGear = true)
        val rec = svc.recommendWeek(profile = defaultProfile())
        assertTrue(rec.z2.minutesPerSession in 30..45)
        assertTrue(rec.vo2.hardMinutesPerWeek in 12..18)
        assertTrue(rec.strength.modalities.contains("bodyweight"))
        assertEquals(true, rec.plyo.levelBias.containsAll(listOf("L1", "L2")))
        assertTrue(rec.safetyCaps.respected)
    }
}
