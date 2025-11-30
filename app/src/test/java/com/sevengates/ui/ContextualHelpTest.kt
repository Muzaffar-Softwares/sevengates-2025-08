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
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests for contextual help system.
 * Requirements: 12.1, 12.2, 12.3, 12.4, 12.5
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class ContextualHelpTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // Task 13: Contextual help system tests

    @Test
    fun `inline help icon is displayed for technical terms`() {
        composeTestRule.setContent {
            SevenTheme {
                InlineHelpIcon(
                    term = "ACWR",
                    explanation =
                        "Acute-to-Chronic Workload Ratio measures your recent training " +
                            "load against your long-term average.",
                    onLearnMore = null,
                )
            }
        }

        // Help icon should be displayed
        composeTestRule.onNodeWithTag("InlineHelp-ACWR").assertIsDisplayed()
    }

    @Test
    fun `tooltip content is displayed on tap without navigating away`() {
        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    InlineHelpIcon(
                        term = "ACWR",
                        explanation = "Acute-to-Chronic Workload Ratio measures your recent training load.",
                        onLearnMore = null,
                    )
                }
            }
        }

        // Tap the help icon
        composeTestRule.onNodeWithTag("InlineHelp-ACWR").performClick()
        composeTestRule.waitForIdle()

        // Tooltip content should be displayed
        composeTestRule.onNodeWithText("Acute-to-Chronic Workload Ratio", substring = true).assertIsDisplayed()
    }

    @Test
    fun `tooltip content uses plain language`() {
        val plainLanguageExplanation =
            "Your sleep score shows how well-rested you are. " +
                "A higher score means you're ready for harder training."

        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    InlineHelpIcon(
                        term = "Sleep Score",
                        explanation = plainLanguageExplanation,
                        onLearnMore = null,
                    )
                }
            }
        }

        // Tap the help icon
        composeTestRule.onNodeWithTag("InlineHelp-Sleep-Score").performClick()
        composeTestRule.waitForIdle()

        // Plain language content should be displayed
        composeTestRule.onNodeWithText("well-rested", substring = true).assertIsDisplayed()
    }

    @Test
    fun `learn more link navigates to LearnScreen content`() {
        var learnMoreClicked = false

        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    InlineHelpIcon(
                        term = "ACWR",
                        explanation = "Acute-to-Chronic Workload Ratio explanation.",
                        onLearnMore = { learnMoreClicked = true },
                    )
                }
            }
        }

        // Tap the help icon to show tooltip
        composeTestRule.onNodeWithTag("InlineHelp-ACWR").performClick()
        composeTestRule.waitForIdle()

        // Tap "Learn more" link
        composeTestRule.onNodeWithText("Learn more").performClick()
        composeTestRule.waitForIdle()

        // Verify callback was invoked
        assert(learnMoreClicked) { "Learn more callback should be invoked" }
    }

    @Test
    fun `tooltip is dismissed on outside tap`() {
        var dismissCalled = false

        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    InlineHelpIcon(
                        term = "ACWR",
                        explanation = "Test explanation",
                        onLearnMore = null,
                        onDismiss = { dismissCalled = true },
                    )
                }
            }
        }

        // Tap the help icon to show tooltip
        composeTestRule.onNodeWithTag("InlineHelp-ACWR").performClick()
        composeTestRule.waitForIdle()

        // Tap outside to dismiss (on the scrim)
        composeTestRule.onNodeWithContentDescription("Dismiss tooltip").performClick()
        composeTestRule.waitForIdle()

        // Verify dismiss callback was invoked
        assert(dismissCalled) { "Dismiss callback should be invoked when outside is tapped" }
    }

    // Task 13.2: Gate Engine rationale drawer tests

    @Test
    fun `rationale drawer is displayed when readiness detail chip is tapped`() {
        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    GateRationaleDrawer(
                        visible = true,
                        rationaleTitle = "Gate Engine Recommendation",
                        factors =
                            listOf(
                                RationaleFactor("ACWR", "Load balanced.", FactorImpact.POSITIVE),
                                RationaleFactor("Sleep", "7.5 hours - rested.", FactorImpact.POSITIVE),
                            ),
                        safetyPolicies = listOf("Maintain intensity"),
                        onDismiss = {},
                    )
                }
            }
        }

        // Drawer should be visible
        composeTestRule.onNodeWithTag("GateRationale-Drawer").assertIsDisplayed()
        composeTestRule.onNodeWithText("Gate Engine Recommendation").assertIsDisplayed()
    }

    @Test
    fun `rationale drawer shows plain language factor explanations`() {
        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    GateRationaleDrawer(
                        visible = true,
                        rationaleTitle = "Why this recommendation",
                        factors =
                            listOf(
                                RationaleFactor(
                                    "ACWR",
                                    "Training load is well-balanced.",
                                    FactorImpact.POSITIVE,
                                ),
                                RationaleFactor(
                                    "Sleep Quality",
                                    "You've recovered well from this week.",
                                    FactorImpact.NEUTRAL,
                                ),
                                RationaleFactor(
                                    "Tendon Load",
                                    "Your tendons have had adequate recovery.",
                                    FactorImpact.POSITIVE,
                                ),
                            ),
                        safetyPolicies = emptyList(),
                        onDismiss = {},
                    )
                }
            }
        }

        // Factor explanations should be displayed in plain language
        composeTestRule.onNodeWithText("well-balanced", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("recovered well", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("tendons", substring = true, ignoreCase = true).assertIsDisplayed()
    }

    @Test
    fun `rationale drawer includes safety policy references`() {
        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    GateRationaleDrawer(
                        visible = true,
                        rationaleTitle = "Gate Engine Recommendation",
                        factors =
                            listOf(
                                RationaleFactor(
                                    "ACWR",
                                    "High training load detected.",
                                    FactorImpact.NEGATIVE,
                                ),
                            ),
                        safetyPolicies =
                            listOf(
                                "Deload recommended after 4 weeks",
                                "Reduce plyometric volume by 30%",
                            ),
                        onDismiss = {},
                    )
                }
            }
        }

        // Safety policies should be displayed
        composeTestRule.onNodeWithText("Deload recommended", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("plyometric volume", substring = true).assertIsDisplayed()
    }

    @Test
    fun `rationale drawer is dismissed on outside tap`() {
        var dismissCalled = false

        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    GateRationaleDrawer(
                        visible = true,
                        rationaleTitle = "Gate Engine Recommendation",
                        factors = emptyList(),
                        safetyPolicies = emptyList(),
                        onDismiss = { dismissCalled = true },
                    )
                }
            }
        }

        // Tap outside to dismiss
        composeTestRule.onNodeWithContentDescription("Dismiss drawer").performClick()
        composeTestRule.waitForIdle()

        // Verify dismiss callback was invoked
        assert(dismissCalled) { "Dismiss callback should be invoked" }
    }

    @Test
    fun `rationale drawer is not visible when visible is false`() {
        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    GateRationaleDrawer(
                        visible = false,
                        rationaleTitle = "Gate Engine Recommendation",
                        factors = emptyList(),
                        safetyPolicies = emptyList(),
                        onDismiss = {},
                    )
                }
            }
        }

        // Drawer should not be visible
        composeTestRule.onNodeWithTag("GateRationale-Drawer").assertDoesNotExist()
    }
}
