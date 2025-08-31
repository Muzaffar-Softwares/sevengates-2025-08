package com.sevengates.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class StreakUtilsTest {
    @Test
    fun `longestTrueStreak handles empty`() {
        assertEquals(0, longestTrueStreak(emptyList()))
    }

    @Test
    fun `longestTrueStreak handles all false`() {
        assertEquals(0, longestTrueStreak(listOf(false, false)))
    }

    @Test
    fun `longestTrueStreak computes max run`() {
        assertEquals(2, longestTrueStreak(listOf(true, false, true, true)))
        assertEquals(3, longestTrueStreak(listOf(true, true, true)))
        assertEquals(1, longestTrueStreak(listOf(false, true, false)))
    }
}
