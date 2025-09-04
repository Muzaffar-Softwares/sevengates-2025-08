package com.sevengates.gates

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class PersonalizationRulesTest {
    @Test
    fun `computes budgets with multipliers and rounding`() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_18_35,
                trainingAge = TrainingAge.ADVANCED,
                bodyMassBand = BodyMassBand.UNDER_70_KG,
                injuryFlags = InjuryFlags(),
            )
        val ctx =
            PersonalizationContext(
                profile = profile,
            )

        val result = GateEngine().personalize(ctx)

        // Base L3 is 80; multipliers 1.2 * 1.2 * 1.1 ~= 1.584 → ~127 → 125 after rounding
        assertEquals(125, result.budgets.plyoL3ContactsPerLeg)
        // Max speed base 120m, multiplied and hard-capped at 180m
        assertEquals(180, result.budgets.maxSpeedMeters)
    }

    @Test
    fun `injury and older heavy novices reduce budgets and set step-down flag`() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_55_PLUS,
                trainingAge = TrainingAge.NOVICE,
                bodyMassBand = BodyMassBand.OVER_90_KG,
                injuryFlags = InjuryFlags(achilles = true, painNow = 4, pain48h = 3),
            )
        val ctx = PersonalizationContext(profile = profile)

        val result = GateEngine().personalize(ctx)

        // Expect strong reduction from multipliers and injury modifier
        assertTrue(result.budgets.plyoL3ContactsPerLeg <= 30)
        assertTrue("PLYO_STEP_DOWN" in result.flags)
    }

    @Test
    fun `pogo quality drop reduces L3+ by 30 percent and rounds`() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
                injuryFlags = InjuryFlags(),
            )
        val ctx =
            PersonalizationContext(
                profile = profile,
                pogoQualityDropPercent = 12.0,
            )

        val result = GateEngine().personalize(ctx)

        // Base L3 is 80 -> reduced by 30% -> 56 -> 55 after rounding
        assertEquals(55, result.budgets.plyoL3ContactsPerLeg)
    }

    @Test
    fun `weekly progression is capped at plus 15 percent vs last week`() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.ADVANCED,
                bodyMassBand = BodyMassBand.KG_70_90,
                injuryFlags = InjuryFlags(),
            )
        val lastWeek =
            Budgets(
                plyoL2ContactsPerLeg = 200,
                plyoL3ContactsPerLeg = 80,
                plyoL4ContactsPerLeg = 40,
                plyoL5ContactsPerLeg = 25,
                maxSpeedMeters = 120,
                vo2HardMinutes = 15,
            )
        val ctx =
            PersonalizationContext(
                profile = profile,
                lastWeekBudgets = lastWeek,
                targetDeload = false,
            )

        val result = GateEngine().personalize(ctx)

        // Advanced multiplier would push above cap; engine must cap at 80 * 1.15 = 92 -> 90.
        // The engine must cap at 80 * 1.15 = 92 -> 90 after rounding.
        // We assert capped value equals 90.
        assertEquals(90, result.budgets.plyoL3ContactsPerLeg)
    }

    @Test
    fun `no stacking L4-L5 plyos with max speed is flagged`() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
                injuryFlags = InjuryFlags(),
            )
        val ctx = PersonalizationContext(profile = profile)
        val result = GateEngine().personalize(ctx)
        assertTrue("NO_STACK_L4_L5_MAXSPEED" in result.flags)
    }
}
