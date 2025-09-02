package com.sevengates.recommendation

import com.sevengates.gates.GateEngine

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
)

/**
 * Deterministic RecommendationService.
 * Uses GateEngine-only signals and fixed templates for reproducibility.
 */
class RecommendationService(
    private val gateEngine: GateEngine = GateEngine(),
) {
    fun suggest(context: RecommendationContext): Recommendation {
        val unlocked = gateEngine.evaluate(context.acwrWindow28)
        val gates = buildGateFlags(unlocked, context)

        return if ("VO2" in unlocked) {
            Recommendation(
                kind = RecSessionKind.VO2,
                gates = gates,
                exercises = Templates.vo2Template,
            )
        } else if ("Hypertrophy" in unlocked) {
            Recommendation(
                kind = RecSessionKind.HYPERTROPHY,
                gates = gates + "VO2_LOCKED",
                exercises = Templates.hypertrophyTemplate,
            )
        } else {
            Recommendation(
                kind = RecSessionKind.STRENGTH,
                gates = gates,
                exercises = Templates.strengthTemplate,
            )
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
}

private object Templates {
    val strengthTemplate =
        listOf(
            "Back Squat 5x5 @ RPE7",
            "Bench Press 5x5 @ RPE7",
            "Barbell Row 5x5 @ RPE7",
            "Plank 3x60s",
        )
    val hypertrophyTemplate =
        listOf(
            "Goblet Squat 4x12",
            "Incline DB Press 4x12",
            "Lat Pulldown 4x12",
            "Walking Lunge 3x16 steps",
            "Side Plank 3x45s",
        )
    val vo2Template =
        listOf(
            "10' Z2 warm-up",
            "6 x (2' hard @ Z5, 2' easy)",
            "10' Z2 cool-down",
        )
}
