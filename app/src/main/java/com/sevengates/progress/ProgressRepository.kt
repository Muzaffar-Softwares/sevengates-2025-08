package com.sevengates.progress

import com.sevengates.db.SessionDao
import com.sevengates.db.StrengthSet
import com.sevengates.db.StrengthSetDao
import java.time.Clock
import java.time.LocalDate
import kotlin.math.max
import kotlin.math.round

data class ProgressKpiSummary(
    val workoutsPerWeek: Float,
    val workoutsTargetMet: Boolean,
    val totalSetsPerWeek: Float,
    val totalSetsTargetMet: Boolean,
    val meanRir: Float?,
    val meanRirTargetMet: Boolean,
)

data class OneRmEstimate(
    val exercise: String,
    val estimateKg: Float,
)

data class ProgressDashboardData(
    val workoutsPerWeek: Float,
    val workoutsTarget: Float,
    val workoutsTargetMet: Boolean,
    val totalSetsPerWeek: Float,
    val totalSetsTargetRange: ClosedFloatingPointRange<Float>,
    val totalSetsTargetMet: Boolean,
    val meanRir: Float?,
    val meanRirTargetRange: ClosedFloatingPointRange<Float>,
    val meanRirTargetMet: Boolean,
    val rirBuckets: Map<String, Int>,
    val oneRmEstimates: List<OneRmEstimate>,
    val kpiSummary: ProgressKpiSummary,
)

class ProgressRepository(
    private val sessionDao: SessionDao,
    private val strengthSetDao: StrengthSetDao,
    private val clock: Clock = Clock.systemUTC(),
) {
    fun loadDashboard(): ProgressDashboardData {
        val today = LocalDate.now(clock)
        val lookbackStart = today.minusDays(DAYS_LOOKBACK)
        val sessions = sessionDao.findSince(lookbackStart.toEpochDay())
        val sessionIds = sessions.map { it.id }.filter { it > 0 }
        val sets = if (sessionIds.isEmpty()) emptyList() else strengthSetDao.getBySessionIds(sessionIds)

        val workoutsPerWeek = computeWorkoutsPerWeek(sessions.size)
        val workoutsTargetMet = workoutsPerWeek >= WORKOUT_TARGET

        val totalSetsPerWeek = computeTotalSetsPerWeek(sets.size)
        val totalSetsTargetMet = totalSetsPerWeek in SETS_TARGET_RANGE

        val meanRir = computeMeanRir(sets)
        val meanRirTargetMet = meanRir?.let { it in RIR_TARGET_RANGE } ?: false

        val rirBuckets = computeRirBuckets(sets)
        val estimates = computeTopOneRmEstimates(sets)

        val summary =
            ProgressKpiSummary(
                workoutsPerWeek = workoutsPerWeek,
                workoutsTargetMet = workoutsTargetMet,
                totalSetsPerWeek = totalSetsPerWeek,
                totalSetsTargetMet = totalSetsTargetMet,
                meanRir = meanRir,
                meanRirTargetMet = meanRirTargetMet,
            )

        return ProgressDashboardData(
            workoutsPerWeek = workoutsPerWeek,
            workoutsTarget = WORKOUT_TARGET,
            workoutsTargetMet = workoutsTargetMet,
            totalSetsPerWeek = totalSetsPerWeek,
            totalSetsTargetRange = SETS_TARGET_RANGE,
            totalSetsTargetMet = totalSetsTargetMet,
            meanRir = meanRir,
            meanRirTargetRange = RIR_TARGET_RANGE,
            meanRirTargetMet = meanRirTargetMet,
            rirBuckets = rirBuckets,
            oneRmEstimates = estimates,
            kpiSummary = summary,
        )
    }

    private fun computeWorkoutsPerWeek(sessionCount: Int): Float {
        return if (sessionCount == 0) 0f else sessionCount.toFloat() / LOOKBACK_WEEKS
    }

    private fun computeTotalSetsPerWeek(totalSets: Int): Float {
        return if (totalSets == 0) 0f else totalSets.toFloat() / LOOKBACK_WEEKS
    }

    private fun computeMeanRir(sets: List<StrengthSet>): Float? {
        val rirValues = sets.mapNotNull { it.rir?.toFloat() }
        if (rirValues.isEmpty()) return null
        return (rirValues.sum() / rirValues.size).let { ((round(it * 10f)) / 10f) }
    }

    private fun computeRirBuckets(sets: List<StrengthSet>): Map<String, Int> {
        if (sets.isEmpty()) return emptyMap()
        val buckets =
            mutableMapOf(
                "0" to 0,
                "1" to 0,
                "2" to 0,
                "3+" to 0,
            )
        sets.mapNotNull { it.rir }.forEach { rirValue ->
            when {
                rirValue <= 0 -> buckets.compute("0") { _, current -> (current ?: 0) + 1 }
                rirValue == 1 -> buckets.compute("1") { _, current -> (current ?: 0) + 1 }
                rirValue == 2 -> buckets.compute("2") { _, current -> (current ?: 0) + 1 }
                else -> buckets.compute("3+") { _, current -> (current ?: 0) + 1 }
            }
        }
        return buckets
    }

    private fun computeTopOneRmEstimates(sets: List<StrengthSet>): List<OneRmEstimate> {
        if (sets.isEmpty()) return emptyList()
        return sets
            .filter { it.reps > 0 }
            .groupBy { it.exercise }
            .mapNotNull { (exercise, exerciseSets) ->
                val best =
                    exerciseSets
                        .map { estimateOneRm(it.weightKg, it.reps) }
                        .maxOrNull() ?: return@mapNotNull null
                OneRmEstimate(
                    exercise = exercise,
                    estimateKg = ((round(best * 10f)) / 10f),
                )
            }
            .sortedByDescending { it.estimateKg }
            .take(3)
    }

    private fun estimateOneRm(
        weightKg: Float,
        reps: Int,
    ): Float {
        val safeReps = max(1, reps)
        return weightKg * (1f + safeReps / 30f)
    }

    companion object {
        private const val LOOKBACK_WEEKS = 4f
        private const val DAYS_LOOKBACK = 27L
        private const val WORKOUT_TARGET = 3f
        private val SETS_TARGET_RANGE = 18f..30f
        private val RIR_TARGET_RANGE = 1f..2f
    }
}
