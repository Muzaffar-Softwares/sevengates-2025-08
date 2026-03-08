package com.sevengates.repository

import com.sevengates.exercise.ExerciseCatalog

data class SwapFilterSummary(
    val id: String,
    val label: String,
    val availableCount: Int,
)

private data class SwapFilterDefinition(
    val id: String,
    val label: String,
)

class SwapFilterCalculator {
    fun summaries(availableEquipment: Set<EquipmentTag>): List<SwapFilterSummary> =
        FILTERS.mapNotNull { filter ->
            val count =
                ExerciseCatalog.swapExercises().count { exercise ->
                    filter.id in exercise.swapFilterIds &&
                        availableEquipment.containsAll(exercise.requiredEquipment)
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
    }
}
