package com.sevengates.health

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class FieldTestsSchedulerTest {
    @Test
    fun `schedules and persists monthly field tests`() {
        val scheduler = FieldTestsScheduler.inMemory()
        scheduler.ensureMonthlyPlan()
        val plan = scheduler.getUpcoming()
        assertTrue(plan.any { it.name == "3-min pace" })
        assertTrue(plan.any { it.name == "30s sit-to-stand" })
        assertTrue(plan.any { it.name == "10s ankle pogos" })
    }
}
