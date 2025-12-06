package com.sevengates.data

import com.sevengates.db.BalanceLogDao
import com.sevengates.db.CarryLogDao
import com.sevengates.db.CarryLogEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.Clock

/**
 * Service for managing Foundation progress, including:
 * - Streak calculation and tracking
 * - Level advancement and regression
 * - Balance performance logging
 * - Carry performance logging
 *
 * Requirements: 4.1, 5.1, 5.2, 5.3, 6.1
 */
@Suppress("TooManyFunctions") // Service class with cohesive Foundation-related functions
class FoundationProgressService(
    private val preferencesRepository: PreferencesRepository,
    private val balanceLogDao: BalanceLogDao,
    private val carryLogDao: CarryLogDao,
    @Suppress("unused") private val clock: Clock = Clock.systemDefaultZone(),
) {
    /**
     * Flow of the current Foundation progress state.
     * Combines level data, streak, and last completed date.
     */
    val progressFlow: Flow<FoundationProgress> = preferencesRepository.foundationProgressFlow

    /**
     * Flow of days at current level per category (for advancement tracking).
     */
    val daysAtLevelFlow: Flow<Map<FoundationCategory, Int>> =
        preferencesRepository.foundationDaysAtLevelFlow

    /**
     * Combined flow of progress and days at level for UI consumption.
     */
    val fullProgressFlow: Flow<Pair<FoundationProgress, Map<FoundationCategory, Int>>> =
        combine(progressFlow, daysAtLevelFlow) { progress, daysAtLevel ->
            progress to daysAtLevel
        }

    /**
     * Calculates the current streak based on completion dates.
     *
     * Requirements: 5.1, 5.2
     *
     * @param completionDates List of epochDays when Foundation was completed, sorted descending
     * @param today The current epochDay
     * @return The streak count (consecutive days ending at today or yesterday)
     */
    @Suppress("ReturnCount")
    fun calculateStreak(
        completionDates: List<Long>,
        today: Long,
    ): Int {
        if (completionDates.isEmpty()) return 0

        val sortedDates = completionDates.sortedDescending().distinct()
        val mostRecent = sortedDates.first()

        // Streak only counts if most recent completion is today or yesterday
        if (mostRecent < today - 1) return 0

        var streak = 0
        var expectedDay = mostRecent

        for (date in sortedDates) {
            if (date == expectedDay) {
                streak++
                expectedDay--
            } else if (date < expectedDay) {
                // Gap found - streak ends
                break
            }
            // date > expectedDay means duplicate or future date, skip
        }

        return streak
    }

    /**
     * Marks the Foundation as complete for the given day.
     * Updates the last completed date, recalculates the streak, increments daysAtLevel
     * for eligible categories, and triggers automatic level advancement.
     *
     * Requirements: 1.1, 2.1, 2.2, 2.3, 4.1, 4.2
     *
     * @param epochDay The epoch day when Foundation was completed
     */
    suspend fun markComplete(epochDay: Long) {
        // Get current progress to calculate new streak
        val currentProgress = preferencesRepository.foundationProgressFlow.first()

        // Build completion history including the new completion
        val lastCompleted = currentProgress.lastCompletedDate
        val previousStreak = currentProgress.streakDays

        // Calculate new streak based on whether this is a consecutive day
        val newStreak =
            when {
                lastCompleted == null -> 1 // First completion
                lastCompleted == epochDay -> previousStreak // Same day, no change
                lastCompleted == epochDay - 1 -> previousStreak + 1 // Consecutive day
                else -> 1 // Gap in completion, reset streak
            }

        // Persist the completion date and streak
        preferencesRepository.saveFoundationLastCompleted(epochDay)
        preferencesRepository.saveFoundationStreak(newStreak)

        // Handle same-day completion: don't double-increment daysAtLevel
        if (lastCompleted == epochDay) {
            return
        }

        // Increment days at level for each category based on category-specific rules
        val currentDaysAtLevel = preferencesRepository.foundationDaysAtLevelFlow.first()

        FoundationCategory.entries.forEach { category ->
            val shouldIncrementDays = shouldIncrementDaysAtLevel(category, epochDay, currentProgress)
            if (shouldIncrementDays) {
                val currentDays = currentDaysAtLevel[category] ?: 0
                preferencesRepository.saveFoundationDaysAtLevel(category, currentDays + 1)
            }
        }

        // After incrementing daysAtLevel, check each category for advancement eligibility
        // Requirements: 1.1, 2.3 - advance all eligible categories in a single completion event
        FoundationCategory.entries.forEach { category ->
            advanceCategoryIfEligible(category)
        }
    }

    /**
     * Determines if daysAtLevel should be incremented for a category.
     * For Balance: only increment if today's balance log meets the level target.
     * For other categories: always increment on completion.
     *
     * Requirements: 4.2, 4.3
     *
     * @param category The category to check
     * @param epochDay The epoch day of completion
     * @param currentProgress The current Foundation progress state
     * @return true if daysAtLevel should be incremented, false otherwise
     */
    private suspend fun shouldIncrementDaysAtLevel(
        category: FoundationCategory,
        epochDay: Long,
        currentProgress: FoundationProgress,
    ): Boolean {
        return when (category) {
            FoundationCategory.BALANCE -> {
                // For Balance: only count days where both legs meet target
                val balanceLog = balanceLogDao.getLogForDay(epochDay)
                if (balanceLog != null) {
                    val currentLevel = currentProgress.levelByCategory[category] ?: 1
                    isBalanceSuccessful(balanceLog.leftSeconds, balanceLog.rightSeconds, currentLevel)
                } else {
                    // No balance log for today - don't count toward advancement
                    false
                }
            }
            // For all other categories: increment on completion
            else -> true
        }
    }

    /**
     * Checks if a category should advance and advances it if eligible.
     * Advances if consecutiveDaysAtLevel >= 7 and level < 3.
     * For Carries: stores baseline when advancing L1→L2, validates weight for L2→L3.
     *
     * Requirements: 6.1, 6.2, 6.3, 6.4
     *
     * @param category The category to check for advancement
     * @return true if the category was advanced, false otherwise
     */
    @Suppress("ReturnCount")
    suspend fun advanceCategoryIfEligible(category: FoundationCategory): Boolean {
        val currentProgress = preferencesRepository.foundationProgressFlow.first()
        val currentDaysAtLevel = preferencesRepository.foundationDaysAtLevelFlow.first()

        val currentLevel = currentProgress.levelByCategory[category] ?: 1
        val daysAtLevel = currentDaysAtLevel[category] ?: 0

        if (!shouldAdvance(daysAtLevel) || currentLevel >= MAX_LEVEL) {
            return false
        }

        // Special handling for Carries category
        if (category == FoundationCategory.CARRIES) {
            return advanceCarriesIfEligible(currentLevel)
        }

        // Standard advancement for other categories
        val newLevel = (currentLevel + 1).coerceAtMost(MAX_LEVEL)
        preferencesRepository.saveFoundationLevel(category, newLevel)
        preferencesRepository.resetFoundationDaysAtLevel(category)
        return true
    }

    /**
     * Handles Carries-specific advancement logic.
     * L1→L2: Stores baseline weight from logs (if any)
     * L2→L3: Validates weight against baseline (if baseline exists)
     *
     * Requirements: 6.1, 6.2, 6.3, 6.4
     *
     * @param currentLevel The current Carries level
     * @return true if advancement occurred, false otherwise
     */
    @Suppress("ReturnCount")
    private suspend fun advanceCarriesIfEligible(currentLevel: Int): Boolean {
        when (currentLevel) {
            1 -> {
                // L1→L2: Store baseline and advance
                calculateAndStoreCarryBaseline()
                preferencesRepository.saveFoundationLevel(FoundationCategory.CARRIES, 2)
                preferencesRepository.resetFoundationDaysAtLevel(FoundationCategory.CARRIES)
                return true
            }
            2 -> {
                // L2→L3: Check weight validation
                val baseline = getCarryBaselineForLevel(1)
                val recentLogs = carryLogDao.getRecentLogs(limit = 7)

                // Fallback: if no weight logs, advance based on completion count alone
                if (recentLogs.isEmpty()) {
                    preferencesRepository.saveFoundationLevel(FoundationCategory.CARRIES, 3)
                    preferencesRepository.resetFoundationDaysAtLevel(FoundationCategory.CARRIES)
                    return true
                }

                // Check if average weight meets L3 criteria
                val averageWeight = recentLogs.map { it.weightLbs }.average().toInt()
                if (isCarrySuccessful(averageWeight, baseline, currentLevel)) {
                    preferencesRepository.saveFoundationLevel(FoundationCategory.CARRIES, 3)
                    preferencesRepository.resetFoundationDaysAtLevel(FoundationCategory.CARRIES)
                    return true
                }

                // Weight validation failed - don't advance
                return false
            }
            else -> return false // Already at max level
        }
    }

    /**
     * Determines if advancement should occur based on consecutive days at level.
     *
     * @param consecutiveDaysAtLevel Number of consecutive days at the current level
     * @return true if advancement criteria is met (>= 7 days)
     */
    fun shouldAdvance(consecutiveDaysAtLevel: Int): Boolean = consecutiveDaysAtLevel >= DAYS_FOR_ADVANCEMENT

    /**
     * Regresses a category's level by 1 (minimum level 1) and resets days at level to 0.
     *
     * Requirements: 7.1, 7.2, 7.3
     *
     * @param category The category to regress
     */
    suspend fun regressCategory(category: FoundationCategory) {
        val currentProgress = preferencesRepository.foundationProgressFlow.first()
        val currentLevel = currentProgress.levelByCategory[category] ?: 1

        if (currentLevel > MIN_LEVEL) {
            val newLevel = (currentLevel - 1).coerceAtLeast(MIN_LEVEL)
            preferencesRepository.saveFoundationLevel(category, newLevel)
        }
        // Always reset days at level when regressing (even if already at min level)
        preferencesRepository.resetFoundationDaysAtLevel(category)
    }

    /**
     * Pure function to calculate the new level after regression.
     * Used for property testing.
     *
     * @param currentLevel The current level (1-3)
     * @return The new level after regression (minimum 1)
     */
    fun calculateRegressedLevel(currentLevel: Int): Int = (currentLevel - 1).coerceAtLeast(MIN_LEVEL)

    /**
     * Logs balance performance for a given day.
     * Validates input range [0, 300] seconds per leg.
     *
     * Requirements: 3.1, 3.2, 3.3
     *
     * @param leftSeconds Duration held on left leg (0-300 seconds)
     * @param rightSeconds Duration held on right leg (0-300 seconds)
     * @param epochDay The epoch day when the balance drill was performed
     * @throws IllegalArgumentException if input values are outside valid range
     */
    suspend fun logBalancePerformance(
        leftSeconds: Int,
        rightSeconds: Int,
        epochDay: Long,
    ) {
        require(isValidBalanceDuration(leftSeconds)) {
            "Left leg duration must be between $MIN_BALANCE_SECONDS and $MAX_BALANCE_SECONDS seconds"
        }
        require(isValidBalanceDuration(rightSeconds)) {
            "Right leg duration must be between $MIN_BALANCE_SECONDS and $MAX_BALANCE_SECONDS seconds"
        }

        val entry =
            com.sevengates.db.BalanceLogEntity(
                epochDay = epochDay,
                leftSeconds = leftSeconds,
                rightSeconds = rightSeconds,
            )
        balanceLogDao.upsert(entry)
    }

    /**
     * Validates if a balance duration is within the acceptable range.
     *
     * @param seconds The duration in seconds to validate
     * @return true if the duration is valid (0-300 seconds), false otherwise
     */
    fun isValidBalanceDuration(seconds: Int): Boolean = seconds in MIN_BALANCE_SECONDS..MAX_BALANCE_SECONDS

    /**
     * Logs carry performance for a given day.
     * Validates input range [0, 500] pounds.
     *
     * Requirements: 5.2, 5.3
     *
     * @param weightLbs Total weight carried in pounds (0-500)
     * @param epochDay The epoch day when the carry drill was performed
     * @throws IllegalArgumentException if weight is outside valid range
     */
    suspend fun logCarryPerformance(
        weightLbs: Int,
        epochDay: Long,
    ) {
        require(isValidCarryWeight(weightLbs)) {
            "Carry weight must be between $MIN_CARRY_WEIGHT_LBS and $MAX_CARRY_WEIGHT_LBS pounds"
        }

        val entry = CarryLogEntity(epochDay = epochDay, weightLbs = weightLbs)
        carryLogDao.upsert(entry)
    }

    /**
     * Validates if a carry weight is within the acceptable range.
     *
     * @param weightLbs The weight in pounds to validate
     * @return true if the weight is valid (0-500 pounds), false otherwise
     */
    fun isValidCarryWeight(weightLbs: Int): Boolean = weightLbs in MIN_CARRY_WEIGHT_LBS..MAX_CARRY_WEIGHT_LBS

    /**
     * Returns the Balance target duration (in seconds per leg) for a given level.
     *
     * Requirements: 4.1
     *
     * @param level The current level (1-3)
     * @return Target duration in seconds (30 for L1/L2, 45 for L3)
     */
    fun getBalanceTargetForLevel(level: Int): Int =
        when (level) {
            1, 2 -> BALANCE_TARGET_L1_L2
            3 -> BALANCE_TARGET_L3
            else -> BALANCE_TARGET_L1_L2 // Default to L1/L2 target for invalid levels
        }

    /**
     * Determines if a Balance drill was successful based on logged durations and level target.
     *
     * Requirements: 4.2, 4.3
     *
     * @param leftSeconds Duration held on left leg (in seconds)
     * @param rightSeconds Duration held on right leg (in seconds)
     * @param level The current level (1-3)
     * @return true if both legs meet or exceed the level target, false otherwise
     */
    fun isBalanceSuccessful(
        leftSeconds: Int,
        rightSeconds: Int,
        level: Int,
    ): Boolean {
        val target = getBalanceTargetForLevel(level)
        return leftSeconds >= target && rightSeconds >= target
    }

    /**
     * Gets the carry baseline weight for a given level.
     * Currently only L1 baseline is tracked (stored when advancing from L1 to L2).
     *
     * Requirements: 6.1
     *
     * @param level The level to get baseline for (only level 1 is supported)
     * @return The baseline weight in pounds, or null if not set
     */
    suspend fun getCarryBaselineForLevel(level: Int): Int? {
        return when (level) {
            1 -> preferencesRepository.carryL1BaselineFlow.first()
            else -> null // Only L1 baseline is tracked
        }
    }

    /**
     * Determines if a Carry drill meets the advancement criteria for L3.
     * For L2→L3 advancement, the weight must be at least 120% of the L1 baseline.
     * If no baseline is set, advancement is allowed (fallback to completion-only).
     *
     * Requirements: 6.3, 6.4
     *
     * @param weightLbs The current carry weight in pounds
     * @param baselineLbs The L1 baseline weight in pounds, or null if not set
     * @param level The current level (used to determine validation rules)
     * @return true if the weight meets advancement criteria, false otherwise
     */
    fun isCarrySuccessful(
        weightLbs: Int,
        baselineLbs: Int?,
        level: Int,
    ): Boolean {
        // For L1 and L2, any valid weight is successful (no weight validation)
        // For L3 advancement (from L2), check against baseline
        return when {
            level < 2 -> true // L1: no weight validation needed
            level == 2 && baselineLbs == null -> true // L2→L3: no baseline, fallback to completion-only
            level == 2 && baselineLbs != null -> {
                // L2→L3: weight must be >= 120% of L1 baseline
                val threshold = (baselineLbs * CARRY_L3_WEIGHT_MULTIPLIER).toInt()
                weightLbs >= threshold
            }
            else -> true // L3: already at max, no validation needed
        }
    }

    /**
     * Calculates and stores the L1 baseline when advancing from L1 to L2.
     * The baseline is the average weight from all carry logs.
     *
     * Requirements: 6.1, 6.2
     *
     * @return The calculated baseline weight, or null if no logs exist
     */
    suspend fun calculateAndStoreCarryBaseline(): Int? {
        val recentLogs = carryLogDao.getRecentLogs(limit = 100)
        if (recentLogs.isEmpty()) return null

        val averageWeight = recentLogs.map { it.weightLbs }.average().toInt()
        preferencesRepository.saveCarryL1Baseline(averageWeight)
        return averageWeight
    }

    companion object {
        const val MAX_LEVEL = 3
        const val MIN_LEVEL = 1
        const val DAYS_FOR_ADVANCEMENT = 7
        const val MIN_BALANCE_SECONDS = 0
        const val MAX_BALANCE_SECONDS = 300
        const val MIN_CARRY_WEIGHT_LBS = 0
        const val MAX_CARRY_WEIGHT_LBS = 500
        const val BALANCE_TARGET_L1_L2 = 30
        const val BALANCE_TARGET_L3 = 45
        const val CARRY_L3_WEIGHT_MULTIPLIER = 1.2 // 120% of L1 baseline for L3 advancement
    }
}
