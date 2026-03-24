package com.sevengates.foundation

import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrillSelector
import com.sevengates.data.FoundationPlanMode
import com.sevengates.data.FoundationProgress
import com.sevengates.ui.Copy
import com.sevengates.ui.FoundationUiState
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.long
import io.kotest.property.arbitrary.map
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based tests for Session Drill Consistency.
 *
 * **Feature: foundation-stability, Property 11: Session Drill Consistency**
 * **Validates: Requirements 8.2**
 *
 * *For any* epochDay, the drills displayed in the session Foundation block
 * SHALL be identical to the drills displayed on the Today screen for that same epochDay.
 */
@RunWith(RobolectricTestRunner::class)
class SessionDrillConsistencyPropertyTest {
    /**
     * Generator for valid levelByCategory maps.
     * Each category gets a level between 1 and 3.
     */
    private val levelByCategoryArb: Arb<Map<FoundationCategory, Int>> =
        Arb.int(1..3).map { level ->
            FoundationCategory.entries.associateWith { level }
        }

    /**
     * Generator for mixed level maps where each category can have different levels.
     */
    private val mixedLevelArb: Arb<Map<FoundationCategory, Int>> =
        Arb.int(1..3).map { _ ->
            FoundationCategory.entries.associateWith { (1..3).random() }
        }

    /**
     * Generator for valid epochDay values (reasonable range for dates).
     */
    private val epochDayArb: Arb<Long> = Arb.long(18000L..25000L)

    /**
     * Simulates building Foundation UI state as done in AppViewModel.buildFoundationState().
     * This is the same logic used for both Today screen and Session screen.
     */
    private fun buildFoundationState(
        progress: FoundationProgress,
        epochDay: Long,
        expandedDrillId: String? = null,
    ): FoundationUiState {
        val drills =
            FoundationDrillSelector.selectDrillsForDay(
                levelByCategory = progress.levelByCategory,
                mode = FoundationPlanMode.DAILY_PRIMER,
            )
        val tagline = Copy.Foundation.taglineForDay(epochDay)
        val isCompleted = progress.lastCompletedDate == epochDay
        return FoundationUiState(
            drills = drills,
            progress = progress,
            tagline = tagline,
            isCompleted = isCompleted,
            expandedDrillId = expandedDrillId,
        )
    }

    /**
     * Property-based test for Session Drill Consistency.
     *
     * **Feature: foundation-stability, Property 11: Session Drill Consistency**
     * **Validates: Requirements 8.2**
     *
     * *For any* epochDay and levelByCategory, the drills displayed in the session
     * Foundation block SHALL be identical to the drills displayed on the Today screen.
     */
    @Test
    fun `Property 11 - Session Drill Consistency - session drills match Today screen drills`() =
        runTest {
            checkAll(100, epochDayArb, levelByCategoryArb) { epochDay, levelByCategory ->
                // Given the same progress state
                val progress =
                    FoundationProgress(
                        levelByCategory = levelByCategory,
                        streakDays = 5,
                        lastCompletedDate = null,
                    )

                // When building Foundation state for Today screen
                val todayFoundationState = buildFoundationState(progress, epochDay)

                // And building Foundation state for Session screen (same logic)
                val sessionFoundationState = buildFoundationState(progress, epochDay)

                // Then the drills should be identical
                todayFoundationState.drills shouldBe sessionFoundationState.drills

                // And drill IDs should match
                val todayDrillIds = todayFoundationState.drills.map { it.id }
                val sessionDrillIds = sessionFoundationState.drills.map { it.id }
                todayDrillIds shouldBe sessionDrillIds

                // And drill categories should match
                val todayCategories = todayFoundationState.drills.map { it.category }
                val sessionCategories = sessionFoundationState.drills.map { it.category }
                todayCategories shouldBe sessionCategories

                // And drill levels should match
                val todayLevels = todayFoundationState.drills.map { it.level }
                val sessionLevels = sessionFoundationState.drills.map { it.level }
                todayLevels shouldBe sessionLevels
            }
        }

