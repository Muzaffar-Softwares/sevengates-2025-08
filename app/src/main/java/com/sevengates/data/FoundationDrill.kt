package com.sevengates.data

/**
 * Foundation stability drills - the base layer that supports all training.
 * Based on Peter Attia's "Gospel of Stability" from Outlive Chapter 13.
 *
 * "The loftier the building, the deeper the foundation must be laid."
 * - Thomas à Kempis
 */

enum class FoundationCategory {
    BREATHING,
    BALANCE,
    FEET_TOES,
    SPINE,
    SCAPULAR,
    CARRIES,
    HIP_HINGE,
}

enum class ProgressionType {
    POSITION,
    DURATION,
    SENSORY,
    CONTROL,
    LOAD,
    ECCENTRIC,
}

data class FoundationDrill(
    val id: String,
    val category: FoundationCategory,
    val level: Int,
    val name: String,
    val prescription: String,
    val progressionType: ProgressionType,
    val cues: List<String>,
    val demo: ExerciseDemoAsset? = null,
)

/**
 * Tracks user's foundation level per category and daily streak.
 */
data class FoundationProgress(
    val levelByCategory: Map<FoundationCategory, Int> = FoundationCategory.entries.associateWith { 1 },
    val streakDays: Int = 0,
    val lastCompletedDate: Long? = null,
)

/**
 * Library of 21 foundation drills (7 categories × 3 levels).
 * Each category has its own progression type based on natural training adaptation.
 */
object FoundationDrillLibrary {
    val allDrills: List<FoundationDrill> by lazy { buildDrillLibrary() }

    fun getDrill(
        category: FoundationCategory,
        level: Int,
    ): FoundationDrill {
        return allDrills.first { it.category == category && it.level == level }
    }

    fun getDrillsForLevel(
        category: FoundationCategory,
        level: Int,
    ): FoundationDrill {
        val clampedLevel = level.coerceIn(1, 3)
        return allDrills.first { it.category == category && it.level == clampedLevel }
    }

