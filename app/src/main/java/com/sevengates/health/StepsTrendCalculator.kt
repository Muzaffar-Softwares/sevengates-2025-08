package com.sevengates.health

import java.time.LocalDate

enum class TrendArrow { UP, DOWN, FLAT }

/**
 * Computes weekly steps total and a simple 4-week trend indicator.
 * Trend compares the most recent 7-day block against the mean of the 3 prior weeks.
 * Thresholds: +10% → UP, −10% → DOWN, otherwise FLAT.
 */
class StepsTrendCalculator(
    private val adapter: HealthConnectAdapter,
) {
    data class WeeklySummary(
        val weekEnding: LocalDate,
        val weeklyTotal: Int,
        val trend: TrendArrow,
    )

    suspend fun computeWeeklySummary(weekEndingInclusive: LocalDate): WeeklySummary {
        val lastWeek = totalForWindow(weekEndingInclusive, 0)
        val prev1 = totalForWindow(weekEndingInclusive, 1)
        val prev2 = totalForWindow(weekEndingInclusive, 2)
        val prev3 = totalForWindow(weekEndingInclusive, 3)

        val prevAvg =
            listOf(prev1, prev2, prev3)
                .average()
                .coerceAtLeast(0.0)
        val trend =
            when {
                prevAvg <= 0.0 -> TrendArrow.FLAT
                lastWeek >= prevAvg * 1.10 -> TrendArrow.UP
                lastWeek <= prevAvg * 0.90 -> TrendArrow.DOWN
                else -> TrendArrow.FLAT
            }
        return WeeklySummary(weekEndingInclusive, lastWeek, trend)
    }

    private suspend fun totalForWindow(
        weekEndingInclusive: LocalDate,
        weeksAgo: Int,
    ): Int {
        val end = weekEndingInclusive.minusDays(7L * weeksAgo)
        var sum = 0
        for (i in 0 until 7) {
            val day = end.minusDays(i.toLong())
            sum += adapter.steps(day) ?: 0
        }
        return sum
    }
}
