package com.sevengates.exercise

import com.sevengates.recommendation.Block
import com.sevengates.repository.EquipmentTag

data class ExerciseDefinition(
    val id: String,
    val name: String,
    val requiredEquipment: Set<EquipmentTag> = emptySet(),
    val swapFilterIds: Set<String> = emptySet(),
)

data class RecommendationExerciseTemplate(
    val exerciseId: String,
    val line: String,
)

data class PreviewExerciseRecipe(
    val exerciseId: String,
    val block: Block,
    val sets: Int,
    val repRange: IntRange?,
    val defaultWeightKg: Float,
    val rirRequired: Boolean = true,
    val isTimed: Boolean = false,
    val targetSeconds: Int? = null,
)

object ExerciseCatalog {
    private val definitions =
        listOf(
            ExerciseDefinition(
                id = "back_squat",
                name = "Back Squat",
                requiredEquipment =
                    setOf(
                        EquipmentTag.BARBELL,
                        EquipmentTag.POWER_RACK,
                        EquipmentTag.ADJUSTABLE_BENCH,
                    ),
                swapFilterIds = setOf("barbell"),
            ),
            ExerciseDefinition(
                id = "bench_press",
                name = "Bench Press",
            ),
            ExerciseDefinition(
                id = "barbell_row",
                name = "Barbell Row",
            ),
            ExerciseDefinition(
                id = "bird_dog",
                name = "Bird Dog",
                requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                swapFilterIds = setOf("bodyweight"),
            ),
            ExerciseDefinition(
                id = "chair_sit_to_stand",
                name = "Chair Sit-to-Stand",
                requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                swapFilterIds = setOf("bodyweight"),
            ),
            ExerciseDefinition(
                id = "plank",
                name = "Plank",
            ),
            ExerciseDefinition(
                id = "goblet_squat",
                name = "Goblet Squat",
            ),
            ExerciseDefinition(
                id = "incline_db_press",
                name = "Incline DB Press",
            ),
            ExerciseDefinition(
                id = "lat_pulldown",
                name = "Lat Pulldown",
                requiredEquipment = setOf(EquipmentTag.CABLE_MACHINE),
                swapFilterIds = setOf("machine"),
            ),
            ExerciseDefinition(
                id = "walking_lunge",
                name = "Walking Lunge",
            ),
            ExerciseDefinition(
                id = "side_plank",
                name = "Side Plank",
            ),
            ExerciseDefinition(
                id = "supported_step_up",
                name = "Supported Step-Up",
                requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                swapFilterIds = setOf("bodyweight"),
            ),
            ExerciseDefinition(
                id = "front_squat",
                name = "Front Squat",
                requiredEquipment = setOf(EquipmentTag.BARBELL, EquipmentTag.POWER_RACK),
                swapFilterIds = setOf("barbell"),
            ),
            ExerciseDefinition(
                id = "dumbbell_deadlift",
                name = "Dumbbell Deadlift",
                requiredEquipment = setOf(EquipmentTag.DUMBBELLS),
                swapFilterIds = setOf("dumbbell"),
            ),
            ExerciseDefinition(
                id = "dumbbell_split_squat",
                name = "DB Split Squat",
                requiredEquipment =
                    setOf(
                        EquipmentTag.DUMBBELLS,
                        EquipmentTag.ADJUSTABLE_BENCH,
                    ),
                swapFilterIds = setOf("dumbbell"),
            ),
            ExerciseDefinition(
                id = "band_good_morning",
                name = "Band Good Morning",
                requiredEquipment = setOf(EquipmentTag.BANDS),
                swapFilterIds = setOf("band"),
            ),
            ExerciseDefinition(
                id = "seated_row",
                name = "Seated Row",
                requiredEquipment = setOf(EquipmentTag.CABLE_MACHINE),
                swapFilterIds = setOf("machine"),
            ),
            ExerciseDefinition(
                id = "push_up",
                name = "Push-up",
                requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                swapFilterIds = setOf("bodyweight"),
            ),
            ExerciseDefinition(
                id = "glute_bridge",
                name = "Glute Bridge",
                requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                swapFilterIds = setOf("bodyweight"),
            ),
            ExerciseDefinition(
                id = "half_kneeling_to_stand",
                name = "Half-Kneeling to Stand",
                requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                swapFilterIds = setOf("bodyweight"),
            ),
            ExerciseDefinition(
                id = "band_row",
                name = "Band Row",
                requiredEquipment = setOf(EquipmentTag.BANDS),
                swapFilterIds = setOf("band"),
            ),
            ExerciseDefinition(
                id = "pallof_press",
                name = "Pallof Press",
                requiredEquipment = setOf(EquipmentTag.BANDS),
                swapFilterIds = setOf("band"),
            ),
            ExerciseDefinition(
                id = "suitcase_carry",
                name = "Suitcase Carry",
                requiredEquipment = setOf(EquipmentTag.DUMBBELLS),
                swapFilterIds = setOf("dumbbell"),
            ),
            ExerciseDefinition(
                id = "tandem_walk",
                name = "Tandem Walk",
                requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                swapFilterIds = setOf("bodyweight"),
            ),
            ExerciseDefinition(
                id = "trap_bar_deadlift",
                name = "Trap-bar Deadlift",
            ),
            ExerciseDefinition(
                id = "tempo_push_up",
                name = "Tempo Push-up",
            ),
            ExerciseDefinition(
                id = "single_leg_rdl",
                name = "Single-leg RDL",
            ),
            ExerciseDefinition(
                id = "split_squat_iso",
                name = "Split Squat ISO",
            ),
            ExerciseDefinition(
                id = "dead_bug",
                name = "Dead Bug",
            ),
        )

