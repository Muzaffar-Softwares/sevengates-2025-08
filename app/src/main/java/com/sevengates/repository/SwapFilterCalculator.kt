package com.sevengates.repository

data class SwapFilterSummary(
    val id: String,
    val label: String,
    val availableCount: Int,
)

private data class SwapFilterDefinition(
    val id: String,
    val label: String,
)

private data class SwapExercise(
    val id: String,
    val name: String,
    val requiredEquipment: Set<EquipmentTag>,
    val filterIds: Set<String>,
)

class SwapFilterCalculator {
    fun summaries(availableEquipment: Set<EquipmentTag>): List<SwapFilterSummary> =
        FILTERS.mapNotNull { filter ->
            val count =
                EXERCISE_LIBRARY.count { exercise ->
                    filter.id in exercise.filterIds && availableEquipment.containsAll(exercise.requiredEquipment)
                }
            if (count <= 0) {
                null
            } else {
                SwapFilterSummary(
                    id = filter.id,
                    label = filter.label,
                    availableCount = count,
                )
            }
        }

    companion object {
        private val FILTERS =
            listOf(
                SwapFilterDefinition(id = "barbell", label = "Barbell"),
                SwapFilterDefinition(id = "dumbbell", label = "Dumbbell"),
                SwapFilterDefinition(id = "machine", label = "Machine"),
                SwapFilterDefinition(id = "band", label = "Band"),
                SwapFilterDefinition(id = "bodyweight", label = "Bodyweight"),
            )

        private val EXERCISE_LIBRARY =
            listOf(
                SwapExercise(
                    id = "back_squat",
                    name = "Back Squat",
                    requiredEquipment =
                        setOf(
                            EquipmentTag.BARBELL,
                            EquipmentTag.POWER_RACK,
                            EquipmentTag.ADJUSTABLE_BENCH,
                        ),
                    filterIds = setOf("barbell"),
                ),
                SwapExercise(
                    id = "front_squat",
                    name = "Front Squat",
                    requiredEquipment = setOf(EquipmentTag.BARBELL, EquipmentTag.POWER_RACK),
                    filterIds = setOf("barbell"),
                ),
                SwapExercise(
                    id = "dumbbell_deadlift",
                    name = "Dumbbell Deadlift",
                    requiredEquipment = setOf(EquipmentTag.DUMBBELLS),
                    filterIds = setOf("dumbbell"),
                ),
                SwapExercise(
                    id = "dumbbell_split_squat",
                    name = "DB Split Squat",
                    requiredEquipment =
                        setOf(
                            EquipmentTag.DUMBBELLS,
                            EquipmentTag.ADJUSTABLE_BENCH,
                        ),
                    filterIds = setOf("dumbbell"),
                ),
                SwapExercise(
                    id = "band_good_morning",
                    name = "Band Good Morning",
                    requiredEquipment = setOf(EquipmentTag.BANDS),
                    filterIds = setOf("band"),
                ),
                SwapExercise(
                    id = "lat_pulldown",
                    name = "Lat Pulldown",
                    requiredEquipment = setOf(EquipmentTag.CABLE_MACHINE),
                    filterIds = setOf("machine"),
                ),
                SwapExercise(
                    id = "seated_row",
                    name = "Seated Row",
                    requiredEquipment = setOf(EquipmentTag.CABLE_MACHINE),
                    filterIds = setOf("machine"),
                ),
                SwapExercise(
                    id = "push_up",
                    name = "Push-up",
                    requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                    filterIds = setOf("bodyweight"),
                ),
                SwapExercise(
                    id = "glute_bridge",
                    name = "Glute Bridge",
                    requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                    filterIds = setOf("bodyweight"),
                ),
                SwapExercise(
                    id = "bird_dog",
                    name = "Bird Dog",
                    requiredEquipment = setOf(EquipmentTag.BODYWEIGHT),
                    filterIds = setOf("bodyweight"),
                ),
                SwapExercise(
                    id = "band_row",
                    name = "Band Row",
                    requiredEquipment = setOf(EquipmentTag.BANDS),
                    filterIds = setOf("band"),
                ),
            )
    }
}