    @Suppress("LongMethod")
    private fun buildDrillLibrary(): List<FoundationDrill> =
        listOf(
            // BREATHING - Position progression (supine → quadruped → standing)
            FoundationDrill(
                id = "breathing_l1",
                category = FoundationCategory.BREATHING,
                level = 1,
                name = "360° Breathing (Supine)",
                prescription = "5 breath cycles",
                progressionType = ProgressionType.POSITION,
                cues =
                    listOf(
                        "Lie on back, knees bent, feet flat",
                        "Hands on belly and ribs",
                        "Inhale: expand ribs 360° (front, sides, back)",
                        "Exhale: fully empty, ribs drop",
                        "Pause 2 counts after exhale",
                    ),
            ),
            FoundationDrill(
                id = "breathing_l2",
                category = FoundationCategory.BREATHING,
                level = 2,
                name = "360° Breathing (Quadruped)",
                prescription = "5 breath cycles",
                progressionType = ProgressionType.POSITION,
                cues =
                    listOf(
                        "On hands and knees, spine neutral",
                        "Inhale: feel ribs expand against gravity",
                        "Exhale: maintain position, ribs drop",
                        "Keep neck long, gaze down",
                    ),
            ),
            FoundationDrill(
                id = "breathing_l3",
                category = FoundationCategory.BREATHING,
                level = 3,
                name = "360° Breathing (Standing)",
                prescription = "5 breath cycles",
                progressionType = ProgressionType.POSITION,
                cues =
                    listOf(
                        "Stand with feet hip-width, weight centered",
                        "Inhale: expand ribs 360° without lifting shoulders",
                        "Exhale: fully empty, maintain posture",
                        "Feel intra-abdominal pressure on inhale",
                    ),
            ),
            // BALANCE - Duration + Sensory progression
            FoundationDrill(
                id = "balance_l1",
                category = FoundationCategory.BALANCE,
                level = 1,
                name = "Single-Leg Stance (Eyes Open)",
                prescription = "30s each side",
                progressionType = ProgressionType.DURATION,
                cues =
                    listOf(
                        "Stand on one leg, other foot lifted",
                        "Eyes forward, fixed point",
                        "Feel all 4 corners of standing foot",
                        "Arms relaxed at sides",
                    ),
            ),
            FoundationDrill(
                id = "balance_l2",
                category = FoundationCategory.BALANCE,
                level = 2,
                name = "Single-Leg Stance (Eyes Closed)",
                prescription = "30s each side",
                progressionType = ProgressionType.SENSORY,
                cues =
                    listOf(
                        "Same position as Level 1",
                        "Close eyes after establishing balance",
                        "Focus on foot sensation",
                        "Breathe steadily",
                    ),
            ),
            FoundationDrill(
                id = "balance_l3",
                category = FoundationCategory.BALANCE,
                level = 3,
                name = "Single-Leg Stance (Eyes Closed, Extended)",
                prescription = "45s each side",
                progressionType = ProgressionType.DURATION,
                cues =
                    listOf(
                        "Same as Level 2, longer hold",
                        "Maintain steady breathing",
                        "If you lose balance, reset and continue",
                    ),
            ),
            // FEET/TOES - Motor control complexity progression
            FoundationDrill(
                id = "feet_l1",
                category = FoundationCategory.FEET_TOES,
                level = 1,
                name = "Toe Spreads + 4-Corner Grounding",
                prescription = "30s",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Stand barefoot, feel 4 corners of each foot",
                        "Base of big toe, pinky toe, inside/outside heel",
                        "Lift all toes, spread wide, place down",
                        "Repeat while maintaining ground contact",
                    ),
            ),
            FoundationDrill(
                id = "feet_l2",
                category = FoundationCategory.FEET_TOES,
                level = 2,
                name = "Big Toe Isolation",
                prescription = "10 reps each foot",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Lift all toes off ground",
                        "Lower only big toe while others stay up",
                        "Then lift big toe, lower others",
                        "Alternate - this requires focused control",
                    ),
            ),
            FoundationDrill(
                id = "feet_l3",
                category = FoundationCategory.FEET_TOES,
                level = 3,
                name = "Sequential Toe Drops",
                prescription = "5 cycles each foot",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Lift all toes",
                        "Drop one by one: big toe first, then 2nd, 3rd, 4th, pinky",
                        "Like playing piano with your toes",
                        "Slow and controlled",
                    ),
            ),
            // SPINE - Segmental quality progression
            FoundationDrill(
                id = "spine_l1",
                category = FoundationCategory.SPINE,
                level = 1,
                name = "Cat/Cow (Gross Movement)",
                prescription = "8 cycles",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "On hands and knees",
                        "Cow: drop belly, lift head and tailbone",
                        "Cat: round back, tuck chin and tailbone",
                        "Move with breath: inhale Cow, exhale Cat",
                    ),
            ),
            FoundationDrill(
                id = "spine_l2",
                category = FoundationCategory.SPINE,
                level = 2,
                name = "Segmental Cat/Cow (Slow)",
                prescription = "5 cycles",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Same positions, but VERY slow",
                        "Start movement from tailbone",
                        "Roll through spine one vertebra at a time",
                        "10+ seconds per direction",
                    ),
            ),
            FoundationDrill(
                id = "spine_l3",
                category = FoundationCategory.SPINE,
                level = 3,
                name = "Segmental Cat/Cow (Feel Each Vertebra)",
                prescription = "5 cycles",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Goal: feel each individual vertebra move",
                        "Tailbone initiates, wave travels up",
                        "Pause if you feel a 'stuck' segment",
                        "Quality over speed",
                    ),
            ),
            // SCAPULAR - Movement quality progression
            FoundationDrill(
                id = "scapular_l1",
                category = FoundationCategory.SCAPULAR,
                level = 1,
                name = "Scapular CARs (Square Pattern)",
                prescription = "8 reps",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Stand with light band or dumbbells",
                        "Elevate shoulder blades (shrug up)",
                        "Retract (squeeze back together)",
                        "Depress (pull down)",
                        "Protract (forward) - making a square",
                    ),
            ),
            FoundationDrill(
                id = "scapular_l2",
                category = FoundationCategory.SCAPULAR,
                level = 2,
                name = "Scapular CARs (Smoother)",
                prescription = "8 reps",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Same pattern, but round the corners",
                        "Transition smoothly between positions",
                        "Maintain constant light tension",
                    ),
            ),
            FoundationDrill(
                id = "scapular_l3",
                category = FoundationCategory.SCAPULAR,
                level = 3,
                name = "Scapular CARs (Smooth Circles)",
                prescription = "8 reps each direction",
                progressionType = ProgressionType.CONTROL,
                cues =
                    listOf(
                        "Full smooth circles with shoulder blades",
                        "Forward circles, then reverse",
                        "No jerky movements",
                        "Keep arms relaxed at sides",
                    ),
            ),
            // CARRIES - Duration then load progression
            FoundationDrill(
                id = "carries_l1",
                category = FoundationCategory.CARRIES,
                level = 1,
                name = "Farmer's Carry (Light, 30s)",
                prescription = "30s",
                progressionType = ProgressionType.DURATION,
                cues =
                    listOf(
                        "Light dumbbells or kettlebells in each hand",
                        "Shoulder blades down and back",
                        "Walk with controlled steps",
                        "Maintain tall posture",
                    ),
            ),
            FoundationDrill(
                id = "carries_l2",
                category = FoundationCategory.CARRIES,
                level = 2,
                name = "Farmer's Carry (Light, 45s)",
                prescription = "45s",
                progressionType = ProgressionType.DURATION,
                cues =
                    listOf(
                        "Same weight as Level 1",
                        "Extended duration challenges grip endurance",
                        "If grip fails, rest briefly and continue",
                    ),
            ),
            FoundationDrill(
                id = "carries_l3",
                category = FoundationCategory.CARRIES,
                level = 3,
                name = "Farmer's Carry (Moderate, 45s)",
                prescription = "45s",
                progressionType = ProgressionType.LOAD,
                cues =
                    listOf(
                        "Increase weight 20-30% from Level 1",
                        "Same duration as Level 2",
                        "Maintain form - don't let shoulders round",
                    ),
            ),
            // HIP-HINGE - Eccentric control progression
            FoundationDrill(
                id = "hiphinge_l1",
                category = FoundationCategory.HIP_HINGE,
                level = 1,
                name = "Step-Down (2-sec Descent)",
                prescription = "5 each side",
                progressionType = ProgressionType.ECCENTRIC,
                cues =
                    listOf(
                        "Stand on step or sturdy box (12-18 inches)",
                        "Step back, lower with 2-second count",
                        "Control descent with standing leg",
                        "Push through heel to return",
                    ),
            ),
            FoundationDrill(
                id = "hiphinge_l2",
                category = FoundationCategory.HIP_HINGE,
                level = 2,
                name = "Step-Down (3-sec Descent)",
                prescription = "5 each side",
                progressionType = ProgressionType.ECCENTRIC,
                cues =
                    listOf(
                        "Same movement, slower descent",
                        "3 full seconds to reach floor",
                        "Feel hamstring and glute control",
                        "Don't fall - control the entire way",
                    ),
            ),
            FoundationDrill(
                id = "hiphinge_l3",
                category = FoundationCategory.HIP_HINGE,
                level = 3,
                name = "Step-Down (3-sec, Light Weight)",
                prescription = "5 each side",
                progressionType = ProgressionType.LOAD,
                cues =
                    listOf(
                        "Hold light dumbbells at sides",
                        "Same 3-second descent",
                        "Weights hang straight, don't swing",
                        "Glutes and hamstrings do the work, not back",
                    ),
            ),
        )
}
