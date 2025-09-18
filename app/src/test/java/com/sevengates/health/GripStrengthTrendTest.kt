package com.sevengates.health

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class GripStrengthTrendTest {
    @Test
    fun test_optionalGripStrengthTrend() {
        val byMonth =
            mapOf(
                "2024-12" to 28.0,
                "2025-01" to 30.0,
            )
        val calc = GripStrengthTrendCalculator(byMonth)

        val jan = calc.compute("2025-01")
        assertEquals(30.0, jan.currentKg)
        assertEquals(2.0, jan.deltaKg)

        val nov = calc.compute("2024-11")
        assertNull(nov.currentKg)
        assertNull(nov.deltaKg)
    }
}
