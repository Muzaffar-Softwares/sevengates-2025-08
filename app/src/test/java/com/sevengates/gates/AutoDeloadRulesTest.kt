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
        val ctxBase = PersonalizationContext(profile = profile)
        val base = engine.personalize(ctxBase)

        // Simulate sleep debt via targetDeload=true; later wire to logs/signals
        val withSleepDebt = engine.personalize(ctxBase.copy(targetDeload = true))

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
        // illness modeled via targetDeload until readiness repo is wired in
        val sick = engine.personalize(PersonalizationContext(profile = profile, targetDeload = true))
        assertTrue(sick.budgets.plyoL2ContactsPerLeg <= base.budgets.plyoL2ContactsPerLeg)
        assertTrue(sick.budgets.vo2HardMinutes <= base.budgets.vo2HardMinutes)
    }
}
