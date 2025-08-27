package com.sevengates.domain

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class AcwrCalculatorTest {
    @Test
    fun `acwr computes expected ratio`() {
        val daily = List(21) { 100.0 } + List(7) { 150.0 }
        val ratio = AcwrCalculator.compute(daily)
        // chronic = (21*100 + 7*150)/28 = (2100 + 1050)/28 = 112.5
        // acute = 150; ratio = 150/112.5 = 1.3333
        assertEquals(1.3333, ratio, 1e-4)
    }

    @Test
    fun `invalid input size returns 0`() {
        val ratio = AcwrCalculator.compute(listOf(1.0, 2.0))
        assertEquals(0.0, ratio, 0.0)
    }
}
