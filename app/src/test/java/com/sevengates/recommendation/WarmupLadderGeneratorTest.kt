package com.sevengates.recommendation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WarmupLadderGeneratorTest {
    private val generator = WarmupLadderGenerator()

    @Test
    fun `weighted ladders round loads to nearest inventory option`() {
        val ladder =
            generator.generateWeighted(
                targetWeightKg = 102.5f,
                availableLoads =
                    listOf(
                        20f,
                        30f,
                        40f,
                        50f,
                        60f,
                        70f,
                        80f,
                        90f,
                        100f,
                        102.5f,
                    ),
            )

        val weights = ladder.mapNotNull { it.weightKg }
        assertEquals(listOf(40f, 60f, 80f, 102.5f), weights)
        assertEquals(listOf(10, 8, 5, 3), ladder.map { it.reps })
    }

    @Test
    fun `bodyweight ladders ease into leverage target`() {
        val ladder = generator.generateBodyweight(targetLeverage = 4, baseHoldSeconds = 20)

        assertEquals(3, ladder.size)
        assertEquals(listOf(2, 3, 4), ladder.mapNotNull { it.leverageLevel })
        assertTrue(ladder.last().description.contains("Hold 20s"))
    }
}
