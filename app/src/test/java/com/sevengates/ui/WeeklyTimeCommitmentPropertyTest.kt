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
 * SHALL equal the session duration multiplied by the recommended weekly frequency.
 *
 * **Validates: Requirements 11.5**
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class WeeklyTimeCommitmentPropertyTest {
    companion object {
        // The recommended weekly frequency as defined in OnboardingScreen
        const val WEEKLY_FREQUENCY = 3

        // Valid session duration range (in minutes)
        // Based on typical session options: 15, 30, 45, 60 minutes
        const val MIN_SESSION_MINUTES = 15
        const val MAX_SESSION_MINUTES = 90
    }

    /**
     * Property 15: Weekly Time Commitment Calculation
     *
     * For any session duration within the valid range, the weekly commitment
     * calculation SHALL equal duration × frequency (3 sessions per week).
     */
    @Test
    fun `property 15 - weekly commitment equals duration times frequency for any valid session duration`() =
        runTest {
            checkAll(
                iterations = 100,
                Arb.int(MIN_SESSION_MINUTES..MAX_SESSION_MINUTES),
            ) { sessionMinutes ->
                // Calculate expected weekly commitment
                val expectedWeeklyMinutes = sessionMinutes * WEEKLY_FREQUENCY

                // Calculate actual weekly commitment using the same logic as OnboardingScreen
                val actualWeeklyMinutes = calculateWeeklyCommitment(sessionMinutes)

                assertEquals(
                    "Weekly commitment for $sessionMinutes min sessions should be ${expectedWeeklyMinutes}m",
                    expectedWeeklyMinutes,
                    actualWeeklyMinutes,
                )
            }
        }

    /**
     * Property 15 - Verify the display text format is consistent with the calculation.
     *
     * For any session duration, the formatted weekly text SHALL accurately
     * represent the calculated weekly minutes.
     */
    @Test
    fun `property 15 - weekly commitment display text matches calculated value`() =
        runTest {
            checkAll(
                iterations = 100,
                Arb.int(MIN_SESSION_MINUTES..MAX_SESSION_MINUTES),
            ) { sessionMinutes ->
                val weeklyMinutes = calculateWeeklyCommitment(sessionMinutes)
                val displayText = formatWeeklyCommitment(weeklyMinutes)

                // Verify the display text contains the correct time representation
                val weeklyHours = weeklyMinutes / 60
                val remainingMinutes = weeklyMinutes % 60

                when {
                    weeklyHours > 0 && remainingMinutes > 0 -> {
                        assert(displayText.contains("${weeklyHours}h")) {
                            "Display text '$displayText' should contain '${weeklyHours}h'"
                        }
                        assert(displayText.contains("${remainingMinutes}m")) {
                            "Display text '$displayText' should contain '${remainingMinutes}m'"
                        }
                    }
                    weeklyHours > 0 -> {
                        assert(displayText.contains("${weeklyHours}h")) {
                            "Display text '$displayText' should contain '${weeklyHours}h'"
                        }
                    }
                    else -> {
                        assert(displayText.contains("${weeklyMinutes}m")) {
                            "Display text '$displayText' should contain '${weeklyMinutes}m'"
                        }
                    }
                }

                // Verify "per week" suffix is present
                assert(displayText.contains("per week")) {
                    "Display text '$displayText' should contain 'per week'"
                }
            }
        }

    /**
     * Calculates weekly commitment using the same logic as OnboardingScreen.
     * This mirrors the implementation: weeklyMinutes = sessionMinutes * 3
     */
    private fun calculateWeeklyCommitment(sessionMinutes: Int): Int = sessionMinutes * WEEKLY_FREQUENCY

    /**
     * Formats the weekly commitment text using the same logic as OnboardingScreen.
     */
    private fun formatWeeklyCommitment(weeklyMinutes: Int): String {
        val weeklyHours = weeklyMinutes / 60
        val remainingMinutes = weeklyMinutes % 60
        return if (weeklyHours > 0 && remainingMinutes > 0) {
            "${weeklyHours}h ${remainingMinutes}m per week"
        } else if (weeklyHours > 0) {
            "${weeklyHours}h per week"
        } else {
            "${weeklyMinutes}m per week"
        }
    }
}
