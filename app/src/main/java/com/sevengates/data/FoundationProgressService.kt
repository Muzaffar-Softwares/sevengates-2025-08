package com.sevengates.data

import com.sevengates.db.BalanceLogDao
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import java.time.Clock

/**
 * Service for managing Foundation progress, including:
 * - Streak calculation and tracking
 * - Level advancement and regression
 * - Balance performance logging
 *
 * Requirements: 4.1, 5.1, 6.1
 */
class FoundationProgressService(
    private val preferencesRepository: PreferencesRepository,
    private val balanceLogDao: BalanceLogDao,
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
     * Updates the last completed date and recalculates the streak.
     *
     * Requirements: 4.1, 4.2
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

        // Increment days at level for all categories (only if not already completed today)
        if (lastCompleted != epochDay) {
            val currentDaysAtLevel = preferencesRepository.foundationDaysAtLevelFlow.first()
            FoundationCategory.entries.forEach { category ->
                val currentDays = currentDaysAtLevel[category] ?: 0
                preferencesRepository.saveFoundationDaysAtLevel(category, currentDays + 1)
            }
        }
    }

    /**
     * Checks if a category should advance and advances it if eligible.
     * Advances if consecutiveDaysAtLevel >= 7 and level < 3.
     *
     * Requirements: 6.1, 6.3
     *
     * @param category The category to check for advancement
     * @return true if the category was advanced, false otherwise
     */
    suspend fun advanceCategoryIfEligible(category: FoundationCategory): Boolean {
        val currentProgress = preferencesRepository.foundationProgressFlow.first()
        val currentDaysAtLevel = preferencesRepository.foundationDaysAtLevelFlow.first()

        val currentLevel = currentProgress.levelByCategory[category] ?: 1
        val daysAtLevel = currentDaysAtLevel[category] ?: 0

        return if (shouldAdvance(daysAtLevel) && currentLevel < MAX_LEVEL) {
            val newLevel = (currentLevel + 1).coerceAtMost(MAX_LEVEL)
            preferencesRepository.saveFoundationLevel(category, newLevel)
            preferencesRepository.resetFoundationDaysAtLevel(category)
            true
        } else {
            false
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

    companion object {
        const val MAX_LEVEL = 3
        const val MIN_LEVEL = 1
        const val DAYS_FOR_ADVANCEMENT = 7
        const val MIN_BALANCE_SECONDS = 0
        const val MAX_BALANCE_SECONDS = 300
    }
}
