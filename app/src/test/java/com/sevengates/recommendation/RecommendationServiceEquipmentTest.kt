package com.sevengates.recommendation

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class RecommendationServiceEquipmentTest {
    @Test
    fun `no equipment maps strength and hypertrophy to bodyweight alternatives`() {
        val context = RecommendationContext(acwrWindow28 = List(28) { 40.0 })
        val service = RecommendationService()

        val rec = service.suggest(context, equipment = EquipmentConfig.noEquipment())

        // All exercises should be bodyweight-friendly keywords
        val bwKeywords = listOf("Bodyweight", "Push-up", "Air Squat", "Lunge", "Plank")
        assertTrue(rec.exercises.isNotEmpty())
        assertTrue(rec.exercises.all { ex -> bwKeywords.any { kw -> ex.contains(kw, ignoreCase = true) } })
    }
}
