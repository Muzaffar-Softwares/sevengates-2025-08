package com.sevengates.health

import java.time.LocalDate

/**
 * Computes 7-day recent average vs prior 3-week baseline average for resting HR.
 * Lower is better; win if recent <= baseline * 0.95, flag if recent >= baseline * 1.05.
 */
class RestingHrTrendCalculator(
    private val adapter: HealthConnectAdapter,
) {
    data class Summary(
        val asOfDate: LocalDate,
        val recentAvgBpm: Double,
        val baselineAvgBpm: Double,
        val win: Boolean,
        val flag: Boolean,
    )

    suspend fun compute(asOfDate: LocalDate): Summary {
        val recent = averageForWindow(asOfDate, 0)
        val b1 = averageForWindow(asOfDate, 1)
        val b2 = averageForWindow(asOfDate, 2)
        val b3 = averageForWindow(asOfDate, 3)
        val baseline = listOf(b1, b2, b3).average()

        val win = baseline > 0.0 && recent <= baseline * 0.95
        val flag = baseline > 0.0 && recent >= baseline * 1.05

        return Summary(
            asOfDate,
            recentAvgBpm = recent,
            baselineAvgBpm = baseline,
            win = win,
            flag = flag,
        )
    }

    private suspend fun averageForWindow(
        asOfDate: LocalDate,
        weeksAgo: Int,
    ): Double {
        val end = asOfDate.minusDays(7L * weeksAgo)
        var sum = 0.0
        var count = 0
        for (i in 0 until 7) {
            val day = end.minusDays(i.toLong())
            val v = adapter.restingHeartRate(day)
            if (v != null) {
                sum += v
                count += 1
            }
        }
        return if (count == 0) 0.0 else sum / count
    }
}
