package com.sevengates.recommendation

import com.sevengates.gates.AgeBand
import com.sevengates.gates.BodyMassBand
import com.sevengates.gates.GateEngine
import com.sevengates.gates.InjuryFlags
import com.sevengates.gates.PersonalizationContext
import com.sevengates.gates.TrainingAge
import com.sevengates.gates.UserMode
import com.sevengates.gates.UserProfile

/** Input context for a recommendation request. */
data class RecommendationContext(
    val acwrWindow28: List<Double>,
)

/** Session kinds the recommender can output deterministically. */
enum class RecSessionKind {
    STRENGTH,
    HYPERTROPHY,
    VO2,
}

/** Deterministic recommendation result with gates and an exercise template. */
data class Recommendation(
    val kind: RecSessionKind,
    val gates: List<String>,
    val exercises: List<String>,
    val budgets: com.sevengates.gates.Budgets? = null,
    val safetyFlags: Set<String> = emptySet(),
)

/** Provider for current user profile used in personalization. */
interface UserProfileProvider {
    fun currentProfile(): UserProfile
}

/** Simple equipment configuration. */
data class EquipmentConfig(
    val hasBarbell: Boolean = true,
    val hasDumbbells: Boolean = true,
    val hasPulldownOrPullup: Boolean = true,
) {
    companion object {
        fun noEquipment(): EquipmentConfig =
            EquipmentConfig(
                hasBarbell = false,
                hasDumbbells = false,
                hasPulldownOrPullup = false,
            )
    }
}

/**
 * Deterministic RecommendationService.
 * Uses GateEngine-only signals and fixed templates for reproducibility.
 */
