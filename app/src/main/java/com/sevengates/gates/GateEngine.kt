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
        // Unlock VO2 only when ratio is moderate AND absolute workload is adequate
        val isWorkloadAdequate = averageWorkload >= 60.0
        if (ratio > 0.0 && ratio <= 1.5 && isWorkloadAdequate) {
            unlocked.add("VO2")
        }
        // If ACWR < 0.8 OR absolute workload is low, recommend Hypertrophy
        if (ratio in 0.0000001..0.8 || averageWorkload < 60.0) {
            unlocked.add("Hypertrophy")
        }
        return unlocked
    }

    /**
     * Compute personalized weekly budgets and rule flags using base values,
     * multiplicative factors, adaptive reductions, and safety caps.
     */
    fun personalize(context: PersonalizationContext): PersonalizationResult {
        val profile = context.profile

        // Base values (intermediate, 35–55, 70–90 kg)
        var l2 = 200.0
        var l3 = 80.0
        var l4 = 40.0
        var l5 = 25.0
        var maxSpeed = 120.0 // meters
        var vo2Min = 15.0 // minutes hard

        // Multipliers
        val trainingAgeFactor =
            when (profile.trainingAge) {
                TrainingAge.NOVICE -> 0.7
                TrainingAge.INTERMEDIATE -> 1.0
                TrainingAge.ADVANCED -> 1.2
            }
        val ageFactor =
            when (profile.ageBand) {
                AgeBand.AGE_18_35 -> 1.2
                AgeBand.AGE_35_55 -> 1.0
                AgeBand.AGE_55_PLUS -> 0.7
            }
        val massFactor =
            when (profile.bodyMassBand) {
                BodyMassBand.UNDER_70_KG -> 1.1
                BodyMassBand.KG_70_90 -> 1.0
                BodyMassBand.OVER_90_KG -> 0.8
            }

        val injuryFactor =
            if (
                profile.injuryFlags.knee ||
                profile.injuryFlags.achilles ||
                profile.injuryFlags.hamstring ||
                profile.injuryFlags.back
            ) {
                0.7
            } else {
                1.0
            }

        val factor = trainingAgeFactor * ageFactor * massFactor * injuryFactor

        l2 *= factor
        l3 *= factor
        l4 *= factor
        l5 *= factor
        maxSpeed *= factor
        vo2Min *= factor

        // Adaptive reductions
        val flags = mutableSetOf<String>()
        if (profile.injuryFlags.painNow > 3 || profile.injuryFlags.pain48h > 2) {
            flags.add("PLYO_STEP_DOWN")
            l3 *= 0.7
            l4 *= 0.7
            l5 *= 0.7
        }
        context.pogoQualityDropPercent?.let { drop ->
            if (drop > 10.0) {
                l3 *= 0.7
                l4 *= 0.7
                l5 *= 0.7
            }
        }
        if (context.targetDeload) {
            l2 *= 0.7
            l3 *= 0.7
            l4 *= 0.7
            l5 *= 0.7
            vo2Min *= 0.7
        }

        // Weekly progression caps vs last week (+15%)
        context.lastWeekBudgets?.let { last ->
            l2 = minOf(l2, last.plyoL2ContactsPerLeg * 1.15)
            l3 = minOf(l3, last.plyoL3ContactsPerLeg * 1.15)
            l4 = minOf(l4, last.plyoL4ContactsPerLeg * 1.15)
            l5 = minOf(l5, last.plyoL5ContactsPerLeg * 1.15)
            maxSpeed = minOf(maxSpeed, last.maxSpeedMeters * 1.15)
            vo2Min = minOf(vo2Min, last.vo2HardMinutes * 1.15)
        }

        // Hard caps and rounding
        val roundedL2 = PersonalizationMath.roundToNearest5(l2)
        val roundedL3 = PersonalizationMath.roundToNearest5(l3)
        val roundedL4 = PersonalizationMath.roundToNearest5(l4)
        val roundedL5 = PersonalizationMath.roundToNearest5(l5)
        val roundedMaxSpeed =
            PersonalizationMath.roundToNearest5(maxSpeed)
                .coerceAtMost(180)
        val roundedVo2 =
            PersonalizationMath.roundToNearest5(vo2Min)
                .coerceIn(10, 25)

        // Always include safety rule flag about stacking
        flags.add("NO_STACK_L4_L5_MAXSPEED")

        val budgets =
            Budgets(
                plyoL2ContactsPerLeg = roundedL2,
                plyoL3ContactsPerLeg = roundedL3,
                plyoL4ContactsPerLeg = roundedL4,
                plyoL5ContactsPerLeg = roundedL5,
                maxSpeedMeters = roundedMaxSpeed,
                vo2HardMinutes = roundedVo2,
            )

        return PersonalizationResult(
            budgets = budgets,
            flags = flags,
        )
    }
}
