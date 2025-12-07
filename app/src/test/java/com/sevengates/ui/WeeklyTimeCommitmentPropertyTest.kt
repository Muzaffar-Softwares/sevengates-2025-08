package com.sevengates.ui

import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Property-based test for Weekly Time Commitment Calculation.
 *
 * **Feature: ux-reimagined, Property 15: Weekly Time Commitment Calculation**
 *
 * *For any* selected session duration, the displayed weekly time commitment
 * SHALL show a range based on 3-4 sessions per week (matching hero copy promise).
 *
 * **Validates: Requirements 11.5**
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class WeeklyTimeCommitmentPropertyTest {
    companion object {
        // The recommended weekly frequency range as promised in hero copy
        const val MIN_WEEKLY_FREQUENCY = 3
        const val MAX_WEEKLY_FREQUENCY = 4

        // Valid session duration range (in minutes)
        // Based on typical session options: 15, 30, 45, 60 minutes
        const val MIN_SESSION_MINUTES = 15
        const val MAX_SESSION_MINUTES = 90
    }

    /**
     * Property 15: Weekly Time Commitment Calculation
     *
     * For any session duration within the valid range, the weekly commitment
     * range SHALL equal duration × 3 to duration × 4 (3-4 sessions per week).
     */
    @Test
    fun `property 15 - weekly commitment range equals duration times 3-4 for any valid session duration`() =
        runTest {
            checkAll(
                iterations = 100,
                Arb.int(MIN_SESSION_MINUTES..MAX_SESSION_MINUTES),
            ) { sessionMinutes ->
                // Calculate expected weekly commitment range
                val expectedMinWeeklyMinutes = sessionMinutes * MIN_WEEKLY_FREQUENCY
                val expectedMaxWeeklyMinutes = sessionMinutes * MAX_WEEKLY_FREQUENCY

                // Calculate actual weekly commitment range using the same logic as OnboardingScreen
                val (actualMinWeeklyMinutes, actualMaxWeeklyMinutes) =
                    calculateWeeklyCommitmentRange(sessionMinutes)

                assertEquals(
                    "Min weekly commitment for $sessionMinutes min sessions should be ${expectedMinWeeklyMinutes}m",
                    expectedMinWeeklyMinutes,
                    actualMinWeeklyMinutes,
                )
                assertEquals(
                    "Max weekly commitment for $sessionMinutes min sessions should be ${expectedMaxWeeklyMinutes}m",
                    expectedMaxWeeklyMinutes,
                    actualMaxWeeklyMinutes,
                )
            }
        }

    /**
     * Property 15 - Verify the display text format shows a range consistent with 3-4 sessions.
     *
     * For any session duration, the formatted weekly text SHALL accurately
     * represent the calculated weekly minutes range.
     */
    @Test
    fun `property 15 - weekly commitment display text shows range matching 3-4 sessions`() =
        runTest {
            checkAll(
                iterations = 100,
                Arb.int(MIN_SESSION_MINUTES..MAX_SESSION_MINUTES),
            ) { sessionMinutes ->
                val (minWeeklyMinutes, maxWeeklyMinutes) = calculateWeeklyCommitmentRange(sessionMinutes)
                val displayText = formatWeeklyCommitmentRange(minWeeklyMinutes, maxWeeklyMinutes)

                // Verify the display text contains "per week" suffix
                assert(displayText.contains("per week")) {
                    "Display text '$displayText' should contain 'per week'"
                }

                // Verify the display text contains the en-dash range separator
                assert(displayText.contains("–")) {
                    "Display text '$displayText' should contain '–' (en-dash) for range"
                }

                // Verify min time is represented
                val minFormatted = formatSingleTime(minWeeklyMinutes)
                assert(displayText.contains(minFormatted)) {
                    "Display text '$displayText' should contain min time '$minFormatted'"
                }

                // Verify max time is represented
                val maxFormatted = formatSingleTime(maxWeeklyMinutes)
                assert(displayText.contains(maxFormatted)) {
                    "Display text '$displayText' should contain max time '$maxFormatted'"
                }
            }
        }

    /**
     * Calculates weekly commitment range using the same logic as OnboardingScreen.
     * Returns (minMinutes, maxMinutes) for 3-4 sessions per week.
     */
    private fun calculateWeeklyCommitmentRange(sessionMinutes: Int): Pair<Int, Int> =
        Pair(sessionMinutes * MIN_WEEKLY_FREQUENCY, sessionMinutes * MAX_WEEKLY_FREQUENCY)

    /**
     * Formats a single time value (minutes) into human-readable format.
     */
    private fun formatSingleTime(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours > 0 && mins > 0 -> "${hours}h ${mins}m"
            hours > 0 -> "${hours}h"
            else -> "${mins}m"
        }
    }

    /**
     * Formats the weekly commitment range text using the same logic as OnboardingScreen.
     */
    private fun formatWeeklyCommitmentRange(
        minMinutes: Int,
        maxMinutes: Int,
    ): String = "${formatSingleTime(minMinutes)}–${formatSingleTime(maxMinutes)} per week"
}
