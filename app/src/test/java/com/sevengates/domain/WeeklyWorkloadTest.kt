package com.sevengates.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WeeklyWorkloadTest {
    @Test
    fun `sumOfLastNDays sums last N days`() {
        val daily = listOf(10.0, 20.0, 30.0, 40.0)
        val sum = sumOfLastNDays(daily, 3)
        assertEquals(90.0, sum, 0.0)
    }

    @Test
    fun `sumOfLastNDays validates inputs`() {
        assertEquals(0.0, sumOfLastNDays(emptyList(), 3), 0.0)
        assertEquals(0.0, sumOfLastNDays(listOf(1.0, -2.0), 2), 0.0)
        assertEquals(0.0, sumOfLastNDays(listOf(1.0, Double.NaN), 2), 0.0)
        assertEquals(0.0, sumOfLastNDays(listOf(1.0), 0), 0.0)
    }
}
