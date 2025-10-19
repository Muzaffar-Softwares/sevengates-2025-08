package com.sevengates.recommendation

import kotlin.math.abs
import kotlin.math.max
import kotlin.math.roundToInt

data class WarmupSet(
    val weightKg: Float? = null,
    val reps: Int,
    val leverageLevel: Int? = null,
    val description: String,
)

class WarmupLadderGenerator {
    fun generateWeighted(
        targetWeightKg: Float,
        availableLoads: List<Float>,
    ): List<WarmupSet> =
        when {
            targetWeightKg <= 0f || availableLoads.isEmpty() -> emptyList()
            else -> {
                val sorted = availableLoads.sorted()
                val workingWeight = selectClosest(targetWeightKg, sorted)
                if (workingWeight == null) {
                    emptyList()
                } else {
                    val percentages = listOf(0.4f, 0.6f, 0.8f, 1.0f)
                    val prescribedReps = listOf(10, 8, 5, 3)
                    percentages.zip(prescribedReps)
                        .mapNotNull { (percent, reps) ->
                            val raw = workingWeight * percent
                            val load = selectLoad(raw, sorted, allowAbove = percent >= 1.0f) ?: return@mapNotNull null
                            val descriptor =
                                if (percent >= 1.0f) {
                                    "Top set primer"
                                } else {
                                    "Ramp at ${(percent * 100).roundToInt()}%"
                                }
                            WarmupSet(weightKg = load, reps = reps, description = descriptor)
                        }
                        .distinctBy { it.weightKg }
                }
            }
        }

    fun generateBodyweight(
        targetLeverage: Int,
        baseHoldSeconds: Int,
    ): List<WarmupSet> {
        val cappedTarget = targetLeverage.coerceAtLeast(1)
        val startLevel = max(1, cappedTarget - 2)
        val levels = (startLevel..cappedTarget).toList()
        val baseHold = baseHoldSeconds.coerceAtLeast(15)

        return levels.mapIndexed { index, level ->
            val reps = 6 + index * 2
            val hold =
                when {
                    index == levels.lastIndex -> baseHold
                    else -> 12 + index * 4
                }
            WarmupSet(
                weightKg = null,
                reps = reps,
                leverageLevel = level,
                description = "Leverage L$level - Hold ${hold}s",
            )
        }
    }

    private fun selectClosest(
        target: Float,
        available: List<Float>,
    ): Float? = available.minByOrNull { abs(it - target) }

    private fun selectLoad(
        target: Float,
        available: List<Float>,
        allowAbove: Boolean,
    ): Float? {
        val floorOptions = available.filter { it <= target + 0.001f }
        return when {
            floorOptions.isNotEmpty() -> floorOptions.maxOrNull()
            allowAbove -> available.minByOrNull { abs(it - target) }
            else -> available.minOrNull()
        }
    }
}
