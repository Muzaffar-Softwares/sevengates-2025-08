package com.sevengates.gates

import com.sevengates.domain.AcwrCalculator

/**
 * Minimal GateEngine skeleton that evaluates a few deterministic gates and
 * returns the list of unlocked gate names.
 */
class GateEngine {
    private val tendonPlanner = TendonExposurePlanner()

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

    fun planTendonWeek(context: TendonExposureContext): TendonExposurePlan {
        return tendonPlanner.planWeek(context)
    }

    /**
     * Compute personalized weekly budgets and rule flags.
     * Splits the logic into helpers to keep complexity low and readable.
     */
    fun personalize(context: PersonalizationContext): PersonalizationResult {
        val flags = mutableSetOf<String>()
        val raw = computeBaseBudgets()

        val factor = computePersonalizationFactor(context.profile)
        raw.scaleBy(factor)

        applyAdaptiveReductions(raw, context, flags)
        applySafetyBias(raw, context.profile, flags)
        applyProgressionCaps(raw, context.lastWeekBudgets)

        val budgets = roundBudgets(raw)
        flags.add("NO_STACK_L4_L5_MAXSPEED")
        return PersonalizationResult(budgets = budgets, flags = flags)
    }

    private data class RawBudgets(
        var l2: Double,
        var l3: Double,
        var l4: Double,
        var l5: Double,
        var maxSpeed: Double,
        var vo2Min: Double,
    ) {
        fun scaleBy(factor: Double) {
            l2 *= factor
            l3 *= factor
            l4 *= factor
            l5 *= factor
            maxSpeed *= factor
            vo2Min *= factor
        }
    }

    private fun computeBaseBudgets(): RawBudgets {
        return RawBudgets(
            l2 = 200.0,
            l3 = 80.0,
            l4 = 40.0,
            l5 = 25.0,
            maxSpeed = 120.0,
            vo2Min = 15.0,
        )
    }

    private fun hasAnyInjury(injuryFlags: InjuryFlags): Boolean {
        return injuryFlags.knee || injuryFlags.achilles || injuryFlags.hamstring || injuryFlags.back
    }

    private fun computePersonalizationFactor(profile: UserProfile): Double {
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
        val injuryFactor = if (hasAnyInjury(profile.injuryFlags)) 0.7 else 1.0
        return trainingAgeFactor * ageFactor * massFactor * injuryFactor
    }

    private fun applyAdaptiveReductions(
        raw: RawBudgets,
        context: PersonalizationContext,
        flags: MutableSet<String>,
    ) {
        val profile = context.profile
        if (profile.injuryFlags.painNow > 3 || profile.injuryFlags.pain48h > 2) {
            flags.add("PLYO_STEP_DOWN")
            raw.l3 *= 0.7
            raw.l4 *= 0.7
            raw.l5 *= 0.7
        }
        context.pogoQualityDropPercent?.let { drop ->
            if (drop > 10.0) {
                raw.l3 *= 0.7
                raw.l4 *= 0.7
                raw.l5 *= 0.7
            }
        }
        if (context.targetDeload) {
            raw.l2 *= 0.7
            raw.l3 *= 0.7
            raw.l4 *= 0.7
            raw.l5 *= 0.7
            raw.vo2Min *= 0.7
        }
    }

    /**
     * Apply safety biasing for menopause/50+ profiles by reducing high-impact plyo caps
     * and signaling bone-dose priority.
     */
    private fun applySafetyBias(
        raw: RawBudgets,
        profile: UserProfile,
        flags: MutableSet<String>,
    ) {
        if (!profile.menopauseOr50Plus) return

        // Reduce higher-impact plyo levels modestly prior to rounding.
        raw.l4 *= 0.8
        raw.l5 *= 0.8
        flags.add("BONE_DOSE_PRIORITY")
    }

    private fun applyProgressionCaps(
        raw: RawBudgets,
        last: Budgets?,
    ) {
        last?.let { prev ->
            raw.l2 = minOf(raw.l2, prev.plyoL2ContactsPerLeg * 1.15)
            raw.l3 = minOf(raw.l3, prev.plyoL3ContactsPerLeg * 1.15)
            raw.l4 = minOf(raw.l4, prev.plyoL4ContactsPerLeg * 1.15)
            raw.l5 = minOf(raw.l5, prev.plyoL5ContactsPerLeg * 1.15)
            raw.maxSpeed = minOf(raw.maxSpeed, prev.maxSpeedMeters * 1.15)
            raw.vo2Min = minOf(raw.vo2Min, prev.vo2HardMinutes * 1.15)
        }
    }

    private fun roundBudgets(raw: RawBudgets): Budgets {
        val roundedL2 = PersonalizationMath.roundToNearest5(raw.l2)
        val roundedL3 = PersonalizationMath.roundToNearest5(raw.l3)
        val roundedL4 = PersonalizationMath.roundToNearest5(raw.l4)
        val roundedL5 = PersonalizationMath.roundToNearest5(raw.l5)
        val roundedMaxSpeed =
            PersonalizationMath.roundToNearest5(raw.maxSpeed)
                .coerceAtMost(180)
        val roundedVo2 =
            PersonalizationMath.roundToNearest5(raw.vo2Min)
                .coerceIn(10, 25)
        return Budgets(
            plyoL2ContactsPerLeg = roundedL2,
            plyoL3ContactsPerLeg = roundedL3,
            plyoL4ContactsPerLeg = roundedL4,
            plyoL5ContactsPerLeg = roundedL5,
            maxSpeedMeters = roundedMaxSpeed,
            vo2HardMinutes = roundedVo2,
        )
    }
}
