package com.sevengates.gates

/**
 * Tendon Health Program domain helpers. Implemented via strict TDD.
 */

data class DayPlan(
    val hasL4orL5Plyos: Boolean,
    val nearMaxSprintMeters: Int,
)

enum class BoneDose { NORMAL, REDUCED }

data class PlyoSplitPlan(
    val requiresSplit: Boolean,
    val perDayL3: List<Int>,
    val perDayL4: List<Int>,
    val perDayL5: List<Int>,
)

object TendonHealthProgram {
    data class SprintBankPolicy(
        val allowedMeters: Int,
        val nextWeekTrimFraction: Double,
        val flags: Set<String>,
    )

    /**
     * Return rule violation flags for the provided day plan.
     */
    fun validateDayPlan(plan: DayPlan): Set<String> {
        val violations = mutableSetOf<String>()
        // Forbid stacking L4/L5 plyos with any near-max sprint work on the same day.
        if (plan.hasL4orL5Plyos && plan.nearMaxSprintMeters > 0) {
            violations.add("NO_STACK_L4_L5_MAXSPEED")
        }
        return violations
    }

    /**
     * Compute the weekly Sprint Bank cap (in meters at near-max speed) by profile.
     */
    fun computeSprintBankCap(profile: UserProfile): Int {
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
        val bodyMassFactor =
            when (profile.bodyMassBand) {
                BodyMassBand.UNDER_70_KG -> 1.1
                BodyMassBand.KG_70_90 -> 1.0
                BodyMassBand.OVER_90_KG -> 0.8
            }

        val baseMeters = 120.0
        val scaled = baseMeters * trainingAgeFactor * ageFactor * bodyMassFactor
        val rounded = PersonalizationMath.roundToNearest5(scaled)
        // Hard-cap upper bound at 180 meters
        return rounded.coerceAtMost(180)
    }

    /** Evaluate planned near-max sprint meters against profile cap. */
    fun evaluateSprintBank(
        profile: UserProfile,
        plannedMeters: Int,
    ): SprintBankPolicy {
        val cap = computeSprintBankCap(profile)
        if (plannedMeters <= cap) {
            return SprintBankPolicy(
                allowedMeters = plannedMeters,
                nextWeekTrimFraction = 0.0,
                flags = emptySet(),
            )
        }
        val flags = setOf("SPRINT_BANK_EXCEEDED")
        // Trim at least 20% next week when exceeded; scale with overage up to 40%
        val overFraction = ((plannedMeters - cap).toDouble() / cap).coerceAtLeast(0.0)
        val trim = (0.2 + overFraction).coerceIn(0.2, 0.4)
        return SprintBankPolicy(
            allowedMeters = cap,
            nextWeekTrimFraction = trim,
            flags = flags,
        )
    }

    /**
     * Trim next week's impact/eccentric budgets if ACWR exceeds threshold.
     */
    fun adjustBudgetsForAcwr(
        dailyWorkloadLast28: List<Double>,
        original: Budgets,
    ): Budgets {
        val ratio = com.sevengates.domain.AcwrCalculator.compute(dailyWorkloadLast28)
        if (ratio <= 1.15) return original

        val trimmedL3 = PersonalizationMath.roundToNearest5(original.plyoL3ContactsPerLeg * 0.70)
        val trimmedL4 = PersonalizationMath.roundToNearest5(original.plyoL4ContactsPerLeg * 0.70)
        val trimmedL5 = PersonalizationMath.roundToNearest5(original.plyoL5ContactsPerLeg * 0.70)

        return Budgets(
            plyoL2ContactsPerLeg = original.plyoL2ContactsPerLeg,
            plyoL3ContactsPerLeg = trimmedL3,
            plyoL4ContactsPerLeg = trimmedL4,
            plyoL5ContactsPerLeg = trimmedL5,
            maxSpeedMeters = original.maxSpeedMeters,
            vo2HardMinutes = original.vo2HardMinutes,
        )
    }

    /**
     * Plan plyometric contact split across days based on bone dose capacity.
     */
    fun planPlyoSplit(
        budgets: Budgets,
        boneDose: BoneDose,
    ): PlyoSplitPlan {
        if (boneDose == BoneDose.NORMAL) {
            return PlyoSplitPlan(
                requiresSplit = false,
                perDayL3 = listOf(budgets.plyoL3ContactsPerLeg),
                perDayL4 = listOf(budgets.plyoL4ContactsPerLeg),
                perDayL5 = listOf(budgets.plyoL5ContactsPerLeg),
            )
        }

        // REDUCED capacity: split across at least 2 days, 5-contact granularity
        fun splitIntoTwoDays(total: Int): List<Int> {
            if (total <= 0) return listOf(0, 0)
            val halfRounded = PersonalizationMath.roundToNearest5(total / 2.0)
            val firstDay = halfRounded.coerceAtMost(total)
            val secondDay = (total - firstDay).coerceAtLeast(0)
            return listOf(firstDay, secondDay)
        }

        val l3Split = splitIntoTwoDays(budgets.plyoL3ContactsPerLeg)
        val l4Split = splitIntoTwoDays(budgets.plyoL4ContactsPerLeg)
        val l5Split = splitIntoTwoDays(budgets.plyoL5ContactsPerLeg)

        return PlyoSplitPlan(
            requiresSplit = true,
            perDayL3 = l3Split,
            perDayL4 = l4Split,
            perDayL5 = l5Split,
        )
    }
}
