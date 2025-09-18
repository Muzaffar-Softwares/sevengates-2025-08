package com.sevengates.coach

import com.sevengates.compliance.WeekData
import com.sevengates.compliance.WeekKpis
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WeeklyCoachNoteServiceTest {
    @Test
    fun baselineNoteWhenNoPrior() {
        val service = WeeklyCoachNoteService()
        val current =
            WeekData(
                sessionsCompleted = 1,
                kpis = WeekKpis(z2Minutes = 40, sitToStandReps = 15),
            )

        val note = service.coachNote(current, prior = null)

        assertEquals(
            "Coach note: Baseline set - Z2 40 min, STS 15 reps",
            note,
        )
    }

    @Test
    fun deltasShapeCopy() {
        val service = WeeklyCoachNoteService()
        val prior = WeekData(sessionsCompleted = 2, kpis = WeekKpis(z2Minutes = 60, sitToStandReps = 14))
        val current = WeekData(sessionsCompleted = 3, kpis = WeekKpis(z2Minutes = 80, sitToStandReps = 16))

        val note = service.coachNote(current, prior)

        assertEquals(
            "Coach note: Z2 +20 min; STS +2 reps - keep it up",
            note,
        )
    }
}
