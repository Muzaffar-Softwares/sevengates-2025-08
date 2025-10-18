package com.sevengates.domain.logger

import kotlin.math.ceil

object SetAdviceCalculator {
    fun evaluate(
        reps: Int,
        rir: Int?,
        repRangeLow: Int,
        repRangeHigh: Int,
        isFinalSet: Boolean,
    ): SetAdvice? {
        if (rir == null) return null
        val mid = ceil((repRangeLow + repRangeHigh) / 2.0).toInt()
        val advice =
            when {
                reps >= repRangeHigh && rir >= 2 ->
                    if (isFinalSet) SetAdvice.ScheduleUp else SetAdvice.AddWeightNow
                reps >= mid && reps < repRangeHigh && rir in 1..2 -> SetAdvice.KeepWeightAddReps
                reps < repRangeLow || rir <= 0 -> SetAdvice.ReduceWeight
                else -> SetAdvice.Maintain
            }
        return advice
    }
}
