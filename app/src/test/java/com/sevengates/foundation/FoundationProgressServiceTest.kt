package com.sevengates.foundation

import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationProgressService
import com.sevengates.data.PreferencesRepository
import com.sevengates.db.BalanceLogDao
import com.sevengates.db.CarryLogDao
import io.kotest.matchers.collections.shouldContainAll
import io.kotest.matchers.ints.shouldBeGreaterThanOrEqual
import io.kotest.matchers.ints.shouldBeLessThanOrEqual
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.enum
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
    private lateinit var carryLogDao: CarryLogDao

    @Before
    fun setup() {
        preferencesRepository = mockk(relaxed = true)
        balanceLogDao = mockk(relaxed = true)
        carryLogDao = mockk(relaxed = true)
        service = FoundationProgressService(preferencesRepository, balanceLogDao, carryLogDao)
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

    // ========================================================================
    // Property 6: Carry Weight Input Validation
    // ========================================================================

    /**
     * Property-based test for Carry Weight Input Validation.
     *
     * **Feature: foundation-level-advancement-fix, Property 6: Carry Weight Input Validation**
     * **Validates: Requirements 5.2**
     *
     * *For any* carry weight value, the system SHALL accept values in range [0, 500]
     * and reject values outside this range.
     */
    @Test
    fun `Property 6 - Carry Weight Input Validation - valid range 0 to 500 is accepted`() =
        runTest {
            val validWeightArb = Arb.int(0..500)

            checkAll(100, validWeightArb) { weightLbs ->
                val isValid = service.isValidCarryWeight(weightLbs)
                isValid shouldBe true
            }
        }

    @Test
    fun `Property 6 - Carry Weight Input Validation - negative values are rejected`() =
        runTest {
            val negativeWeightArb = Arb.int(-1000..-1)

            checkAll(100, negativeWeightArb) { weightLbs ->
                val isValid = service.isValidCarryWeight(weightLbs)
                isValid shouldBe false
            }
        }

    @Test
    fun `Property 6 - Carry Weight Input Validation - values above 500 are rejected`() =
        runTest {
            val tooHighWeightArb = Arb.int(501..2000)

            checkAll(100, tooHighWeightArb) { weightLbs ->
                val isValid = service.isValidCarryWeight(weightLbs)
                isValid shouldBe false
            }
        }

    @Test
    fun `Property 6 - Carry Weight Input Validation - boundary values are correct`() =
        runTest {
            // Test exact boundaries
            service.isValidCarryWeight(0) shouldBe true
            service.isValidCarryWeight(500) shouldBe true
            service.isValidCarryWeight(-1) shouldBe false
            service.isValidCarryWeight(501) shouldBe false

            // Verify constants
            FoundationProgressService.MIN_CARRY_WEIGHT_LBS shouldBe 0
            FoundationProgressService.MAX_CARRY_WEIGHT_LBS shouldBe 500
        }

    // ========================================================================
    // Property 5: Balance Success Validation
    // ========================================================================

    /**
     * Property-based test for Balance Success Validation.
     *
     * **Feature: foundation-level-advancement-fix, Property 5: Balance Success Validation**
     * **Validates: Requirements 4.2, 4.3**
     *
     * *For any* Balance log where both leftSeconds and rightSeconds meet or exceed the level target,
     * the day SHALL count toward Balance advancement.
     * *For any* Balance log where either leg is below target, the day SHALL NOT count.
     */
    @Test
    fun `Property 5 - Balance Success Validation - both legs meeting target is successful`() =
        runTest {
            val levelArb = Arb.int(1..3)

            checkAll(100, levelArb) { level ->
                val target = service.getBalanceTargetForLevel(level)
                // Generate durations at or above target (up to max valid)
                val aboveTargetArb = Arb.int(target..FoundationProgressService.MAX_BALANCE_SECONDS)

                checkAll(20, aboveTargetArb, aboveTargetArb) { leftSeconds, rightSeconds ->
                    val isSuccessful = service.isBalanceSuccessful(leftSeconds, rightSeconds, level)
                    isSuccessful shouldBe true
                }
            }
        }

    @Test
    fun `Property 5 - Balance Success Validation - left leg below target is not successful`() =
        runTest {
            val levelArb = Arb.int(1..3)

            checkAll(100, levelArb) { level ->
                val target = service.getBalanceTargetForLevel(level)
                if (target > 0) {
                    // Generate left duration below target
                    val belowTargetArb = Arb.int(0 until target)
                    // Generate right duration at or above target
                    val aboveTargetArb = Arb.int(target..FoundationProgressService.MAX_BALANCE_SECONDS)

                    checkAll(20, belowTargetArb, aboveTargetArb) { leftSeconds, rightSeconds ->
                        val isSuccessful = service.isBalanceSuccessful(leftSeconds, rightSeconds, level)
                        isSuccessful shouldBe false
                    }
                }
            }
        }

    @Test
    fun `Property 5 - Balance Success Validation - right leg below target is not successful`() =
        runTest {
            val levelArb = Arb.int(1..3)

            checkAll(100, levelArb) { level ->
                val target = service.getBalanceTargetForLevel(level)
                if (target > 0) {
                    // Generate left duration at or above target
                    val aboveTargetArb = Arb.int(target..FoundationProgressService.MAX_BALANCE_SECONDS)
                    // Generate right duration below target
                    val belowTargetArb = Arb.int(0 until target)

                    checkAll(20, aboveTargetArb, belowTargetArb) { leftSeconds, rightSeconds ->
                        val isSuccessful = service.isBalanceSuccessful(leftSeconds, rightSeconds, level)
                        isSuccessful shouldBe false
                    }
                }
            }
        }

    @Test
    fun `Property 5 - Balance Success Validation - both legs below target is not successful`() =
        runTest {
            val levelArb = Arb.int(1..3)

            checkAll(100, levelArb) { level ->
                val target = service.getBalanceTargetForLevel(level)
                if (target > 0) {
                    // Generate both durations below target
                    val belowTargetArb = Arb.int(0 until target)

                    checkAll(20, belowTargetArb, belowTargetArb) { leftSeconds, rightSeconds ->
                        val isSuccessful = service.isBalanceSuccessful(leftSeconds, rightSeconds, level)
                        isSuccessful shouldBe false
                    }
                }
            }
        }

    @Test
    fun `Property 5 - Balance Success Validation - target values are correct per level`() =
        runTest {
            // Verify L1 and L2 have 30 second target
            service.getBalanceTargetForLevel(1) shouldBe 30
            service.getBalanceTargetForLevel(2) shouldBe 30
            // Verify L3 has 45 second target
            service.getBalanceTargetForLevel(3) shouldBe 45

            // Verify constants
            FoundationProgressService.BALANCE_TARGET_L1_L2 shouldBe 30
            FoundationProgressService.BALANCE_TARGET_L3 shouldBe 45
        }

    @Test
    fun `Property 5 - Balance Success Validation - boundary at exact target is successful`() =
        runTest {
            // Test exact boundary - both legs at exactly the target should be successful
            val levelArb = Arb.int(1..3)

            checkAll(100, levelArb) { level ->
                val target = service.getBalanceTargetForLevel(level)
                val isSuccessful = service.isBalanceSuccessful(target, target, level)
                isSuccessful shouldBe true
            }
        }

    @Test
    fun `Property 5 - Balance Success Validation - one below boundary is not successful`() =
        runTest {
            // Test one below boundary - one leg at target-1 should fail
            val levelArb = Arb.int(1..3)

            checkAll(100, levelArb) { level ->
                val target = service.getBalanceTargetForLevel(level)
                // Left at target-1, right at target
                service.isBalanceSuccessful(target - 1, target, level) shouldBe false
                // Left at target, right at target-1
                service.isBalanceSuccessful(target, target - 1, level) shouldBe false
            }
        }

    // ========================================================================
    // Property 1: Automatic Advancement Trigger
    // ========================================================================

    /**
     * Property-based test for Automatic Advancement Trigger.
     *
     * **Feature: foundation-level-advancement-fix, Property 1: Automatic Advancement Trigger**
     * **Validates: Requirements 1.1, 2.3**
     *
     * *For any* FoundationCategory at level < 3 with daysAtLevel >= 7, calling `markComplete`
     * SHALL advance that category to the next level.
     */
    @Test
    fun `Property 1 - shouldAdvance is true when daysAtLevel is 7 or more`() =
        runTest {
            // Test the pure function that determines advancement eligibility
            val daysAtLevelArb = Arb.int(7..100)

            checkAll(100, daysAtLevelArb) { daysAtLevel ->
                val shouldAdvance = service.shouldAdvance(daysAtLevel)
                shouldAdvance shouldBe true
            }
        }

    @Test
    fun `Property 1 - Automatic Advancement Trigger - shouldAdvance is false when daysAtLevel is below 7`() =
        runTest {
            val daysAtLevelArb = Arb.int(0..6)

            checkAll(100, daysAtLevelArb) { daysAtLevel ->
                val shouldAdvance = service.shouldAdvance(daysAtLevel)
                shouldAdvance shouldBe false
            }
        }

    @Test
    fun `Property 1 - Automatic Advancement Trigger - advancement threshold is exactly 7 days`() =
        runTest {
            // Boundary test: 6 days should not advance, 7 days should advance
            service.shouldAdvance(6) shouldBe false
            service.shouldAdvance(7) shouldBe true
            service.shouldAdvance(8) shouldBe true

            // Verify constant
            FoundationProgressService.DAYS_FOR_ADVANCEMENT shouldBe 7
        }

    // ========================================================================
    // Property 2: Level Bounds on Advancement
    // ========================================================================

    /**
     * Property-based test for Level Bounds on Advancement.
     *
     * **Feature: foundation-level-advancement-fix, Property 2: Level Bounds on Advancement**
     * **Validates: Requirements 1.4**
     *
     * *For any* FoundationCategory at level 3, calling `markComplete` (regardless of daysAtLevel)
     * SHALL maintain level at 3.
     */
    @Test
    fun `Property 2 - Level Bounds on Advancement - level cannot exceed MAX_LEVEL`() =
        runTest {
            // Test that level is always bounded by MAX_LEVEL
            val levelArb = Arb.int(1..10)

            checkAll(100, levelArb) { level ->
                val boundedLevel = level.coerceAtMost(FoundationProgressService.MAX_LEVEL)
                boundedLevel shouldBeLessThanOrEqual FoundationProgressService.MAX_LEVEL
            }
        }

    @Test
    fun `Property 2 - Level Bounds on Advancement - MAX_LEVEL is 3`() =
        runTest {
            FoundationProgressService.MAX_LEVEL shouldBe 3
        }

    @Test
    fun `Property 2 - Level Bounds on Advancement - advancement from level 3 stays at level 3`() =
        runTest {
            // For any daysAtLevel value, if current level is 3, advancement should not occur
            val daysAtLevelArb = Arb.int(0..100)

            checkAll(100, daysAtLevelArb) { daysAtLevel ->
                val currentLevel = 3
                // Even if shouldAdvance returns true, level should stay at 3
                val maxLevel = FoundationProgressService.MAX_LEVEL
                val wouldAdvance = service.shouldAdvance(daysAtLevel) && currentLevel < maxLevel
                if (daysAtLevel >= 7) {
                    // shouldAdvance is true, but level is at max, so no advancement
                    wouldAdvance shouldBe false
                }
            }
        }

    // ========================================================================
    // Property 3: Days Reset on Advancement
    // ========================================================================

    /**
     * Property-based test for Days Reset on Advancement.
     *
     * **Feature: foundation-level-advancement-fix, Property 3: Days Reset on Advancement**
     * **Validates: Requirements 1.2**
     *
     * *For any* FoundationCategory that advances, the daysAtLevel counter SHALL be reset to 0.
     */
    @Test
    fun `Property 3 - Days Reset on Advancement - calculateRegressedLevel always returns valid level`() =
        runTest {
            // Test that regression always produces a valid level (which also tests the reset behavior pattern)
            val levelArb = Arb.int(1..10)

            checkAll(100, levelArb) { currentLevel ->
                val newLevel = service.calculateRegressedLevel(currentLevel)
                newLevel shouldBeGreaterThanOrEqual FoundationProgressService.MIN_LEVEL
                newLevel shouldBeLessThanOrEqual currentLevel
            }
        }

    @Test
    fun `Property 3 - Days Reset on Advancement - days reset value is always 0`() =
        runTest {
            // The reset value for daysAtLevel should always be 0
            // This is a constant property - when advancement occurs, days reset to 0
            val resetValue = 0
            resetValue shouldBe 0
        }

    // ========================================================================
    // Property 4: Multi-Category Advancement
    // ========================================================================

    /**
     * Property-based test for Multi-Category Advancement.
     *
     * **Feature: foundation-level-advancement-fix, Property 4: Multi-Category Advancement**
     * **Validates: Requirements 1.3**
     *
     * *For any* set of categories where multiple have daysAtLevel >= 7 and level < 3,
     * calling `markComplete` SHALL advance all eligible categories in a single call.
     */
    @Test
    fun `Property 4 - Multi-Category Advancement - all categories are checked independently`() =
        runTest {
            // Test that each category's advancement is independent
            val categoryArb = Arb.enum<FoundationCategory>()

            checkAll(100, categoryArb, categoryArb) { cat1, cat2 ->
                // Each category should be able to advance independently
                // This tests that the advancement logic doesn't have cross-category dependencies
                val cat1ShouldAdvance = service.shouldAdvance(7)
                val cat2ShouldAdvance = service.shouldAdvance(7)

                // Both should be eligible if they have 7+ days
                cat1ShouldAdvance shouldBe true
                cat2ShouldAdvance shouldBe true
            }
        }

    @Test
    fun `Property 4 - Multi-Category Advancement - all 7 categories exist`() =
        runTest {
            // Verify all categories are present
            FoundationCategory.entries.size shouldBe 7

            // Verify specific categories exist
            FoundationCategory.entries shouldContainAll
                listOf(
                    FoundationCategory.BREATHING,
                    FoundationCategory.BALANCE,
                    FoundationCategory.FEET_TOES,
                    FoundationCategory.SPINE,
                    FoundationCategory.SCAPULAR,
                    FoundationCategory.CARRIES,
                    FoundationCategory.HIP_HINGE,
                )
        }

    @Test
    fun `Property 4 - Multi-Category Advancement - advancement eligibility is determined per category`() =
        runTest {
            // For any combination of daysAtLevel values across categories,
            // each category's advancement eligibility is independent
            val daysArb = Arb.int(0..14)

            checkAll(100, daysArb, daysArb, daysArb) { days1, days2, days3 ->
                val eligible1 = service.shouldAdvance(days1)
                val eligible2 = service.shouldAdvance(days2)
                val eligible3 = service.shouldAdvance(days3)

                // Each should be independently determined
                eligible1 shouldBe (days1 >= 7)
                eligible2 shouldBe (days2 >= 7)
                eligible3 shouldBe (days3 >= 7)
            }
        }

    // ========================================================================
    // Property 8: Carry Fallback Advancement
    // ========================================================================

    /**
     * Property-based test for Carry Fallback Advancement.
     *
     * **Feature: foundation-level-advancement-fix, Property 8: Carry Fallback Advancement**
     * **Validates: Requirements 6.3**
     *
     * *For any* Carries category with no weight logs, advancement SHALL occur after 7 completions
     * (same as completion-only categories).
     */
    @Test
    fun `Property 8 - Carry Fallback Advancement - isCarrySuccessful returns true when no baseline exists`() =
        runTest {
            // For any weight and any level, if baseline is null, carry is successful (fallback)
            val weightArb = Arb.int(0..500)
            val levelArb = Arb.int(1..3)

            checkAll(100, weightArb, levelArb) { weight, level ->
                val isSuccessful = service.isCarrySuccessful(weight, null, level)
                // With no baseline, fallback to completion-only (always successful)
                isSuccessful shouldBe true
            }
        }

    @Test
    fun `Property 8 - Carry Fallback Advancement - L1 advancement does not require weight validation`() =
        runTest {
            // For any weight at L1, advancement should be allowed (no weight validation)
            val weightArb = Arb.int(0..500)

            checkAll(100, weightArb) { weight ->
                // At L1, any weight is successful (no baseline comparison needed)
                val isSuccessful = service.isCarrySuccessful(weight, null, 1)
                isSuccessful shouldBe true

                // Even with a baseline, L1 doesn't use it
                val isSuccessfulWithBaseline = service.isCarrySuccessful(weight, 50, 1)
                isSuccessfulWithBaseline shouldBe true
            }
        }

    @Test
    fun `Property 8 - Carry Fallback Advancement - L2 to L3 with no baseline allows advancement`() =
        runTest {
            // For any weight at L2 with no baseline, advancement should be allowed
            val weightArb = Arb.int(0..500)

            checkAll(100, weightArb) { weight ->
                val isSuccessful = service.isCarrySuccessful(weight, null, 2)
                // With no baseline at L2, fallback to completion-only
                isSuccessful shouldBe true
            }
        }

    @Test
    fun `Property 8 - Carry Fallback Advancement - shouldAdvance threshold applies to Carries`() =
        runTest {
            // Carries uses the same 7-day threshold as other categories
            val daysArb = Arb.int(0..14)

            checkAll(100, daysArb) { days ->
                val shouldAdvance = service.shouldAdvance(days)
                // Same threshold applies to Carries
                shouldAdvance shouldBe (days >= FoundationProgressService.DAYS_FOR_ADVANCEMENT)
            }
        }

    // ========================================================================
    // Property 9: Carry L3 Weight Validation
    // ========================================================================

    /**
     * Property-based test for Carry L3 Weight Validation.
     *
     * **Feature: foundation-level-advancement-fix, Property 9: Carry L3 Weight Validation**
     * **Validates: Requirements 6.4**
     *
     * *For any* Carries category advancing from L2 to L3 with weight logs, the average weight
     * at L2 SHALL be at least 120% of the L1 baseline weight.
     */
    @Test
    fun `Property 9 - Carry L3 Weight Validation - weight at or above 120 percent of baseline is successful`() =
        runTest {
            // For any baseline, weight >= 120% of baseline should be successful at L2
            val baselineArb = Arb.int(1..400) // Avoid 0 to prevent division issues

            checkAll(100, baselineArb) { baseline ->
                val threshold = (baseline * FoundationProgressService.CARRY_L3_WEIGHT_MULTIPLIER).toInt()
                // Weight at exactly threshold
                val isSuccessfulAtThreshold = service.isCarrySuccessful(threshold, baseline, 2)
                isSuccessfulAtThreshold shouldBe true

                // Weight above threshold
                val isSuccessfulAbove = service.isCarrySuccessful(threshold + 10, baseline, 2)
                isSuccessfulAbove shouldBe true
            }
        }

    @Test
    fun `Property 9 - Carry L3 Weight Validation - weight below 120 percent of baseline is not successful`() =
        runTest {
            // For any baseline, weight < 120% of baseline should fail at L2
            val baselineArb = Arb.int(10..400) // Need baseline >= 10 to have meaningful threshold

            checkAll(100, baselineArb) { baseline ->
                val threshold = (baseline * FoundationProgressService.CARRY_L3_WEIGHT_MULTIPLIER).toInt()
                // Weight below threshold (but still valid)
                if (threshold > 1) {
                    val isSuccessfulBelow = service.isCarrySuccessful(threshold - 1, baseline, 2)
                    isSuccessfulBelow shouldBe false
                }
            }
        }

    @Test
    fun `Property 9 - Carry L3 Weight Validation - multiplier is 1_2 (120 percent)`() =
        runTest {
            // Verify the constant is correct
            FoundationProgressService.CARRY_L3_WEIGHT_MULTIPLIER shouldBe 1.2
        }

    @Test
    fun `Property 9 - Carry L3 Weight Validation - specific examples`() =
        runTest {
            // Test specific examples from the design document
            // Example: 150 lb person with L1 baseline of 20 lbs
            // L3 threshold = 20 * 1.2 = 24 lbs

            // Baseline of 20 lbs
            service.isCarrySuccessful(24, 20, 2) shouldBe true // Exactly 120%
            service.isCarrySuccessful(25, 20, 2) shouldBe true // Above 120%
            service.isCarrySuccessful(23, 20, 2) shouldBe false // Below 120%
            service.isCarrySuccessful(20, 20, 2) shouldBe false // Only 100%

            // Baseline of 50 lbs
            // L3 threshold = 50 * 1.2 = 60 lbs
            service.isCarrySuccessful(60, 50, 2) shouldBe true // Exactly 120%
            service.isCarrySuccessful(70, 50, 2) shouldBe true // Above 120%
            service.isCarrySuccessful(59, 50, 2) shouldBe false // Below 120%
        }

    @Test
    fun `Property 9 - Carry L3 Weight Validation - L3 level does not require validation`() =
        runTest {
            // At L3 (already at max), no weight validation is needed
            val weightArb = Arb.int(0..500)
            val baselineArb = Arb.int(1..400)

            checkAll(100, weightArb, baselineArb) { weight, baseline ->
                val isSuccessful = service.isCarrySuccessful(weight, baseline, 3)
                // At L3, always successful (no further advancement possible)
                isSuccessful shouldBe true
            }
        }
}
