package com.sevengates.recommendation

import com.sevengates.fixtures.FixtureLoader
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
        // Reproducible
        assertEquals(rec1.exercises, rec2.exercises)
        assertEquals(rec1, rec2)
    }
}
