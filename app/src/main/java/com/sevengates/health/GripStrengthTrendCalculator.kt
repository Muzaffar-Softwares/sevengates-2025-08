package com.sevengates.health

import java.time.YearMonth

/**
 * Computes optional grip strength trend from monthly inputs.
 * Hidden when no values exist for the month; shows delta vs previous month when available.
 */
class GripStrengthTrendCalculator(
    private val gripStrengthKgByMonth: Map<String, Double> = emptyMap(),
) {
    data class Summary(
        val month: String,
        val currentKg: Double?,
        val deltaKg: Double?,
    )

    fun compute(month: String): Summary {
        val current = gripStrengthKgByMonth[month]
        val prev = gripStrengthKgByMonth[previousMonth(month)]
        val delta = if (current != null && prev != null) current - prev else null
        return Summary(month = month, currentKg = current, deltaKg = delta)
    }

    private fun previousMonth(month: String): String = YearMonth.parse(month).minusMonths(1).toString()
}
