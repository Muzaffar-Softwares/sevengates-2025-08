package com.sevengates.coach

import com.sevengates.compliance.WeekData

class WeeklyCoachNoteService {
    fun coachNote(
        current: WeekData,
        prior: WeekData?,
    ): String {
        return if (prior == null) {
            "Coach note: Baseline set - Z2 ${current.kpis.z2Minutes} min, STS ${current.kpis.sitToStandReps} reps"
        } else {
            val z2Delta = current.kpis.z2Minutes - prior.kpis.z2Minutes
            val stsDelta = current.kpis.sitToStandReps - prior.kpis.sitToStandReps
            val z2 = formatDelta("Z2", z2Delta, "min")
            val sts = formatDelta("STS", stsDelta, "reps")
            "Coach note: $z2; $sts - keep it up"
        }
    }

    private fun formatDelta(
        label: String,
        delta: Int,
        unit: String,
    ): String {
        val sign = if (delta >= 0) "+" else "-"
        val magnitude = kotlin.math.abs(delta)
        return "$label $sign$magnitude $unit"
    }
}
