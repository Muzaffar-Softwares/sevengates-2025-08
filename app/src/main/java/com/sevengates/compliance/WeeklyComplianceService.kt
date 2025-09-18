package com.sevengates.compliance

/**
 * Deterministic weekly compliance summary with simple KPI deltas.
 * KPI proxies kept simple for tests (Z2 minutes; sit-to-stand reps).
 */
data class WeekKpis(
    val z2Minutes: Int,
    val sitToStandReps: Int,
)

data class WeekData(
    val sessionsCompleted: Int,
    val kpis: WeekKpis,
)

data class WeeklySummary(
    val summary: String,
    val kpiNotes: List<String>,
)

class WeeklyComplianceService {
    fun summarize(
        current: WeekData,
        prior: WeekData?,
    ): WeeklySummary {
        val noun = if (current.sessionsCompleted == 1) "session" else "sessions"
        val summary = "Completed ${current.sessionsCompleted} $noun this week"
        val notes =
            if (prior == null) {
                listOf(
                    "Z2 baseline: ${current.kpis.z2Minutes} min",
                    "STS baseline: ${current.kpis.sitToStandReps} reps",
                )
            } else {
                val z2Delta = current.kpis.z2Minutes - prior.kpis.z2Minutes
                val stsDelta = current.kpis.sitToStandReps - prior.kpis.sitToStandReps
                listOf(
                    formatDelta("Z2", z2Delta, "min", "last week"),
                    formatDelta("STS", stsDelta, "reps", "last test"),
                )
            }
        return WeeklySummary(summary = summary, kpiNotes = notes)
    }

    private fun formatDelta(
        label: String,
        delta: Int,
        unit: String,
        comparator: String,
    ): String {
        val sign = if (delta >= 0) "+" else "-"
        val magnitude = kotlin.math.abs(delta)
        return "$label $sign$magnitude $unit vs $comparator"
    }
}
