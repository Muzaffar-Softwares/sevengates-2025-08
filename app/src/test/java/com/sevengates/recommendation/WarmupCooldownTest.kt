package com.sevengates.recommendation

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class WarmupCooldownTest {
    @Test
    fun test_warmupAndCooldownIncludedForAllSessions() {
        val library = WarmupCooldownLibrary()
        val strength = library.attachDefaults(RecSessionKind.STRENGTH, listOf("Back Squat 5x5"))
        val hypertrophy = library.attachDefaults(RecSessionKind.HYPERTROPHY, listOf("Goblet Squat 4x12"))
        val vo2 = library.attachDefaults(RecSessionKind.VO2, listOf("6 x (2' hard)"))

        // Each plan should start with warm-up and end with cooldown
        assertTrue(strength.first().contains("warm-up", ignoreCase = true))
        assertTrue(strength.last().contains("cool-down", ignoreCase = true))
        assertTrue(hypertrophy.first().contains("warm-up", ignoreCase = true))
        assertTrue(hypertrophy.last().contains("cool-down", ignoreCase = true))
        assertTrue(vo2.first().contains("warm-up", ignoreCase = true))
        assertTrue(vo2.last().contains("cool-down", ignoreCase = true))

        // Main content preserved in the middle
        assertEquals("Back Squat 5x5", strength[1])
        assertEquals("Goblet Squat 4x12", hypertrophy[1])
        assertEquals("6 x (2' hard)", vo2[1])
    }
}
