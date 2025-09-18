package com.sevengates.domain

import com.sevengates.gates.Budgets
import com.sevengates.gates.PersonalizationMath

/**
 * Derives week-level modifiers based on a 3:1 deload cadence, integrated with ACWR.
 */
object DeloadCadencePolicy {
    fun apply(
        weekIndex: Int,
        acwrWindow28: List<Double>,
        baseBudgets: Budgets,
    ): Budgets {
        val ratio = AcwrCalculator.compute(acwrWindow28)
        // Detect long training gaps either by low ACWR or very low absolute workload
        val hasValid = acwrWindow28.size == 28 && acwrWindow28.none { it < 0.0 || it.isNaN() }
        val chronicAvg = if (hasValid) acwrWindow28.average() else 0.0
        val isLongGap = (ratio in 0.0000001..0.6) || chronicAvg < 20.0
        val isDeloadWeek = (weekIndex % 4 == 0)
        if (!isDeloadWeek || isLongGap) return baseBudgets

        // Reduce key intensities by ~20% on deload week
        val l3 = PersonalizationMath.roundToNearest5(baseBudgets.plyoL3ContactsPerLeg * 0.8)
        val l4 = PersonalizationMath.roundToNearest5(baseBudgets.plyoL4ContactsPerLeg * 0.8)
        val l5 = PersonalizationMath.roundToNearest5(baseBudgets.plyoL5ContactsPerLeg * 0.8)
        val vo2 = PersonalizationMath.roundToNearest5(baseBudgets.vo2HardMinutes * 0.8)
        return Budgets(
            plyoL2ContactsPerLeg = baseBudgets.plyoL2ContactsPerLeg,
            plyoL3ContactsPerLeg = l3,
            plyoL4ContactsPerLeg = l4,
            plyoL5ContactsPerLeg = l5,
            maxSpeedMeters = baseBudgets.maxSpeedMeters,
            vo2HardMinutes = vo2,
        )
    }
}
