package com.sevengates.recommendation

import com.sevengates.fixtures.FixtureLoader
import com.sevengates.gates.AgeBand
import com.sevengates.gates.BodyMassBand
import com.sevengates.gates.TrainingAge
import com.sevengates.gates.UserProfile
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RecommendationServiceTest {
    @Test
    fun `VO2 locked scenario recommends Hypertrophy and includes VO2_LOCKED gate flag`() {
        val loader = FixtureLoader()
        val json = loader.loadText("gates/vo2_block_shortfall.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }

        val service = RecommendationService()
        val ctx = RecommendationContext(acwrWindow28 = daily)
        val rec1 = service.suggest(ctx)
        val rec2 = service.suggest(ctx)

        assertEquals(RecSessionKind.HYPERTROPHY, rec1.kind)
        assertTrue("VO2_LOCKED" in rec1.gates)
        // budgets and safetyFlags present from personalization
        assertTrue(rec1.budgets != null)
        assertTrue(rec1.safetyFlags.isNotEmpty())
        // Reproducible
        assertEquals(rec1.exercises, rec2.exercises)
        assertEquals(rec1, rec2)
    }

    @Test
    fun `strength recommendation includes bird dog accessory`() {
        val service = RecommendationService()
        val ctx =
            RecommendationContext(
                acwrWindow28 = List(21) { 60.0 } + List(7) { 120.0 },
            )

        val rec = service.suggest(ctx)

        assertEquals(RecSessionKind.STRENGTH, rec.kind)
        assertTrue(rec.exercises.any { it.contains("Bird Dog", ignoreCase = true) })
    }

    @Test
    fun `strength recommendation includes longevity movement staples`() {
        val service = RecommendationService()
        val ctx =
            RecommendationContext(
                acwrWindow28 = List(21) { 60.0 } + List(7) { 120.0 },
            )

        val rec = service.suggest(ctx)

        assertEquals(RecSessionKind.STRENGTH, rec.kind)
        assertTrue(rec.exercises.any { it.contains("Supported Step-Up", ignoreCase = true) })
        assertTrue(rec.exercises.any { it.contains("Half-Kneeling to Stand", ignoreCase = true) })
    }

    @Test
    fun `uses UserProfileProvider and returns computed budgets and flags`() {
        val provider =
            object : UserProfileProvider {
                override fun currentProfile(): UserProfile =
                    UserProfile(
                        ageBand = AgeBand.AGE_18_35,
                        trainingAge = TrainingAge.ADVANCED,
                        bodyMassBand = BodyMassBand.UNDER_70_KG,
                    )
            }

        val service = RecommendationService(profileProvider = provider)
        // Any context, budgets should be present regardless of unlocked gates
        val ctx = RecommendationContext(acwrWindow28 = List(28) { 20.0 })
        val rec = service.suggest(ctx)

        val budgets = rec.budgets!!
        // Base budgets scaled by factor 1.584 and rounded/clamped per GateEngine
        assertEquals(315, budgets.plyoL2ContactsPerLeg)
        assertEquals(125, budgets.plyoL3ContactsPerLeg)
        assertEquals(65, budgets.plyoL4ContactsPerLeg)
        assertEquals(40, budgets.plyoL5ContactsPerLeg)
        assertEquals(180, budgets.maxSpeedMeters)
        assertEquals(25, budgets.vo2HardMinutes)

        // Safety flag should include no-stack guidance
        assertTrue("NO_STACK_L4_L5_MAXSPEED" in rec.safetyFlags)
    }
}
