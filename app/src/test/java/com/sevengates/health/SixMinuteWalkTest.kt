package com.sevengates.health

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class SixMinuteWalkTest {
    @Test
    fun test_distancePaceAndMonthlyDelta() {
        val sixMinuteWalkByMonth =
            mapOf(
                "2025-01" to 720, // meters in 6 minutes
            )
        val stepFallbackSpeedByMonth =
            mapOf(
                "2024-12" to 1.8, // m/s estimated walking speed from 3-min step test
            )
        val calc =
            FieldTestCalculator(
                sixMinuteWalkDistanceByMonth = sixMinuteWalkByMonth,
                stepFallbackSpeedByMonth = stepFallbackSpeedByMonth,
            )

        val jan = calc.computeWalkingSpeedSummary("2025-01")
        assertEquals(720, jan.distanceMeters)
        assertEquals(2.0, jan.speedMps, 1e-6)
        assertEquals(0.2, jan.deltaMps!!, 1e-6) // vs Dec fallback (1.8 m/s)

        val decFallback = calc.computeWalkingSpeedSummary("2024-12")
        assertEquals(null, decFallback.distanceMeters)
        assertEquals(1.8, decFallback.speedMps, 1e-6)
        assertEquals(null, decFallback.deltaMps) // no prior month fixture
    }
}
