package com.sevengates.experiments

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test

class ExperimentAssignerTest {
    @Test
    fun test_deterministicAssignmentByDeviceId() {
        val toggles =
            listOf(
                ExperimentToggle(
                    id = "session_duration",
                    variants =
                        listOf(
                            ExperimentVariant(id = "control", flags = mapOf("planner.session_minutes" to "20")),
                            ExperimentVariant(id = "variant_a", flags = mapOf("planner.session_minutes" to "30")),
                            ExperimentVariant(id = "variant_b", flags = mapOf("planner.session_minutes" to "40")),
                        ),
                ),
            )

        val assigner = ExperimentAssigner(toggles)

        val deviceId = "device-alpha"
        val firstAssignment = assigner.assignmentFor("session_duration", deviceId)

        repeat(5) {
            assertEquals(firstAssignment, assigner.assignmentFor("session_duration", deviceId))
        }

        val secondAssignment = assigner.assignmentFor("session_duration", "device-bravo")
        assertNotEquals(firstAssignment.variantId, secondAssignment.variantId)
    }

    @Test
    fun test_plannerFlagsAggregateAssignments() {
        val toggles =
            listOf(
                ExperimentToggle(
                    id = "session_duration",
                    variants =
                        listOf(
                            ExperimentVariant(id = "control", flags = mapOf("planner.session_minutes" to "20")),
                            ExperimentVariant(id = "variant_a", flags = mapOf("planner.session_minutes" to "30")),
                        ),
                ),
                ExperimentToggle(
                    id = "cta_copy",
                    variants =
                        listOf(
                            ExperimentVariant(id = "baseline", flags = mapOf("planner.cta_copy" to "Keep Going")),
                            ExperimentVariant(id = "uplift", flags = mapOf("planner.cta_copy" to "Crush The Week")),
                        ),
                ),
            )

        val assigner = ExperimentAssigner(toggles)
        val deviceId = "device-alpha"

        val expected =
            buildMap {
                toggles.forEach { toggle ->
                    val assignment = assigner.assignmentFor(toggle.id, deviceId)
                    putAll(assignment.flags)
                }
            }

        val flags = assigner.plannerFlagsFor(deviceId)

        assertEquals(expected, flags)
        assertEquals(expected, assigner.plannerFlagsFor(deviceId))
    }
}
