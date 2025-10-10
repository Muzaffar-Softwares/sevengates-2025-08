package com.sevengates.ui

import kotlin.test.assertEquals
import org.junit.Test

class AdjustedWeightTest {
    @Test
    fun `bodyweight scales down positive base weight`() {
        val result = adjustedWeight(baseWeight = 60f, equipmentOption = EquipmentOption.BODYWEIGHT)

        assertEquals(36f, result, 0.001f)
    }

    @Test
    fun `bodyweight returns zero when base weight is non positive`() {
        assertEquals(0f, adjustedWeight(baseWeight = 0f, equipmentOption = EquipmentOption.BODYWEIGHT), 0.001f)
        assertEquals(0f, adjustedWeight(baseWeight = -10f, equipmentOption = EquipmentOption.BODYWEIGHT), 0.001f)
    }

    @Test
    fun `dumbbells preserves base weight`() {
        val result = adjustedWeight(baseWeight = 24f, equipmentOption = EquipmentOption.DUMBBELLS)

        assertEquals(24f, result, 0.001f)
    }

    @Test
    fun `barbells preserves base weight`() {
        val result = adjustedWeight(baseWeight = 75f, equipmentOption = EquipmentOption.BARBELLS)

        assertEquals(75f, result, 0.001f)
    }

    @Test
    fun `full gym preserves base weight`() {
        val result = adjustedWeight(baseWeight = 80f, equipmentOption = EquipmentOption.FULL_GYM)

        assertEquals(80f, result, 0.001f)
    }
}
