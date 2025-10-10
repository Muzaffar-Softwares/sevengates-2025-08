package com.sevengates.ui

import kotlin.test.assertEquals
import org.junit.Test

class AdjustedWeightTest {
    @Test
    fun bodyweight_scales_down_positive_base_weight() {
        val result = adjustedWeight(baseWeight = 60f, equipmentOption = EquipmentOption.BODYWEIGHT)

        assertEquals(36f, result, 0.001f)
    }

    @Test
    fun bodyweight_returns_zero_when_base_weight_is_non_positive() {
        assertEquals(0f, adjustedWeight(baseWeight = 0f, equipmentOption = EquipmentOption.BODYWEIGHT), 0.001f)
        assertEquals(0f, adjustedWeight(baseWeight = -10f, equipmentOption = EquipmentOption.BODYWEIGHT), 0.001f)
    }

    @Test
    fun dumbbells_preserves_base_weight() {
        val result = adjustedWeight(baseWeight = 24f, equipmentOption = EquipmentOption.DUMBBELLS)

        assertEquals(24f, result, 0.001f)
    }

    @Test
    fun barbells_preserves_base_weight() {
        val result = adjustedWeight(baseWeight = 75f, equipmentOption = EquipmentOption.BARBELLS)

        assertEquals(75f, result, 0.001f)
    }

    @Test
    fun fullGym_preserves_base_weight() {
        val result = adjustedWeight(baseWeight = 80f, equipmentOption = EquipmentOption.FULL_GYM)

        assertEquals(80f, result, 0.001f)
    }
}
