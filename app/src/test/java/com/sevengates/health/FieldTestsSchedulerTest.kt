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

    @Test
    fun `rolls a new month's plan when previous month exists`() {
        val mem =
            object : FieldTestsRepo {
                private val items =
                    mutableListOf(
                        FieldTest("3-min pace", "2025-08"),
                        FieldTest("30s sit-to-stand", "2025-08"),
                        FieldTest("10s ankle pogos", "2025-08"),
                    )

                override fun upcoming(): List<FieldTest> = items.toList()

                override fun upsertAll(tests: List<FieldTest>) {
                    items.clear()
                    items.addAll(tests)
                }
            }

        val scheduler = FieldTestsScheduler(mem) { java.time.LocalDate.parse("2025-09-15") }
        scheduler.ensureMonthlyPlan()
        val plan = scheduler.getUpcoming()

        assertTrue(plan.all { it.scheduledMonth == "2025-09" })
        assertTrue(
            plan.map { it.name }.containsAll(
                listOf("3-min pace", "30s sit-to-stand", "10s ankle pogos"),
            ),
        )
    }
}
