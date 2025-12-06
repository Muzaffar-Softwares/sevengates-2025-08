package com.sevengates.foundation

import com.sevengates.data.FoundationProgressService
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.BalanceLogDao
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.list
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.checkAll
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based tests for FoundationProgressService.
 *
 * Tests Properties 8-10 from the foundation-stability design document.
 */
@RunWith(RobolectricTestRunner::class)
class FoundationProgressServiceTest {
    private lateinit var service: FoundationProgressService
    private lateinit var preferencesRepository: PreferencesRepository
    private lateinit var balanceLogDao: BalanceLogDao

    @Before
    fun setup() {
        preferencesRepository = mockk(relaxed = true)
        balanceLogDao = mockk(relaxed = true)
        service = FoundationProgressService(preferencesRepository, balanceLogDao)
    }

    /**
     * Property-based test for Streak Calculation.
     *
     * **Feature: foundation-stability, Property 8: Streak Calculation**
     * **Validates: Requirements 5.1, 5.2**
     *
     * *For any* list of epochDays representing completion dates and a "today" epochDay:
     * - If the list contains N consecutive days ending at (today - 1) or today, the streak SHALL equal N
     * - If there is a gap (missing day) in the sequence, the streak SHALL reset to count only
     *   consecutive days from the most recent completion
     */
    @Test
    fun `Property 8 - Streak Calculation - consecutive days increment streak`() =
        runTest {
            // Generator for consecutive completion dates ending at today
            val consecutiveDatesArb =
                Arb.int(1..30).map { streakLength ->
                    val today = 19700L // arbitrary epoch day
                    val dates = (0 until streakLength).map { today - it }
                    Triple(dates, today, streakLength)
                }

            checkAll(100, consecutiveDatesArb) { (dates, today, expectedStreak) ->
                val streak = service.calculateStreak(dates, today)
                streak shouldBe expectedStreak
            }
        }

    @Test
    fun `Property 8 - Streak Calculation - gap resets streak to count from most recent`() =
        runTest {
            // Generator for dates with a gap
            val datesWithGapArb =
                Arb.int(1..10).map { recentStreak ->
                    val today = 19700L
                    // Recent consecutive dates
                    val recentDates = (0 until recentStreak).map { today - it }
                    // Old dates with a gap (at least 2 days gap)
                    val oldDates = (0..5).map { today - recentStreak - 2 - it }
                    Triple(recentDates + oldDates, today, recentStreak)
                }

            checkAll(100, datesWithGapArb) { (dates, today, expectedStreak) ->
                val streak = service.calculateStreak(dates, today)
                streak shouldBe expectedStreak
            }
        }

    @Test
    fun `Property 8 - Streak Calculation - empty list returns zero`() =
        runTest {
            val todayArb = Arb.long(19000L..20000L)

            checkAll(100, todayArb) { today ->
                val streak = service.calculateStreak(emptyList(), today)
                streak shouldBe 0
            }
        }

    @Test
    fun `Property 8 - Streak Calculation - old completion returns zero streak`() =
        runTest {
            // If most recent completion is more than 1 day ago, streak is 0
            val oldDatesArb =
                Arb.int(2..30).map { daysAgo ->
                    val today = 19700L
                    val dates = listOf(today - daysAgo)
                    Pair(dates, today)
                }

            checkAll(100, oldDatesArb) { (dates, today) ->
                val streak = service.calculateStreak(dates, today)
                streak shouldBe 0
            }
        }

    @Test
    fun `Property 8 - Streak Calculation - yesterday completion counts as streak of 1`() =
        runTest {
            val todayArb = Arb.long(19000L..20000L)

            checkAll(100, todayArb) { today ->
                val dates = listOf(today - 1)
                val streak = service.calculateStreak(dates, today)
                streak shouldBe 1
            }
        }

    @Test
    fun `Property 8 - Streak Calculation - streak is bounded by list size`() =
        runTest {
            // For any list of dates, streak cannot exceed list size
            val randomDatesArb =
                Arb.list(Arb.long(19000L..20000L), 0..50).map { dates ->
                    val today = 19700L
                    Pair(dates, today)
                }

            checkAll(100, randomDatesArb) { (dates, today) ->
                val streak = service.calculateStreak(dates, today)
                streak shouldBeGreaterThanOrEqual 0
                streak shouldBeLessThanOrEqual dates.distinct().size
            }
        }

    // ========================================================================
    // Property 9: Level Advancement with Bounds
    // ========================================================================

    /**
     * Property-based test for Level Advancement with Bounds.
     *
     * **Feature: foundation-stability, Property 9: Level Advancement with Bounds**
     * **Validates: Requirements 6.1, 6.3, 6.4**
     *
     * *For any* FoundationCategory and current level:
     * - If level < 3 and consecutiveDaysAtLevel >= 7, `advanceCategoryIfEligible` SHALL increase level by 1
     * - If level == 3, `advanceCategoryIfEligible` SHALL maintain level at 3
     * - The drill returned for a category SHALL always match the user's current level for that category
     */
    @Test
    fun `Property 9 - Level Advancement - shouldAdvance returns true when days at level is 7 or more`() =
        runTest {
            val daysAtLevelArb = Arb.int(7..100)

            checkAll(100, daysAtLevelArb) { daysAtLevel ->
                val shouldAdvance = service.shouldAdvance(daysAtLevel)
                shouldAdvance shouldBe true
            }
        }

