package com.sevengates.health

import java.time.YearMonth

/**
 * FieldTestCalculator computes walking speed metrics from monthly fixtures.
 * - 6-minute walk test (6MWT): uses distance in meters over 360 seconds to derive speed.
 * - 3-minute step test (fallback): directly provided as estimated walking speed in m/s.
 *
 * Inputs are provided per YearMonth formatted as "YYYY-MM".
 */
class FieldTestCalculator(
    private val sixMinuteWalkDistanceByMonth: Map<String, Int> = emptyMap(),
    private val stepFallbackSpeedByMonth: Map<String, Double> = emptyMap(),
) {
    data class WalkingSpeedSummary(
        val month: String,
        val distanceMeters: Int?, // present only if 6MWT performed in this month
        val speedMps: Double, // derived from 6MWT distance or fallback step speed
        val deltaMps: Double?, // current speed - prior month speed (if prior available)
    )

    fun computeWalkingSpeedSummary(month: String): WalkingSpeedSummary {
        val distanceMeters = sixMinuteWalkDistanceByMonth[month]
        val speedMps =
            if (distanceMeters != null) {
                distanceMeters / 360.0
            } else {
                stepFallbackSpeedByMonth[month] ?: 0.0
            }

        val prevMonth = previousMonth(month)
        val prevSpeed =
            sixMinuteWalkDistanceByMonth[prevMonth]?.let { it / 360.0 }
                ?: stepFallbackSpeedByMonth[prevMonth]

        val delta = prevSpeed?.let { speedMps - it }

        return WalkingSpeedSummary(
            month = month,
            distanceMeters = distanceMeters,
            speedMps = speedMps,
            deltaMps = delta,
        )
    }

    private fun previousMonth(month: String): String {
        val ym = YearMonth.parse(month)
        return ym.minusMonths(1).toString() // format YYYY-MM
    }
}
