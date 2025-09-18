package com.sevengates.recommendation

import com.sevengates.gates.AgeBand
import com.sevengates.gates.BodyMassBand
import com.sevengates.gates.TrainingAge
import com.sevengates.gates.UserMode
import com.sevengates.gates.UserProfile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

private fun profile(): UserProfile =
    UserProfile(
        ageBand = AgeBand.AGE_35_55,
        trainingAge = TrainingAge.INTERMEDIATE,
        bodyMassBand = BodyMassBand.KG_70_90,
    )

class PlyoMappingByModeTest {
    @Test
    fun test_baseUses3LevelLadder() {
        val svc = RecommendationService()
        val plan = svc.recommendWeek(profile = profile(), mode = UserMode.LONGEVITY_BASE)
        assertEquals(setOf("L1", "L2", "L3"), plan.plyo.levelBias)
    }

    @Test
    fun test_athleteUsesFullLadder() {
        val svc = RecommendationService()
        val plan = svc.recommendWeek(profile = profile(), mode = UserMode.ATHLETE)
        assertEquals(setOf("L1", "L2", "L3", "L4", "L5"), plan.plyo.levelBias)
    }
}
