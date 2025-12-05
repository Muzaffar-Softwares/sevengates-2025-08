package com.sevengates.foundation

import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrillSelector
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.int
import io.kotest.property.arbitrary.map
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based tests for FoundationDrillSelector.
 *
 * Tests Properties 1-3 from the foundation-stability design document.
 */
@RunWith(RobolectricTestRunner::class)
class FoundationDrillSelectorTest {
    /**
     * Generator for valid levelByCategory maps.
     * Each category gets a level between 1 and 3.
     */
    private val levelByCategoryArb: Arb<Map<FoundationCategory, Int>> =
        Arb.int(1..3).map { level ->
            FoundationCategory.entries.associateWith { level }
        }

    /**
     * Property-based test for Drill Count Invariant.
     *
     * **Feature: foundation-stability, Property 1: Drill Count Invariant**
     * **Validates: Requirements 1.1**
     *
     * *For any* valid levelByCategory map, the `selectDrillsForDay` function
     * SHALL return exactly 7 drills (one per category).
     */
    @Test
    fun `Property 1 - Drill Count Invariant - selectDrillsForDay returns exactly 7 drills`() =
        runTest {
            checkAll(100, levelByCategoryArb) { levelByCategory ->
                // When selecting drills for the day
                val drills = FoundationDrillSelector.selectDrillsForDay(levelByCategory)

                // Then exactly 7 drills should be returned
                drills.size shouldBe 7

                // And each category should be represented exactly once
                val categories = drills.map { it.category }.toSet()
                categories.size shouldBe 7
                categories shouldBe FoundationCategory.entries.toSet()
            }
        }

    /**
     * Property-based test for Category Order.
     *
     * **Feature: foundation-stability, Property 2: Category Order**
     * **Validates: Requirements 1.2**
     *
     * *For any* valid levelByCategory map, the drills returned by `selectDrillsForDay`
     * SHALL be in the order: BREATHING, BALANCE, FEET_TOES, SPINE, SCAPULAR, CARRIES, HIP_HINGE.
     */
    @Test
    fun `Property 2 - Category Order - drills are in fixed category order`() =
        runTest {
            val expectedOrder =
                listOf(
                    FoundationCategory.BREATHING,
                    FoundationCategory.BALANCE,
                    FoundationCategory.FEET_TOES,
                    FoundationCategory.SPINE,
                    FoundationCategory.SCAPULAR,
                    FoundationCategory.CARRIES,
                    FoundationCategory.HIP_HINGE,
                )

            checkAll(100, levelByCategoryArb) { levelByCategory ->
                // When selecting drills for the day
                val drills = FoundationDrillSelector.selectDrillsForDay(levelByCategory)

                // Then drills should be in the expected category order
                val actualOrder = drills.map { it.category }
                actualOrder shouldBe expectedOrder
            }
        }

    /**
     * Property-based test for Level-Matched Drills.
     *
     * **Feature: foundation-stability, Property 3: Level-Matched Drills**
     * **Validates: Requirements 1.3**
     *
     * *For any* valid levelByCategory map, each drill returned by `selectDrillsForDay`
     * SHALL have a level matching the corresponding category's level in the input map.
     */
    @Test
    fun `Property 3 - Level-Matched Drills - each drill matches user level for its category`() =
        runTest {
            // Use a generator that creates maps with potentially different levels per category
            val mixedLevelArb =
                Arb.int(1..3).map { _ ->
                    FoundationCategory.entries.associateWith { (1..3).random() }
                }

            checkAll(100, mixedLevelArb) { levelByCategory ->
                // When selecting drills for the day
                val drills = FoundationDrillSelector.selectDrillsForDay(levelByCategory)

                // Then each drill's level should match the input level for its category
                drills.forEach { drill ->
                    val expectedLevel = levelByCategory[drill.category] ?: 1
                    drill.level shouldBe expectedLevel
                }
            }
        }

    /**
     * Additional test: Missing categories default to level 1.
     *
     * **Feature: foundation-stability, Property 3: Level-Matched Drills**
     * **Validates: Requirements 1.3**
     */
    @Test
    fun `Property 3 - Level-Matched Drills - missing categories default to level 1`() =
        runTest {
            // Test with empty map
            val drills = FoundationDrillSelector.selectDrillsForDay(emptyMap())

            // All drills should be at level 1
            drills.forEach { drill ->
                drill.level shouldBe 1
            }
        }
}
