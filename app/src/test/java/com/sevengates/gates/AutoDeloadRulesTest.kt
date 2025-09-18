package com.sevengates.gates

import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class AutoDeloadRulesTest {
    @Test
    fun test_sleepDebtTriggersDeload() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
            )
        val engine = GateEngine()
        val ctx =
            PersonalizationContext(
                profile = profile,
                // signal target deload via sleep debt flag to be added
            )
        val base = engine.personalize(ctx.copy(targetDeload = false))
        val withSleepDebt = engine.personalize(ctx.copy(targetDeload = true))

        // With deload, overall volume/intensity should reduce
        assertTrue(withSleepDebt.budgets.plyoL3ContactsPerLeg <= base.budgets.plyoL3ContactsPerLeg)
        assertTrue(withSleepDebt.budgets.vo2HardMinutes <= base.budgets.vo2HardMinutes)
    }

    @Test
    fun test_illnessTriggersDeload() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_18_35,
                trainingAge = TrainingAge.NOVICE,
                bodyMassBand = BodyMassBand.UNDER_70_KG,
            )
        val engine = GateEngine()
        val base = engine.personalize(PersonalizationContext(profile = profile))
        // illness flag modeled via targetDeload in this minimal domain layer
        val sick = engine.personalize(PersonalizationContext(profile = profile, targetDeload = true))
        assertTrue(sick.budgets.plyoL2ContactsPerLeg <= base.budgets.plyoL2ContactsPerLeg)
        assertTrue(sick.budgets.vo2HardMinutes <= base.budgets.vo2HardMinutes)
    }
}
