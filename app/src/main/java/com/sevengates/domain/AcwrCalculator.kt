package com.sevengates.domain

/**
 * Computes ACWR (Acute:Chronic Workload Ratio).
 * acute: average of last 7 days, chronic: average of last 28 days.
 * Returns Double ratio or 0.0 if inputs invalid.
 */
object AcwrCalculator {
    fun compute(dailyWorkloadLast28: List<Double>): Double {
        val hasInvalidSize = dailyWorkloadLast28.size != 28
        val hasInvalidValues = dailyWorkloadLast28.any { it < 0.0 || it.isNaN() }
        val chronic = if (!hasInvalidSize && !hasInvalidValues) dailyWorkloadLast28.average() else 0.0

        if (hasInvalidSize || hasInvalidValues || chronic == 0.0) return 0.0

        val acute = dailyWorkloadLast28.takeLast(7).average()
        return acute / chronic
    }
}
