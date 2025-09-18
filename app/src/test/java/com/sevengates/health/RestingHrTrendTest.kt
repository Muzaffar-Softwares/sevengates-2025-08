package com.sevengates.health

import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.LocalDate

class RestingHrTrendTest {
    @Test
    fun test_movingAverageAndFlags() =
        runBlocking {
            val end = LocalDate.of(2025, 2, 1)

            // 4 weeks of daily RHR fixtures
            fun week(
                ofsWeeks: Int,
                bpm: Int,
            ): Map<LocalDate, Int> =
                (0 until 7)
                    .associate { i -> end.minusDays((ofsWeeks * 7 + i).toLong()) to bpm }

            val fixtures =
                buildMap<LocalDate, Int> {
                    putAll(week(0, 50)) // most recent week (lower is better)
                    putAll(week(1, 55))
                    putAll(week(2, 55))
                    putAll(week(3, 55))
                }
            val stub = StubHealthConnectAdapter(rhrFixtures = fixtures)
            val calc = RestingHrTrendCalculator(stub)
            val summary = calc.compute(end)

            // Weekly RHR 7-day moving average
            assertEquals(50.0, summary.recentAvgBpm)
            assertEquals(55.0, summary.baselineAvgBpm)

            // Improvement of ~9.1% → should be WIN
            assertTrue(summary.win)
            // No flag when improving
            assertTrue(!summary.flag)
        }
}
