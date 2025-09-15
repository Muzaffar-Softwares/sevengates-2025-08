package com.sevengates.gates

import com.sevengates.domain.AcwrCalculator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class TendonHealthProgramTest {
    @Test
    fun `forbids stacking L4-L5 plyos with near-max sprints same day`() {
        val plan =
            DayPlan(
                hasL4orL5Plyos = true,
                nearMaxSprintMeters = 60,
            )
        val violations = TendonHealthProgram.validateDayPlan(plan)
        assertTrue(violations.contains("NO_STACK_L4_L5_MAXSPEED"))
    }

    @Test
    fun `enforces Sprint Bank caps by profile`() {
        // Worst-case cap (older, novice, heavier)
        val lowCapProfile =
            UserProfile(
                ageBand = AgeBand.AGE_55_PLUS,
                trainingAge = TrainingAge.NOVICE,
                bodyMassBand = BodyMassBand.OVER_90_KG,
            )
        val lowCap = TendonHealthProgram.computeSprintBankCap(lowCapProfile)
        assertEquals(45, lowCap)

        // Middle profile
        val midProfile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
            )
        val midCap = TendonHealthProgram.computeSprintBankCap(midProfile)
        assertEquals(120, midCap)

        // Best-case cap (younger, advanced, lighter) but hard-capped at 180m
        val highCapProfile =
            UserProfile(
                ageBand = AgeBand.AGE_18_35,
                trainingAge = TrainingAge.ADVANCED,
                bodyMassBand = BodyMassBand.UNDER_70_KG,
            )
        val highCap = TendonHealthProgram.computeSprintBankCap(highCapProfile)
        assertEquals(180, highCap)
    }

    @Test
    fun `sprint bank exceeding cap flags and trims next week prescription`() {
        val profile =
            UserProfile(
                ageBand = AgeBand.AGE_35_55,
                trainingAge = TrainingAge.INTERMEDIATE,
                bodyMassBand = BodyMassBand.KG_70_90,
            )
        val cap = TendonHealthProgram.computeSprintBankCap(profile)
        val planned = cap + 25
        val policy = TendonHealthProgram.evaluateSprintBank(profile, planned)
        assertTrue(policy.allowedMeters <= cap)
        assertTrue(policy.flags.contains("SPRINT_BANK_EXCEEDED"))
        assertTrue(policy.nextWeekTrimFraction >= 0.2)
    }

    @Test
    fun `acwr above 1_15 trims next week's impacts eccentrics by 30 percent`() {
        val daily = List(21) { 100.0 } + List(7) { 130.0 } // ratio ~1.3
        val ratio = AcwrCalculator.compute(daily)
        assertTrue(ratio > 1.15)

        val original =
            Budgets(
                plyoL2ContactsPerLeg = 200,
                plyoL3ContactsPerLeg = 80,
                plyoL4ContactsPerLeg = 40,
                plyoL5ContactsPerLeg = 25,
                maxSpeedMeters = 120,
                vo2HardMinutes = 15,
            )
        val trimmed = TendonHealthProgram.adjustBudgetsForAcwr(daily, original)

        // 30% trim with rounding to nearest 5
        assertEquals(200, trimmed.plyoL2ContactsPerLeg)
        assertEquals(55, trimmed.plyoL3ContactsPerLeg) // 80 * 0.70 = 56 -> 55
        assertEquals(30, trimmed.plyoL4ContactsPerLeg) // 40 * 0.70 = 28 -> 30
        assertEquals(20, trimmed.plyoL5ContactsPerLeg) // 25 * 0.70 = 17.5 -> 20
        // Sprint bank unchanged here
        assertEquals(120, trimmed.maxSpeedMeters)
    }

    @Test
    fun `reduced bone dose requires splitting plyo across at least 2 days`() {
        val budgets =
            Budgets(
                plyoL2ContactsPerLeg = 100,
                plyoL3ContactsPerLeg = 55,
                plyoL4ContactsPerLeg = 35,
                plyoL5ContactsPerLeg = 20,
                maxSpeedMeters = 100,
                vo2HardMinutes = 12,
            )
        val plan = TendonHealthProgram.planPlyoSplit(budgets, BoneDose.REDUCED)
        assertTrue(plan.requiresSplit)
        // Ensure split sums equal weekly and uses 2+ days with 5-contact granularity
        assertEquals(55, plan.perDayL3.sum())
        assertEquals(true, plan.perDayL3.size >= 2)
        assertEquals(35, plan.perDayL4.sum())
        assertEquals(20, plan.perDayL5.sum())
    }
}