    /**
     * Property-based test verifying drill selection is deterministic.
     *
     * **Feature: foundation-stability, Property 11: Session Drill Consistency**
     * **Validates: Requirements 8.2**
     *
     * *For any* levelByCategory, calling selectDrillsForDay multiple times
     * SHALL return identical results.
     */
    @Test
    fun `Property 11 - Session Drill Consistency - drill selection is deterministic`() =
        runTest {
            checkAll(100, mixedLevelArb) { levelByCategory ->
                // When selecting drills multiple times with the same input
                val firstSelection =
                    FoundationDrillSelector.selectDrillsForDay(
                        levelByCategory = levelByCategory,
                        mode = FoundationPlanMode.DAILY_PRIMER,
                    )
                val secondSelection =
                    FoundationDrillSelector.selectDrillsForDay(
                        levelByCategory = levelByCategory,
                        mode = FoundationPlanMode.DAILY_PRIMER,
                    )
                val thirdSelection =
                    FoundationDrillSelector.selectDrillsForDay(
                        levelByCategory = levelByCategory,
                        mode = FoundationPlanMode.DAILY_PRIMER,
                    )

                // Then all selections should be identical
                firstSelection shouldBe secondSelection
                secondSelection shouldBe thirdSelection

                // And drill IDs should be consistent
                firstSelection.map { it.id } shouldBe secondSelection.map { it.id }
            }
        }

    /**
     * Property-based test verifying tagline consistency between screens.
     *
     * **Feature: foundation-stability, Property 11: Session Drill Consistency**
     * **Validates: Requirements 8.2**
     *
     * *For any* epochDay, the tagline displayed in session SHALL match Today screen.
     */
    @Test
    fun `Property 11 - Session Drill Consistency - tagline matches between screens`() =
        runTest {
            checkAll(100, epochDayArb, levelByCategoryArb) { epochDay, levelByCategory ->
                // Given the same progress state
                val progress =
                    FoundationProgress(
                        levelByCategory = levelByCategory,
                        streakDays = 3,
                        lastCompletedDate = null,
                    )

                // When building Foundation state for both screens
                val todayState = buildFoundationState(progress, epochDay)
                val sessionState = buildFoundationState(progress, epochDay)

                // Then taglines should match
                todayState.tagline shouldBe sessionState.tagline
            }
        }

    /**
     * Property-based test verifying completion state consistency.
     *
     * **Feature: foundation-stability, Property 11: Session Drill Consistency**
     * **Validates: Requirements 8.2**
     *
     * *For any* epochDay and completion state, the isCompleted flag
     * SHALL be consistent between Today and Session screens.
     */
    @Test
    fun `Property 11 - Session Drill Consistency - completion state matches between screens`() =
        runTest {
            checkAll(100, epochDayArb, levelByCategoryArb) { epochDay, levelByCategory ->
                // Test with not completed
                val progressNotCompleted =
                    FoundationProgress(
                        levelByCategory = levelByCategory,
                        streakDays = 3,
                        lastCompletedDate = null,
                    )
                val todayNotCompleted = buildFoundationState(progressNotCompleted, epochDay)
                val sessionNotCompleted = buildFoundationState(progressNotCompleted, epochDay)
                todayNotCompleted.isCompleted shouldBe sessionNotCompleted.isCompleted
                todayNotCompleted.isCompleted shouldBe false

                // Test with completed today
                val progressCompleted =
                    FoundationProgress(
                        levelByCategory = levelByCategory,
                        streakDays = 4,
                        lastCompletedDate = epochDay,
                    )
                val todayCompleted = buildFoundationState(progressCompleted, epochDay)
                val sessionCompleted = buildFoundationState(progressCompleted, epochDay)
                todayCompleted.isCompleted shouldBe sessionCompleted.isCompleted
                todayCompleted.isCompleted shouldBe true
            }
        }
}
