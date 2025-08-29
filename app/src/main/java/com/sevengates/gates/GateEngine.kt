package com.sevengates.gates

import com.sevengates.domain.AcwrCalculator

/**
 * Minimal GateEngine skeleton that evaluates a few deterministic gates and
 * returns the list of unlocked gate names.
 */
class GateEngine {
    fun evaluate(acwrWindow28: List<Double>): List<String> {
        val ratio = AcwrCalculator.compute(acwrWindow28)
        val unlocked = mutableListOf<String>()
        val averageWorkload = if (acwrWindow28.isNotEmpty()) acwrWindow28.average() else 0.0
        // Very simple rule: if ACWR <= 1.5, VO2 gate is unlocked
        if (ratio > 0.0 && ratio <= 1.5) {
            unlocked.add("VO2")
        }
        // If ACWR < 0.8 OR absolute workload is low, recommend Hypertrophy
        if (ratio in 0.0000001..0.8 || averageWorkload < 60.0) {
            unlocked.add("Hypertrophy")
        }
        return unlocked
    }
}
