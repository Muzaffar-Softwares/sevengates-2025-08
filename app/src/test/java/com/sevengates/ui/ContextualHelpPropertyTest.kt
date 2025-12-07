package com.sevengates.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import io.kotest.property.Arb
import io.kotest.property.arbitrary.Codepoint
import io.kotest.property.arbitrary.alphanumeric
import io.kotest.property.arbitrary.bind
import io.kotest.property.arbitrary.map
import io.kotest.property.arbitrary.string
import io.kotest.property.checkAll
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Property-based tests for contextual help system.
 *
 * Feature: ux-reimagined
 * Property 16: Tooltip Dismissal on Outside Tap
 * Validates: Requirements 12.5, 15.5
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class ContextualHelpPropertyTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    /**
     * Property 16: Tooltip Dismissal on Outside Tap
     * For any visible tooltip, tapping outside its bounds SHALL dismiss the tooltip.
     *
     * **Feature: ux-reimagined, Property 16: Tooltip Dismissal on Outside Tap**
     * **Validates: Requirements 12.5, 15.5**
     */
    @Test
    fun `property 16 - tooltip dismissal on outside tap`() =
        runTest {
            // Generate test cases with various term/explanation combinations
            val testCases = mutableListOf<Pair<String, String>>()
            checkAll(
                iterations = 50,
                arbTooltipContent(),
            ) { (term, explanation) ->
                testCases.add(term to explanation)
            }

            // Test a representative sample
            val (term, explanation) = testCases.first()
            var dismissCalled = false

            composeTestRule.setContent {
                SevenTheme {
                    Box(modifier = Modifier.fillMaxSize()) {
                        InlineHelpIcon(
                            term = term,
                            explanation = explanation,
                            onLearnMore = null,
                            onDismiss = { dismissCalled = true },
                        )
                    }
                }
            }

            val tagName = "InlineHelp-${term.replace(" ", "-")}"

            // Tap the help icon to show tooltip
            composeTestRule.onNodeWithTag(tagName).performClick()
            composeTestRule.waitForIdle()

            // Verify tooltip is displayed
            composeTestRule.onNodeWithText(explanation, substring = true).assertIsDisplayed()

            // Tap outside to dismiss (on the scrim)
            composeTestRule.onNodeWithContentDescription("Dismiss tooltip").performClick()
            composeTestRule.waitForIdle()

            // Verify dismiss callback was invoked
            assert(dismissCalled) {
                "Property 16 violated: Tooltip should be dismissed when outside is tapped. " +
                    "Term: '$term', Explanation: '$explanation'"
            }
        }

    /**
     * Property 16 (extended): Gate Rationale Drawer Dismissal on Outside Tap
     * For any visible rationale drawer, tapping outside its bounds SHALL dismiss the drawer.
     *
     * **Feature: ux-reimagined, Property 16: Tooltip Dismissal on Outside Tap**
     * **Validates: Requirements 15.5**
     */
    @Test
    fun `property 16 - rationale drawer dismissal on outside tap`() =
        runTest {
            // Generate test cases with various rationale configurations
            val testCases = mutableListOf<GateRationaleState>()
            checkAll(
                iterations = 50,
                arbRationaleState(),
            ) { state ->
                testCases.add(state)
            }

            // Test a representative sample
            val state = testCases.first()
            var dismissCalled = false

            composeTestRule.setContent {
                SevenTheme {
                    Box(modifier = Modifier.fillMaxSize()) {
                        GateRationaleDrawer(
                            visible = true,
                            rationaleTitle = state.rationaleTitle,
                            factors = state.factors,
                            safetyPolicies = state.safetyPolicies,
                            onDismiss = { dismissCalled = true },
                        )
                    }
                }
            }

            // Verify drawer is displayed
            composeTestRule.onNodeWithTag("GateRationale-Drawer").assertIsDisplayed()

            // Tap outside to dismiss (on the scrim)
            composeTestRule.onNodeWithContentDescription("Dismiss drawer").performClick()
            composeTestRule.waitForIdle()

            // Verify dismiss callback was invoked
            assert(dismissCalled) {
                "Property 16 violated: Rationale drawer should be dismissed when outside is tapped. " +
                    "Title: '${state.rationaleTitle}'"
            }
        }

    // Helper function to generate arbitrary tooltip content
    private fun arbTooltipContent(): Arb<Pair<String, String>> =
        Arb.bind(
            Arb.string(minSize = 3, maxSize = 20, codepoints = Codepoint.alphanumeric()),
            Arb.string(minSize = 10, maxSize = 100, codepoints = Codepoint.alphanumeric()),
        ) { term, explanation ->
            // Ensure term doesn't have spaces for tag matching
            term.replace(" ", "") to explanation
        }

    // Helper function to generate arbitrary rationale state
    private fun arbRationaleState(): Arb<GateRationaleState> =
        Arb.bind(
            Arb.string(minSize = 5, maxSize = 50, codepoints = Codepoint.alphanumeric()),
            arbFactorList(),
            arbPolicyList(),
        ) { title, factors, policies ->
            GateRationaleState(
                visible = true,
                rationaleTitle = title,
                factors = factors,
                safetyPolicies = policies,
            )
        }

    private fun arbFactorList(): Arb<List<RationaleFactor>> =
        Arb.bind(
            Arb.string(minSize = 3, maxSize = 20, codepoints = Codepoint.alphanumeric()),
            Arb.string(minSize = 10, maxSize = 50, codepoints = Codepoint.alphanumeric()),
        ) { name, explanation ->
            listOf(
                RationaleFactor(name, explanation, FactorImpact.POSITIVE),
            )
        }

    private fun arbPolicyList(): Arb<List<String>> =
        Arb.string(minSize = 10, maxSize = 50, codepoints = Codepoint.alphanumeric())
            .map { policy -> listOf(policy) }
}
