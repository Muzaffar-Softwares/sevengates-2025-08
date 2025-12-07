package com.sevengates.foundation

import com.sevengates.ui.Copy
import io.kotest.matchers.shouldBe
import io.kotest.property.Arb
import io.kotest.property.arbitrary.long
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Property-based tests for Foundation tagline rotation.
 *
 * Tests Property 12 from the foundation-stability design document.
 */
@RunWith(RobolectricTestRunner::class)
class FoundationTaglineTest {
    /**
     * Generator for valid epochDay values.
     * EpochDay is a Long representing days since Unix epoch.
     * We use a reasonable range covering past and future dates.
     */
    private val epochDayArb: Arb<Long> = Arb.long(0L..100_000L)

    /**
     * Property-based test for Tagline Rotation.
     *
     * **Feature: foundation-stability, Property 12: Tagline Rotation**
     * **Validates: Requirements 9.2, 9.3, 9.4**
     *
     * *For any* epochDay, `taglineForDay(epochDay)` SHALL return
     * `taglines[epochDay % taglines.size]`, ensuring deterministic rotation through the pool.
     */
    @Test
    fun `Property 12 - Tagline Rotation - taglineForDay returns deterministic rotation`() =
        runTest {
            val taglines = Copy.Foundation.taglines
            val taglineCount = taglines.size

            checkAll(100, epochDayArb) { epochDay ->
                // When getting the tagline for a given epochDay
                val actualTagline = Copy.Foundation.taglineForDay(epochDay)

                // Then it should match the expected index using modulo rotation
                val expectedIndex = (epochDay % taglineCount).toInt()
                val expectedTagline = taglines[expectedIndex]

                actualTagline shouldBe expectedTagline
            }
        }

    /**
     * Property-based test for Tagline Cycling.
     *
     * **Feature: foundation-stability, Property 12: Tagline Rotation**
     * **Validates: Requirements 9.4**
     *
     * *For any* epochDay, after cycling through all taglines (taglines.size days),
     * the tagline SHALL cycle back to the beginning of the pool.
     */
    @Test
    fun `Property 12 - Tagline Rotation - taglines cycle back after exhausting pool`() =
        runTest {
            val taglineCount = Copy.Foundation.taglines.size

            checkAll(100, epochDayArb) { epochDay ->
                // When getting taglines for epochDay and epochDay + taglineCount
                val taglineAtDay = Copy.Foundation.taglineForDay(epochDay)
                val taglineAfterCycle = Copy.Foundation.taglineForDay(epochDay + taglineCount)

                // Then they should be the same (cycling behavior)
                taglineAtDay shouldBe taglineAfterCycle
            }
        }

    /**
     * Property-based test for Tagline Pool Coverage.
     *
     * **Feature: foundation-stability, Property 12: Tagline Rotation**
     * **Validates: Requirements 9.2, 9.3**
     *
     * *For any* starting epochDay, iterating through taglines.size consecutive days
     * SHALL return each tagline exactly once.
     */
    @Test
    fun `Property 12 - Tagline Rotation - consecutive days cover all taglines exactly once`() =
        runTest {
            val taglines = Copy.Foundation.taglines
            val taglineCount = taglines.size

            checkAll(100, epochDayArb) { startDay ->
                // When getting taglines for consecutive days
                val taglinesForWeek =
                    (0 until taglineCount).map { offset ->
                        Copy.Foundation.taglineForDay(startDay + offset)
                    }

                // Then all taglines should be present exactly once
                taglinesForWeek.toSet() shouldBe taglines.toSet()
                taglinesForWeek.size shouldBe taglineCount
            }
        }

    /**
     * Verify that the tagline pool has exactly 7 entries as specified in the design.
     */
    @Test
    fun `taglines pool contains exactly 7 motivational quotes`() {
        Copy.Foundation.taglines.size shouldBe 7
    }

    /**
     * Verify that the title constant is correct.
     */
    @Test
    fun `title constant is THE FOUNDATION`() {
        Copy.Foundation.title shouldBe "THE FOUNDATION"
    }
}
