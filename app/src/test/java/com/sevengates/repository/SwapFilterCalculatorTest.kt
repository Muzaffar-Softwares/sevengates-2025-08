package com.sevengates.repository

import org.junit.Assert.assertEquals
import org.junit.Test

class SwapFilterCalculatorTest {
    private val calculator = SwapFilterCalculator()

    @Test
    fun `full gym inventory exposes all filters`() {
        val filters =
            calculator.summaries(
                setOf(
                    EquipmentTag.BARBELL,
                    EquipmentTag.POWER_RACK,
                    EquipmentTag.ADJUSTABLE_BENCH,
                    EquipmentTag.DUMBBELLS,
                    EquipmentTag.KETTLEBELLS,
                    EquipmentTag.BANDS,
                    EquipmentTag.CABLE_MACHINE,
                    EquipmentTag.BODYWEIGHT,
                ),
            )

        val ids = filters.map { it.id }.toSet()
        assertEquals(setOf("barbell", "dumbbell", "machine", "band", "bodyweight"), ids)
        assertEquals(2, filters.first { it.id == "barbell" }.availableCount)
        assertEquals(3, filters.first { it.id == "dumbbell" }.availableCount)
        assertEquals(2, filters.first { it.id == "machine" }.availableCount)
        assertEquals(3, filters.first { it.id == "band" }.availableCount)
        assertEquals(7, filters.first { it.id == "bodyweight" }.availableCount)
    }

    @Test
    fun `limited dumbbell setup removes filters lacking equipment`() {
        val filters =
            calculator.summaries(
                setOf(
                    EquipmentTag.DUMBBELLS,
                    EquipmentTag.BODYWEIGHT,
                ),
            )

        val ids = filters.map { it.id }.toSet()
        assertEquals(setOf("dumbbell", "bodyweight"), ids)
        assertEquals(2, filters.first { it.id == "dumbbell" }.availableCount)
        assertEquals(7, filters.first { it.id == "bodyweight" }.availableCount)
    }
}