    @Test
    fun `Property 9 - Level Advancement - shouldAdvance returns false when days at level is less than 7`() =
        runTest {
            val daysAtLevelArb = Arb.int(0..6)

            checkAll(100, daysAtLevelArb) { daysAtLevel ->
                val shouldAdvance = service.shouldAdvance(daysAtLevel)
                shouldAdvance shouldBe false
            }
        }

    @Test
    fun `Property 9 - Level Advancement - level is bounded between 1 and 3`() =
        runTest {
            // Test that MAX_LEVEL and MIN_LEVEL constants are correct
            FoundationProgressService.MAX_LEVEL shouldBe 3
            FoundationProgressService.MIN_LEVEL shouldBe 1
            FoundationProgressService.DAYS_FOR_ADVANCEMENT shouldBe 7
        }

    // ========================================================================
    // Property 10: Level Regression with Bounds
    // ========================================================================

    /**
     * Property-based test for Level Regression with Bounds.
     *
     * **Feature: foundation-stability, Property 10: Level Regression with Bounds**
     * **Validates: Requirements 7.1, 7.2, 7.3**
     *
     * *For any* FoundationCategory and current level:
     * - If level > 1, `regressCategory` SHALL decrease level by 1 and reset daysAtLevel to 0
     * - If level == 1, `regressCategory` SHALL maintain level at 1
     */
    @Test
    fun `Property 10 - Level Regression - regressing level above 1 decreases by 1`() =
        runTest {
            val levelArb = Arb.int(2..3)

            checkAll(100, levelArb) { currentLevel ->
                val newLevel = service.calculateRegressedLevel(currentLevel)
                newLevel shouldBe currentLevel - 1
            }
        }

    @Test
    fun `Property 10 - Level Regression - regressing level 1 maintains level 1`() =
        runTest {
            val newLevel = service.calculateRegressedLevel(1)
            newLevel shouldBe 1
        }

    @Test
    fun `Property 10 - Level Regression - regressed level is always at least MIN_LEVEL`() =
        runTest {
            val levelArb = Arb.int(1..10)

            checkAll(100, levelArb) { currentLevel ->
                val newLevel = service.calculateRegressedLevel(currentLevel)
                newLevel shouldBeGreaterThanOrEqual FoundationProgressService.MIN_LEVEL
            }
        }

    @Test
    fun `Property 10 - Level Regression - regressed level is always less than or equal to current`() =
        runTest {
            val levelArb = Arb.int(1..10)

            checkAll(100, levelArb) { currentLevel ->
                val newLevel = service.calculateRegressedLevel(currentLevel)
                newLevel shouldBeLessThanOrEqual currentLevel
            }
        }

    // ========================================================================
    // Property 5: Balance Input Validation
    // ========================================================================

    /**
     * Property-based test for Balance Input Validation.
     *
     * **Feature: foundation-stability, Property 5: Balance Input Validation**
     * **Validates: Requirements 3.2**
     *
     * *For any* integer value in the range [0, 300], the balance duration input SHALL be accepted.
     * *For any* integer value outside this range, the input SHALL be rejected.
     */
    @Test
    fun `Property 5 - Balance Input Validation - valid range 0 to 300 is accepted`() =
        runTest {
            val validSecondsArb = Arb.int(0..300)

            checkAll(100, validSecondsArb) { seconds ->
                val isValid = service.isValidBalanceDuration(seconds)
                isValid shouldBe true
            }
        }

    @Test
    fun `Property 5 - Balance Input Validation - negative values are rejected`() =
        runTest {
            val negativeSecondsArb = Arb.int(-1000..-1)

            checkAll(100, negativeSecondsArb) { seconds ->
                val isValid = service.isValidBalanceDuration(seconds)
                isValid shouldBe false
            }
        }

    @Test
    fun `Property 5 - Balance Input Validation - values above 300 are rejected`() =
        runTest {
            val tooHighSecondsArb = Arb.int(301..1000)

            checkAll(100, tooHighSecondsArb) { seconds ->
                val isValid = service.isValidBalanceDuration(seconds)
                isValid shouldBe false
            }
        }

    @Test
    fun `Property 5 - Balance Input Validation - boundary values are correct`() =
        runTest {
            // Test exact boundaries
            service.isValidBalanceDuration(0) shouldBe true
            service.isValidBalanceDuration(300) shouldBe true
            service.isValidBalanceDuration(-1) shouldBe false
            service.isValidBalanceDuration(301) shouldBe false

            // Verify constants
            FoundationProgressService.MIN_BALANCE_SECONDS shouldBe 0
            FoundationProgressService.MAX_BALANCE_SECONDS shouldBe 300
        }
}
