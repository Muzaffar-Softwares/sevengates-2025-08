package com.sevengates.ui

import com.sevengates.data.EquipmentInventory
import com.sevengates.data.EquipmentItem
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class EquipmentSelectionTest {
    @Test
    fun kettlebellsOnlyDoNotDeriveDumbbellFallbackRecommendations() {
        val fallback =
            EquipmentInventory(
                selectedItems = setOf(EquipmentItem.KETTLEBELLS),
            ).derivedEquipmentOption()

        val config = EquipmentInventory.BODYWEIGHT_ONLY.toRecommendationConfig(fallback)

        assertEquals(EquipmentOption.BODYWEIGHT, fallback)
        assertFalse(config.hasDumbbells)
    }

    @Test
    fun medicineBallsOnlyDoNotEnableDumbbellRecommendations() {
        val inventory =
            EquipmentInventory(
                selectedItems = setOf(EquipmentItem.MEDICINE_BALLS),
            )

        val config = inventory.toRecommendationConfig(EquipmentOption.BODYWEIGHT)

        assertFalse(config.hasDumbbells)
    }

    @Test
    fun kettlebellsOnlyDoNotEnableDumbbellRecommendations() {
        val inventory =
            EquipmentInventory(
                selectedItems = setOf(EquipmentItem.KETTLEBELLS),
            )

        val config = inventory.toRecommendationConfig(EquipmentOption.BODYWEIGHT)

        assertFalse(config.hasDumbbells)
    }

    @Test
    fun dumbbellsEnableDumbbellRecommendations() {
        val inventory =
            EquipmentInventory(
                selectedItems = setOf(EquipmentItem.DUMBBELLS_ADJUSTABLE),
            )

        val config = inventory.toRecommendationConfig(EquipmentOption.BODYWEIGHT)

        assertTrue(config.hasDumbbells)
    }

    @Test
    fun dumbbellsDoDeriveDumbbellFallbackRecommendations() {
        val fallback =
            EquipmentInventory(
                selectedItems = setOf(EquipmentItem.DUMBBELLS_ADJUSTABLE),
            ).derivedEquipmentOption()

        val config = EquipmentInventory.BODYWEIGHT_ONLY.toRecommendationConfig(fallback)

        assertEquals(EquipmentOption.DUMBBELLS, fallback)
        assertTrue(config.hasDumbbells)
    }
}
