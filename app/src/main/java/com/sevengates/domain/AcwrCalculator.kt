package com.sevengates.domain

/**
 * Computes ACWR (Acute:Chronic Workload Ratio).
 * acute: average of last 7 days, chronic: average of last 28 days.
 * Returns Double ratio or 0.0 if inputs invalid.
 */
object AcwrCalculator {
    fun compute(dailyWorkloadLast28: List<Double>): Double {
        if (dailyWorkloadLast28.size != 28) return 0.0
        if (dailyWorkloadLast28.any { it < 0.0 || it.isNaN() }) return 0.0

        val acute = dailyWorkloadLast28.takeLast(7).average()
        val chronic = dailyWorkloadLast28.average()
        if (chronic == 0.0) return 0.0
        return acute / chronic
    }
}