    private val definitionsById = definitions.associateBy(ExerciseDefinition::id)

    private val strengthRecommendationTemplates =
        listOf(
            RecommendationExerciseTemplate(
                exerciseId = "back_squat",
                line = "Back Squat 5x5 @ RPE7",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "bench_press",
                line = "Bench Press 5x5 @ RPE7",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "barbell_row",
                line = "Barbell Row 5x5 @ RPE7",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "supported_step_up",
                line = "Supported Step-Up 3x8 each side",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "half_kneeling_to_stand",
                line = "Half-Kneeling to Stand 3x5 each side",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "bird_dog",
                line = "Bird Dog 3x8",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "plank",
                line = "Plank 3x60s",
            ),
        )

    private val hypertrophyRecommendationTemplates =
        listOf(
            RecommendationExerciseTemplate(
                exerciseId = "goblet_squat",
                line = "Goblet Squat 4x12",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "incline_db_press",
                line = "Incline DB Press 4x12",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "lat_pulldown",
                line = "Lat Pulldown 4x12",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "chair_sit_to_stand",
                line = "Chair Sit-to-Stand 3x12",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "supported_step_up",
                line = "Supported Step-Up 3x10 each side",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "bird_dog",
                line = "Bird Dog 3x8",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "tandem_walk",
                line = "Tandem Walk 3x20 steps",
            ),
            RecommendationExerciseTemplate(
                exerciseId = "side_plank",
                line = "Side Plank 3x45s",
            ),
        )

    private val previewStrengthRecipes =
        listOf(
            PreviewExerciseRecipe(
                exerciseId = "trap_bar_deadlift",
                block = Block.primary("Trap-bar deadlift 3×5"),
                sets = 3,
                repRange = 5..8,
                defaultWeightKg = 60f,
            ),
            PreviewExerciseRecipe(
                exerciseId = "tempo_push_up",
                block = Block.secondary("Tempo push-up 3×8"),
                sets = 3,
                repRange = 8..12,
                defaultWeightKg = 0f,
            ),
            PreviewExerciseRecipe(
                exerciseId = "single_leg_rdl",
                block = Block.secondary("Single-leg RDL 3×8/side"),
                sets = 3,
                repRange = 8..12,
                defaultWeightKg = 16f,
            ),
            PreviewExerciseRecipe(
                exerciseId = "split_squat_iso",
                block = Block.accessory("Split squat iso 2×30s"),
                sets = 2,
                repRange = null,
                defaultWeightKg = 0f,
                rirRequired = false,
                isTimed = true,
                targetSeconds = 30,
            ),
            PreviewExerciseRecipe(
                exerciseId = "dead_bug",
                block = Block.accessory("Dead bug 2×10"),
                sets = 2,
                repRange = 10..15,
                defaultWeightKg = 0f,
                rirRequired = false,
            ),
        )

    init {
        require(definitionsById.size == definitions.size) {
            "Exercise catalog IDs must be unique"
        }
        (strengthRecommendationTemplates + hypertrophyRecommendationTemplates).forEach { template ->
            definition(template.exerciseId)
        }
        previewStrengthRecipes.forEach { recipe ->
            definition(recipe.exerciseId)
        }
    }

    fun definition(id: String): ExerciseDefinition =
        requireNotNull(definitionsById[id]) {
            "Unknown exercise ID: $id"
        }

    fun strengthRecommendationTemplate(): List<String> =
        strengthRecommendationTemplates.map(RecommendationExerciseTemplate::line)

    fun hypertrophyRecommendationTemplate(): List<String> =
        hypertrophyRecommendationTemplates.map(RecommendationExerciseTemplate::line)

    fun swapExercises(): List<ExerciseDefinition> = definitions.filter { it.swapFilterIds.isNotEmpty() }

    fun previewStrengthRecipes(): List<PreviewExerciseRecipe> = previewStrengthRecipes
}
