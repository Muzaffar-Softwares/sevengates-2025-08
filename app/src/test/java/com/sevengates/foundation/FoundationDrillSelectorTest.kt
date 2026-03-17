package com.sevengates.foundation

import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrillSelector
import com.sevengates.data.FoundationPlanMode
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
 * Property-based tests for FoundationDrillSelector primer modes.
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
     * Property-based test for Daily Primer count and category selection.
     *
     * **Feature: foundation-stability-primer**
     * **Validates: primer category prioritization**
     *
     * *For any* valid levelByCategory map, the daily primer
     * SHALL return exactly 3 drills using the default prioritized categories.
     */
    @Test
    fun `daily primer returns exactly 3 prioritized drills`() =
        runTest {
            checkAll(100, levelByCategoryArb) { levelByCategory ->
                val drills =
                    FoundationDrillSelector.selectDrillsForDay(
                        levelByCategory = levelByCategory,
                        mode = FoundationPlanMode.DAILY_PRIMER,
                    )

                drills.size shouldBe 3
                drills.map { it.category } shouldBe
                    listOf(
                        FoundationCategory.HIP_HINGE,
                        FoundationCategory.BALANCE,
                        FoundationCategory.SPINE,
                    )
            }
        }

    /**
     * Property-based test for Recovery Support ordering.
     *
     * **Feature: foundation-stability-primer**
     * **Validates: recovery-support category prioritization**
     *
     * *For any* valid levelByCategory map, the recovery-support routine
     * SHALL use the recovery-focused category order.
     */
    @Test
    fun `recovery support returns breathing spine and balance in order`() =
        runTest {
            val expectedOrder =
                listOf(
                    FoundationCategory.BREATHING,
                    FoundationCategory.SPINE,
                    FoundationCategory.BALANCE,
                )

            checkAll(100, levelByCategoryArb) { levelByCategory ->
                val drills =
                    FoundationDrillSelector.selectDrillsForDay(
                        levelByCategory = levelByCategory,
                        mode = FoundationPlanMode.RECOVERY_SUPPORT,
                    )

                drills.map { it.category } shouldBe expectedOrder
            }
        }

    @Test
    fun `lower body primer uses feet toes balance and carries`() =
        runTest {
            checkAll(100, levelByCategoryArb) { levelByCategory ->
                val drills =
                    FoundationDrillSelector.selectDrillsForDay(
                        levelByCategory = levelByCategory,
                        mode = FoundationPlanMode.LOWER_BODY_PRIMER,
                    )

                drills.map { it.category } shouldBe
                    listOf(
                        FoundationCategory.FEET_TOES,
                        FoundationCategory.BALANCE,
                        FoundationCategory.CARRIES,
                    )
            }
        }

    /**
     * Property-based test for level matching in daily primer drills.
     *
     * **Feature: foundation-stability-primer**
     * **Validates: level matching in selected primer categories**
     *
     * *For any* valid levelByCategory map, each drill returned by `selectDrillsForDay`
     * SHALL have a level matching the corresponding category's level in the input map.
     */
    @Test
    fun `daily primer drills match user level for each selected category`() =
        runTest {
            // Use a generator that creates maps with potentially different levels per category
            val mixedLevelArb =
                Arb.int(1..3).map { _ ->
                    FoundationCategory.entries.associateWith { (1..3).random() }
                }

            checkAll(100, mixedLevelArb) { levelByCategory ->
                val drills =
                    FoundationDrillSelector.selectDrillsForDay(
                        levelByCategory = levelByCategory,
                        mode = FoundationPlanMode.DAILY_PRIMER,
                    )

                drills.forEach { drill ->
                    val expectedLevel = levelByCategory[drill.category] ?: 1
                    drill.level shouldBe expectedLevel
                }
            }
        }

    /**
     * Additional test: Missing categories default to level 1.
     *
     * **Feature: foundation-stability-primer**
     * **Validates: default level behavior in primer modes**
     */
    @Test
    fun `missing categories default to level 1 in daily primer`() =
        runTest {
            val drills =
                FoundationDrillSelector.selectDrillsForDay(
                    levelByCategory = emptyMap(),
                    mode = FoundationPlanMode.DAILY_PRIMER,
                )

            drills.forEach { drill ->
                drill.level shouldBe 1
            }
        }
}
