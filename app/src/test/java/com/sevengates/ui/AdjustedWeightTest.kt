package com.sevengates.ui

import org.junit.Assert.assertEquals
import org.junit.Test

class AdjustedWeightTest {
    @Test
    fun bodyweightScalesDownPositiveBaseWeight() {
        val result = adjustedWeight(baseWeight = 60f, equipmentOption = EquipmentOption.BODYWEIGHT)

        assertEquals(36f, result, 0.001f)
    }

    @Test
    fun bodyweightReturnsZeroWhenBaseWeightIsNonPositive() {
        assertEquals(0f, adjustedWeight(baseWeight = 0f, equipmentOption = EquipmentOption.BODYWEIGHT), 0.001f)
        assertEquals(0f, adjustedWeight(baseWeight = -10f, equipmentOption = EquipmentOption.BODYWEIGHT), 0.001f)
    }

    @Test
    fun dumbbellsPreservesBaseWeight() {
        val result = adjustedWeight(baseWeight = 24f, equipmentOption = EquipmentOption.DUMBBELLS)

        assertEquals(24f, result, 0.001f)
    }

    @Test
    fun barbellsPreservesBaseWeight() {
        val result = adjustedWeight(baseWeight = 75f, equipmentOption = EquipmentOption.BARBELLS)

        assertEquals(75f, result, 0.001f)
    }

    @Test
    fun fullGymPreservesBaseWeight() {
        val result = adjustedWeight(baseWeight = 80f, equipmentOption = EquipmentOption.FULL_GYM)

        assertEquals(80f, result, 0.001f)
    }
}
