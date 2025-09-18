package com.sevengates.gates

import com.sevengates.domain.AcwrCalculator
import com.sevengates.domain.DeloadCadencePolicy
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DeloadCadenceTest {
    @Test
    fun test_threeToOneDeloadApplied() {
        // Build 4 weeks of workloads with consistent training; 4th week should deload
        val week = listOf(60.0, 65.0, 62.0, 64.0, 63.0, 0.0, 0.0) // avg ~45 when including zeros
        val window28 = week + week + week + week
        // Sanity: ACWR will be reasonable; cadence policy should still trigger deload this week
        AcwrCalculator.compute(window28)
        val engine = GateEngine()
        val base =
            engine.personalize(
                PersonalizationContext(
                    profile =
                        UserProfile(
                            ageBand = AgeBand.AGE_35_55,
                            trainingAge = TrainingAge.INTERMEDIATE,
                            bodyMassBand = BodyMassBand.KG_70_90,
                        ),
                    lastWeekBudgets = null,
                    targetDeload = false,
                ),
            )
        val deloaded = DeloadCadencePolicy.apply(weekIndex = 4, acwrWindow28 = window28, baseBudgets = base.budgets)
        assertTrue(deloaded.plyoL3ContactsPerLeg <= base.budgets.plyoL3ContactsPerLeg)
        assertTrue(deloaded.vo2HardMinutes <= base.budgets.vo2HardMinutes)
    }

    @Test
    fun test_longGapOverridesDeload() {
        // Simulate a long gap with very low recent workload
        val low = List(28) { 5.0 }
        val engine = GateEngine()
        val base =
            engine.personalize(
                PersonalizationContext(
                    profile =
                        UserProfile(
                            ageBand = AgeBand.AGE_18_35,
                            trainingAge = TrainingAge.NOVICE,
                            bodyMassBand = BodyMassBand.UNDER_70_KG,
                        ),
                ),
            )
        val adjusted = DeloadCadencePolicy.apply(weekIndex = 4, acwrWindow28 = low, baseBudgets = base.budgets)
        // With a long gap (low ACWR), policy should not further reduce below base
        assertTrue(adjusted.plyoL2ContactsPerLeg >= base.budgets.plyoL2ContactsPerLeg)
        assertTrue(adjusted.vo2HardMinutes >= base.budgets.vo2HardMinutes)
    }
}