class RecommendationService(
    private val gateEngine: GateEngine = GateEngine(),
    private val profileProvider: UserProfileProvider? = null,
    private val noGear: Boolean = false,
) {
    // --- Athlete-only vs Base substitutions (deterministic) --- //
    fun speedBlocksFor(mode: com.sevengates.gates.UserMode): List<String> {
        return when (mode) {
            com.sevengates.gates.UserMode.LONGEVITY_BASE ->
                listOf(
                    "Ankling drills 3x20m",
                    "Wall drills isometric A-pose 3x20s",
                )
            com.sevengates.gates.UserMode.ATHLETE ->
                listOf(
                    "Max Speed strides 4x30m",
                    "Speed Endurance 3x150m @ 90%",
                )
        }
    }

    fun suggest(
        context: RecommendationContext,
        equipment: EquipmentConfig = EquipmentConfig(),
    ): Recommendation {
        val unlocked = gateEngine.evaluate(context.acwrWindow28)
        val gates = buildGateFlags(unlocked, context)

        // Obtain a profile via provider when available; otherwise fallback to cold-start defaults
        val profile =
            profileProvider?.currentProfile()
                ?: UserProfile(
                    ageBand = AgeBand.AGE_35_55,
                    trainingAge = TrainingAge.INTERMEDIATE,
                    bodyMassBand = BodyMassBand.KG_70_90,
                    injuryFlags = InjuryFlags(),
                )

        val personalization =
            gateEngine.personalize(
                PersonalizationContext(profile = profile),
            )

        return if ("VO2" in unlocked) {
            Recommendation(
                kind = RecSessionKind.VO2,
                gates = gates,
                exercises = Templates.vo2Template,
                budgets = personalization.budgets,
                safetyFlags = personalization.flags,
            )
        } else if ("Hypertrophy" in unlocked) {
            Recommendation(
                kind = RecSessionKind.HYPERTROPHY,
                gates = gates + "VO2_LOCKED",
                exercises = mapByEquipment(Templates.hypertrophyTemplate, equipment),
                budgets = personalization.budgets,
                safetyFlags = personalization.flags,
            )
        } else {
            Recommendation(
                kind = RecSessionKind.STRENGTH,
                gates = gates,
                exercises = mapByEquipment(Templates.strengthTemplate, equipment),
                budgets = personalization.budgets,
                safetyFlags = personalization.flags,
            )
        }
    }

    private fun mapByEquipment(
        template: List<String>,
        equipment: EquipmentConfig,
    ): List<String> {
        if (equipment.hasBarbell && equipment.hasDumbbells && equipment.hasPulldownOrPullup) return template
        return template
            .map { line ->
                when {
                    !equipment.hasBarbell && line.contains("Squat", ignoreCase = true) -> "Air Squat 4x20"
                    !equipment.hasDumbbells && line.contains("Press", ignoreCase = true) -> "Push-up 4xAMRAP"
                    !equipment.hasPulldownOrPullup && line.contains("Pulldown", ignoreCase = true) ->
                        "Bodyweight Row 4x12"
                    else -> line
                }
            }
            .map { line ->
                // Ensure at least one bodyweight core finisher exists without gear
                if (!equipment.hasDumbbells && line.contains("Plank", ignoreCase = true)) {
                    "Plank 3x60s"
                } else {
                    line
                }
            }
    }

    private fun buildGateFlags(
        unlocked: List<String>,
        context: RecommendationContext,
    ): List<String> {
        val flags = mutableListOf<String>()
        if ("VO2" !in unlocked) {
            flags.add("VO2_LOCKED")
        }
        if ("Hypertrophy" in unlocked) {
            flags.add("HYPERTROPHY_SUGGESTED")
        }
        // Deterministic flag derived from context to use parameter meaningfully
        if (context.acwrWindow28.size == 28) {
            flags.add("ACWR_WINDOW_28")
        }
        return flags
    }

    // --- No‑Gear weekly plan (deterministic) --- //
    data class Z2Plan(val minutesPerSession: Int)

    data class VO2Plan(val hardMinutesPerWeek: Int)

    data class StrengthPlan(val modalities: Set<String>)

    data class PlyoPlan(val levelBias: Set<String>)

    data class SafetyCaps(val respected: Boolean)

    data class WeeklyPlan(
        val z2: Z2Plan,
        val vo2: VO2Plan,
        val strength: StrengthPlan,
        val plyo: PlyoPlan,
        val safetyCaps: SafetyCaps,
    )

    @Suppress("UnusedParameter")
    fun recommendWeek(
        profile: UserProfile,
        mode: UserMode = UserMode.LONGEVITY_BASE,
    ): WeeklyPlan {
        // The profile argument is reserved for future tuning (age/training-age caps)
        // and intentionally unused in the initial deterministic implementation.
        // Deterministic defaults for No‑Gear Mode
        if (noGear) {
            val z2 = Z2Plan(minutesPerSession = 40)
            val vo2 = VO2Plan(hardMinutesPerWeek = 15)
            val strength = StrengthPlan(modalities = setOf("bodyweight"))
            val plyo = PlyoPlan(levelBias = setOf("L1", "L2"))
            val caps = SafetyCaps(respected = true)
            return WeeklyPlan(z2 = z2, vo2 = vo2, strength = strength, plyo = plyo, safetyCaps = caps)
        }
        // Fallback weekly mapping branches plyo ladder by mode (deterministic)
        val plyoLevels =
            if (mode == UserMode.LONGEVITY_BASE) setOf("L1", "L2", "L3") else setOf("L1", "L2", "L3", "L4", "L5")
        return WeeklyPlan(
            z2 = Z2Plan(minutesPerSession = 35),
            vo2 = VO2Plan(hardMinutesPerWeek = 12),
            strength = StrengthPlan(modalities = setOf("mixed")),
            plyo = PlyoPlan(levelBias = plyoLevels),
            safetyCaps = SafetyCaps(respected = true),
        )
    }
}

private object Templates {
    val strengthTemplate =
        listOf(
            "Back Squat 5x5 @ RPE7",
            "Bench Press 5x5 @ RPE7",
            "Barbell Row 5x5 @ RPE7",
            "Bird Dog 3x8",
            "Plank 3x60s",
        )
    val hypertrophyTemplate =
        listOf(
            "Goblet Squat 4x12",
            "Incline DB Press 4x12",
            "Lat Pulldown 4x12",
            "Walking Lunge 3x16 steps",
            "Bird Dog 3x8",
            "Side Plank 3x45s",
        )
    val vo2Template =
        listOf(
            "10' Z2 warm-up",
            "6 x (2' hard @ Z5, 2' easy)",
            "10' Z2 cool-down",
        )
}
