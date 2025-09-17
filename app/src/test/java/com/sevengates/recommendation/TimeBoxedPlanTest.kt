package com.sevengates.recommendation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class TimeBoxedPlanTest {
    @Test
    fun test_20minTrimsAccessoriesFirst() {
        val template =
            listOf(
                Block.primary("Back Squat 5x5"),
                Block.secondary("Bench Press 3x8"),
                Block.secondary("Row 3x8"),
                Block.accessory("Plank 3x60s"),
                Block.accessory("Curls 3x12"),
            )
        val planner = TimeBoxedSessionPlanner()
        val plan = planner.plan(template, minutes = 20)

        // Expect primaries retained; accessories dropped first deterministically
        val names = plan.map { it.name }
        assertEquals(listOf("Back Squat 5x5", "Bench Press 3x8", "Row 3x8"), names)
    }

    @Test
    fun test_45minKeepsFullTemplate() {
        val template =
            listOf(
                Block.primary("Back Squat 5x5"),
                Block.secondary("Bench Press 3x8"),
                Block.secondary("Row 3x8"),
                Block.accessory("Plank 3x60s"),
                Block.accessory("Curls 3x12"),
            )
        val planner = TimeBoxedSessionPlanner()
        val plan = planner.plan(template, minutes = 45)

        assertEquals(template.map { it.name }, plan.map { it.name })
    }
}
