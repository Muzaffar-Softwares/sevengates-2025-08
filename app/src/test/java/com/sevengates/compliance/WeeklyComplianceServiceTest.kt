package com.sevengates.compliance

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WeeklyComplianceServiceTest {
    @Test
    fun summaryAppearsWhenAtLeastOneSession() {
        val service = WeeklyComplianceService()
        val current =
            WeekData(
                sessionsCompleted = 1,
                kpis = WeekKpis(z2Minutes = 40, sitToStandReps = 15),
            )

        val result = service.summarize(current, prior = null)

        assertEquals("Completed 1 session this week", result.summary)
        assertEquals(listOf("Z2 baseline: 40 min", "STS baseline: 15 reps"), result.kpiNotes)
    }

    @Test
    fun kpiDeltasDeterministic() {
        val service = WeeklyComplianceService()
        val prior =
            WeekData(
                sessionsCompleted = 2,
                kpis = WeekKpis(z2Minutes = 60, sitToStandReps = 14),
            )
        val current =
            WeekData(
                sessionsCompleted = 3,
                kpis = WeekKpis(z2Minutes = 80, sitToStandReps = 16),
            )

        val result = service.summarize(current, prior)

        assertEquals("Completed 3 sessions this week", result.summary)
        assertEquals(listOf("Z2 +20 min vs last week", "STS +2 reps vs last test"), result.kpiNotes)
    }
}
