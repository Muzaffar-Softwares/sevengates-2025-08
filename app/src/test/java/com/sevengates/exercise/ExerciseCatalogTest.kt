package com.sevengates.exercise

import com.sevengates.repository.EquipmentTag
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExerciseCatalogTest {
    @Test
    fun `strength recommendation template uses canonical exercise names`() {
        val template = ExerciseCatalog.strengthRecommendationTemplate()
        val birdDog = ExerciseCatalog.definition("bird_dog")

        assertTrue(template.any { it.startsWith("${birdDog.name} ") })
        assertTrue(
            template.any {
                it.startsWith("${ExerciseCatalog.definition("back_squat").name} ")
            },
        )
    }

    @Test
    fun `preview strength recipes keep stable exercise ordering`() {
        val names =
            ExerciseCatalog
                .previewStrengthRecipes()
                .map { recipe -> ExerciseCatalog.definition(recipe.exerciseId).name }

        assertEquals(
            listOf(
                "Trap-bar Deadlift",
                "Tempo Push-up",
                "Single-leg RDL",
                "Split Squat ISO",
                "Dead Bug",
            ),
            names,
        )
    }

    @Test
    fun `preview strength recipes preserve user facing block labels`() {
        val labels = ExerciseCatalog.previewStrengthRecipes().map { recipe -> recipe.block.name }

        assertEquals(
            listOf(
                "Trap-bar deadlift 3×5",
                "Tempo push-up 3×8",
                "Single-leg RDL 3×8/side",
                "Split squat iso 2×30s",
                "Dead bug 2×10",
            ),
            labels,
        )
    }

    @Test
    fun `swap exercise definitions retain bodyweight entries and equipment tags`() {
        val swapExercises = ExerciseCatalog.swapExercises()
        val bodyweightIds =
            swapExercises
                .filter { "bodyweight" in it.swapFilterIds }
                .map { it.id }
                .toSet()

        assertEquals(
            setOf(
                "push_up",
                "glute_bridge",
                "bird_dog",
                "chair_sit_to_stand",
                "supported_step_up",
                "half_kneeling_to_stand",
                "tandem_walk",
            ),
            bodyweightIds,
        )
        assertTrue(
            swapExercises.any { exercise ->
                exercise.id == "back_squat" &&
                    exercise.requiredEquipment ==
                    setOf(
                        EquipmentTag.BARBELL,
                        EquipmentTag.POWER_RACK,
                        EquipmentTag.ADJUSTABLE_BENCH,
                    )
            },
        )
        assertTrue(
            swapExercises.any { exercise ->
                exercise.id == "suitcase_carry" &&
                    exercise.requiredEquipment == setOf(EquipmentTag.DUMBBELLS)
            },
        )
        assertTrue(
            swapExercises.any { exercise ->
                exercise.id == "pallof_press" &&
                    exercise.requiredEquipment == setOf(EquipmentTag.BANDS)
            },
        )
    }
}
