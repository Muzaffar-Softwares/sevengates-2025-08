package com.sevengates.recommendation

import com.sevengates.gates.UserMode
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AthleteOnlyGatesTest {
    @Test
    fun test_baseSubstitutesGentlePower() {
        val svc = RecommendationService()
        val blocks = svc.speedBlocksFor(UserMode.LONGEVITY_BASE)

        // No athlete-only sprint content in Base mode
        assertFalse(blocks.any { it.contains("Sprint", ignoreCase = true) })
        assertFalse(blocks.any { it.contains("Speed Endurance", ignoreCase = true) })

        // Gentle power/isometric substitutions are present
        assertTrue(
            blocks.any {
                it.contains("Ankling", ignoreCase = true) ||
                    it.contains("Isometric", ignoreCase = true)
            },
        )
    }
}
