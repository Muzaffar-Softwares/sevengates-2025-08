package com.sevengates.health

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import java.time.LocalDate

class StepsTrendCalculatorTest {
    @Test
    fun test_weeklyStepsTotalAndTrend() =
        runBlocking {
            val endOfWeek = LocalDate.of(2025, 1, 28) // Tuesday; calculator uses last 7 days ending here

            fun fixturesFor4Weeks(
                lastWeekDaily: Int,
                prev1Daily: Int,
                prev2Daily: Int,
                prev3Daily: Int,
            ): Map<LocalDate, Int> {
                val result = mutableMapOf<LocalDate, Int>()
                // Weeks are contiguous blocks of 7 days ending at endOfWeek
                for (i in 0 until 7) {
                    result[endOfWeek.minusDays(i.toLong())] = lastWeekDaily
                }
                for (i in 7 until 14) {
                    result[endOfWeek.minusDays(i.toLong())] = prev1Daily
                }
                for (i in 14 until 21) {
                    result[endOfWeek.minusDays(i.toLong())] = prev2Daily
                }
                for (i in 21 until 28) {
                    result[endOfWeek.minusDays(i.toLong())] = prev3Daily
                }
                return result
            }

            // Up scenario: last week +16.7% vs previous 3-week average
            run {
                val fixtures =
                    fixturesFor4Weeks(
                        lastWeekDaily = 7000,
                        prev1Daily = 6000,
                        prev2Daily = 6000,
                        prev3Daily = 6000,
                    )
                val stub = StubHealthConnectAdapter(stepsFixtures = fixtures)
                val calc = StepsTrendCalculator(stub)
                val summary = calc.computeWeeklySummary(endOfWeek)
                assertEquals(7000 * 7, summary.weeklyTotal)
                assertEquals(TrendArrow.UP, summary.trend)
            }

            // Down scenario: last week −18% vs previous 3-week average
            run {
                val fixtures =
                    fixturesFor4Weeks(
                        lastWeekDaily = 5800,
                        prev1Daily = 7000,
                        prev2Daily = 7000,
                        prev3Daily = 7000,
                    )
                val stub = StubHealthConnectAdapter(stepsFixtures = fixtures)
                val calc = StepsTrendCalculator(stub)
                val summary = calc.computeWeeklySummary(endOfWeek)
                assertEquals(5800 * 7, summary.weeklyTotal)
                assertEquals(TrendArrow.DOWN, summary.trend)
            }

            // Flat scenario: last week within ±5% of previous average
            run {
                val fixtures =
                    fixturesFor4Weeks(
                        lastWeekDaily = 5100, // +2% vs 5000 baseline
                        prev1Daily = 5000,
                        prev2Daily = 5000,
                        prev3Daily = 5000,
                    )
                val stub = StubHealthConnectAdapter(stepsFixtures = fixtures)
                val calc = StepsTrendCalculator(stub)
                val summary = calc.computeWeeklySummary(endOfWeek)
                assertEquals(5100 * 7, summary.weeklyTotal)
                assertEquals(TrendArrow.FLAT, summary.trend)
            }
        }
}
