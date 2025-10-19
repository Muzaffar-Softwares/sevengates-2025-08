package com.sevengates.domain.progression

import kotlin.math.max
import kotlin.math.roundToInt

data class SetPerformance(
    val reps: Int,
    val rir: Int? = null,
)

data class WeightedProgressionInput(
    val currentWeightKg: Float,
    val repRange: IntRange,
    val performance: List<SetPerformance>,
)

data class BodyweightProgressionInput(
    val leverageLevel: Int,
    val repRange: IntRange,
    val holdSeconds: Int,
    val performance: List<SetPerformance>,
    val maxLeverageLevel: Int = 5,
)

enum class ProgressionDelta { Increase, Maintain, Reduce, Deload }

enum class ReadinessGate { Green, Yellow, Red }

data class ProgressionSignals(
    val readiness: ReadinessGate = ReadinessGate.Green,
    val deloadRecommended: Boolean = false,
    val forcedDeload: Boolean = false,
)

data class WeightedProgressionResult(
    val nextWeightKg: Float,
    val delta: ProgressionDelta,
    val emphasizeReps: Boolean,
)

data class BodyweightProgressionResult(
    val nextLeverageLevel: Int,
    val nextHoldSeconds: Int,
    val delta: ProgressionDelta,
)

data class DeloadSignals(
    val zeroRirFirstSets: Int,
    val globalRepChangePercent: Double,
    val poorSleepDays: Int,
)

class DeloadHeuristic {
    fun shouldDeload(signals: DeloadSignals): Boolean {
        val zeroRirTriggered = signals.zeroRirFirstSets >= ZERO_RIR_THRESHOLD
        val repDropTriggered = signals.globalRepChangePercent <= REP_DROP_THRESHOLD
        val poorSleepTriggered = signals.poorSleepDays >= POOR_SLEEP_THRESHOLD
        return zeroRirTriggered || repDropTriggered || poorSleepTriggered
    }

    private companion object {
        private const val ZERO_RIR_THRESHOLD = 3
        private const val REP_DROP_THRESHOLD = -10.0
        private const val POOR_SLEEP_THRESHOLD = 3
    }
}

class DoubleProgressionRuleset(
    private val increasePercent: Double = 0.05,
    private val reducePercent: Double = 0.025,
    private val deloadPercent: Double = 0.075,
    private val holdExtensionPercent: Double = 0.10,
) {
    fun planWeighted(
        input: WeightedProgressionInput,
        signals: ProgressionSignals = ProgressionSignals(),
    ): WeightedProgressionResult {
        val baseline = evaluateDoubleProgression(input.repRange, input.performance)
        val delta = adjustForSignals(baseline, signals)
        val emphasizeReps = delta == ProgressionDelta.Maintain
        val nextWeight =
            when (delta) {
                ProgressionDelta.Increase -> roundToNearestHalf(input.currentWeightKg * (1 + increasePercent))
                ProgressionDelta.Reduce -> roundToNearestHalf(input.currentWeightKg * (1 - reducePercent))
                ProgressionDelta.Deload -> roundToNearestHalf(input.currentWeightKg * (1 - deloadPercent))
                ProgressionDelta.Maintain -> input.currentWeightKg
            }
        return WeightedProgressionResult(nextWeightKg = nextWeight, delta = delta, emphasizeReps = emphasizeReps)
    }

    fun planBodyweight(
        input: BodyweightProgressionInput,
        signals: ProgressionSignals = ProgressionSignals(),
    ): BodyweightProgressionResult {
        val baseline = evaluateDoubleProgression(input.repRange, input.performance)
        val delta = adjustForSignals(baseline, signals)
        val nextLevel: Int
        val nextHold: Int
        when (delta) {
            ProgressionDelta.Increase -> {
                if (input.leverageLevel < input.maxLeverageLevel) {
                    nextLevel = (input.leverageLevel + 1).coerceAtMost(input.maxLeverageLevel)
                    nextHold = input.holdSeconds
                } else {
                    nextLevel = input.leverageLevel
                    nextHold = extendHold(input.holdSeconds)
                }
            }
            ProgressionDelta.Reduce -> {
                nextLevel = max(1, input.leverageLevel - 1)
                nextHold = input.holdSeconds
            }
            ProgressionDelta.Deload -> {
                nextLevel = max(1, input.leverageLevel - 1)
                nextHold = (input.holdSeconds * (1 - holdExtensionPercent)).roundToInt().coerceAtLeast(10)
            }
            ProgressionDelta.Maintain -> {
                nextLevel = input.leverageLevel
                nextHold = input.holdSeconds
            }
        }
        return BodyweightProgressionResult(
            nextLeverageLevel = nextLevel,
            nextHoldSeconds = nextHold,
            delta = delta,
        )
    }

    private fun evaluateDoubleProgression(
        repRange: IntRange,
        performance: List<SetPerformance>,
    ): ProgressionDelta {
        if (performance.isEmpty()) return ProgressionDelta.Maintain
        val failure =
            performance.any { set ->
                set.reps < repRange.first || (set.rir != null && set.rir <= 0)
            }
        val hasMargin = performance.all { it.rir == null || it.rir >= 2 }
        val allAtCeiling = performance.all { it.reps >= repRange.last }
        return when {
            failure -> ProgressionDelta.Reduce
            allAtCeiling && hasMargin -> ProgressionDelta.Increase
            else -> ProgressionDelta.Maintain
        }
    }

    private fun adjustForSignals(
        baseline: ProgressionDelta,
        signals: ProgressionSignals,
    ): ProgressionDelta {
        if (signals.forcedDeload || signals.deloadRecommended) return ProgressionDelta.Deload
        return when (signals.readiness) {
            ReadinessGate.Green -> baseline
            ReadinessGate.Yellow ->
                when (baseline) {
                    ProgressionDelta.Increase -> ProgressionDelta.Maintain
                    else -> baseline
                }
            ReadinessGate.Red -> ProgressionDelta.Reduce
        }
    }

    private fun roundToNearestHalf(value: Double): Float {
        val scaled = (value / 0.5).roundToInt()
        return (scaled * 0.5).toFloat()
    }

    private fun extendHold(baseSeconds: Int): Int {
        if (baseSeconds <= 0) return 20
        val extended = baseSeconds + (baseSeconds * holdExtensionPercent).roundToInt()
        return extended.coerceAtLeast(baseSeconds + 1)
    }
}
