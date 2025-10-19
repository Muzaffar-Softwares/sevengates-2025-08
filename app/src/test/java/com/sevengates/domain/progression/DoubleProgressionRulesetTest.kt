package com.sevengates.domain.progression

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class DoubleProgressionRulesetTest {
    private val ruleset = DoubleProgressionRuleset()

    @Test
    fun `weighted progression increases when all sets hit ceiling with rir headroom`() {
        val input =
            WeightedProgressionInput(
                currentWeightKg = 100f,
                repRange = 8..12,
                performance =
                    listOf(
                        SetPerformance(reps = 12, rir = 3),
                        SetPerformance(reps = 12, rir = 2),
                        SetPerformance(reps = 12, rir = 2),
                    ),
            )

        val result = ruleset.planWeighted(input, ProgressionSignals(readiness = ReadinessGate.Green))

        assertEquals(ProgressionDelta.Increase, result.delta)
        assertEquals(105f, result.nextWeightKg, 0.1f)
        assertFalse(result.emphasizeReps)
    }

    @Test
    fun `weighted progression reduces load when any set misses floor or rir exhausted`() {
        val input =
            WeightedProgressionInput(
                currentWeightKg = 80f,
                repRange = 6..10,
                performance =
                    listOf(
                        SetPerformance(reps = 5, rir = 1),
                        SetPerformance(reps = 6, rir = 0),
                        SetPerformance(reps = 6, rir = -1),
                    ),
            )

        val result = ruleset.planWeighted(input, ProgressionSignals())

        assertEquals(ProgressionDelta.Reduce, result.delta)
        assertEquals(78f, result.nextWeightKg, 0.1f)
    }

    @Test
    fun `readiness yellow clamps weighted increase to maintain reps focus`() {
        val input =
            WeightedProgressionInput(
                currentWeightKg = 90f,
                repRange = 8..12,
                performance =
                    listOf(
                        SetPerformance(reps = 12, rir = 3),
                        SetPerformance(reps = 12, rir = 2),
                        SetPerformance(reps = 12, rir = 2),
                    ),
            )

        val result = ruleset.planWeighted(input, ProgressionSignals(readiness = ReadinessGate.Yellow))

        assertEquals(ProgressionDelta.Maintain, result.delta)
        assertEquals(90f, result.nextWeightKg, 0.1f)
        assertTrue(result.emphasizeReps)
    }

    @Test
    fun `bodyweight progression advances leverage until max then extends holds`() {
        val input =
            BodyweightProgressionInput(
                leverageLevel = 2,
                repRange = 8..12,
                holdSeconds = 20,
                performance =
                    listOf(
                        SetPerformance(reps = 12, rir = 2),
                        SetPerformance(reps = 12, rir = 2),
                        SetPerformance(reps = 12, rir = 3),
                    ),
            )

        val advanced = ruleset.planBodyweight(input, ProgressionSignals())
        assertEquals(ProgressionDelta.Increase, advanced.delta)
        assertEquals(3, advanced.nextLeverageLevel)
        assertEquals(20, advanced.nextHoldSeconds)

        val capped =
            ruleset.planBodyweight(
                input =
                    BodyweightProgressionInput(
                        leverageLevel = 5,
                        repRange = 8..12,
                        holdSeconds = 30,
                        performance = input.performance,
                        maxLeverageLevel = 5,
                    ),
                signals = ProgressionSignals(),
            )
        assertEquals(ProgressionDelta.Increase, capped.delta)
        assertEquals(5, capped.nextLeverageLevel)
        assertEquals(33, capped.nextHoldSeconds)
    }

    @Test
    fun `deload triggers when fatigue signals breach thresholds`() {
        val heuristic = DeloadHeuristic()
        val signals =
            DeloadSignals(
                zeroRirFirstSets = 3,
                globalRepChangePercent = -12.0,
                poorSleepDays = 2,
            )

        assertTrue(heuristic.shouldDeload(signals))

        val noTrigger =
            DeloadSignals(
                zeroRirFirstSets = 1,
                globalRepChangePercent = -4.0,
                poorSleepDays = 0,
            )
        assertFalse(heuristic.shouldDeload(noTrigger))
    }
}
