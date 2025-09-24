package com.sevengates.gates

/** Lightweight enums and data models for personalization rules. */

enum class AgeBand { AGE_18_35, AGE_35_55, AGE_55_PLUS }

enum class TrainingAge { NOVICE, INTERMEDIATE, ADVANCED }

enum class BodyMassBand { UNDER_70_KG, KG_70_90, OVER_90_KG }

data class InjuryFlags(
    val knee: Boolean = false,
    val achilles: Boolean = false,
    val hamstring: Boolean = false,
    val back: Boolean = false,
    val painNow: Int = 0,
    val pain48h: Int = 0,
)

data class UserProfile(
    val ageBand: AgeBand,
    val trainingAge: TrainingAge,
    val bodyMassBand: BodyMassBand,
    val injuryFlags: InjuryFlags = InjuryFlags(),
    /**
     * Safety biasing flag for menopause or age 50+ profiles.
     * When enabled, downstream planners should emphasize bone/tendon safety.
     */
    val menopauseOr50Plus: Boolean = false,
    /**
     * Signals the athlete is returning from a long layoff; tendon ramps should bias safety.
     */
    val returningFromLayoff: Boolean = false,
)

/** Weekly budgets for key training stressors. All values rounded to nearest 5 where applicable. */
data class Budgets(
    val plyoL2ContactsPerLeg: Int,
    val plyoL3ContactsPerLeg: Int,
    val plyoL4ContactsPerLeg: Int,
    val plyoL5ContactsPerLeg: Int,
    val maxSpeedMeters: Int,
    val vo2HardMinutes: Int,
)

data class PersonalizationContext(
    val profile: UserProfile,
    val lastWeekBudgets: Budgets? = null,
    val pogoQualityDropPercent: Double? = null,
    val targetDeload: Boolean = false,
)

data class PersonalizationResult(
    val budgets: Budgets,
    val flags: Set<String>,
)

internal object PersonalizationMath {
    fun roundToNearest5(value: Double): Int {
        return (kotlin.math.round(value / 5.0) * 5.0).toInt()
    }

    fun clampMinMax(
        value: Int,
        min: Int,
        max: Int,
    ): Int {
        return value.coerceAtLeast(min).coerceAtMost(max)
    }
}
