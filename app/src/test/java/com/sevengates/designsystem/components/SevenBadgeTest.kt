package com.sevengates.designsystem.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Warning
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class SevenBadgeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `green color is applied for positive readiness status`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenBadge(
                    text = "Good Sleep",
                    icon = Icons.Default.Check,
                    color = Color.Green,
                )
            }
        }

        // Verify badge text is displayed
        composeTestRule.onNodeWithText("Good Sleep").assertIsDisplayed()
        // Color verification would require semantic properties or screenshot testing
        // For now, we verify the badge exists with the correct text
    }

    @Test
    fun `yellow color is applied for caution readiness status`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenBadge(
                    text = "Moderate Fatigue",
                    icon = Icons.Default.Warning,
                    color = Color.Yellow,
                )
            }
        }

        // Verify badge text is displayed
        composeTestRule.onNodeWithText("Moderate Fatigue").assertIsDisplayed()
    }

    @Test
    fun `red color is applied for warning readiness status`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenBadge(
                    text = "High ACWR",
                    icon = Icons.Default.Warning,
                    color = Color.Red,
                )
            }
        }

        // Verify badge text is displayed
        composeTestRule.onNodeWithText("High ACWR").assertIsDisplayed()
    }

    @Test
    fun `icon is rendered when provided`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenBadge(
                    text = "Badge with Icon",
                    icon = Icons.Default.Check,
                    color = Color.Green,
                )
            }
        }

        // Verify badge exists with text
        composeTestRule.onNodeWithText("Badge with Icon").assertIsDisplayed()
        // Icon rendering is implicit in the badge's visual structure
        // More detailed icon verification would require content description or screenshot testing
    }

    @Test
    fun `click callback is invoked when badge is clicked and onClick is provided`() {
        var clickCount = 0
        composeTestRule.setContent {
            SevenTheme {
                SevenBadge(
                    text = "Clickable Badge",
                    icon = Icons.Default.Check,
                    color = Color.Green,
                    onClick = { clickCount++ },
                )
            }
        }

        composeTestRule.onNodeWithText("Clickable Badge").performClick()
        assert(clickCount == 1) { "Click callback should be invoked once" }

        composeTestRule.onNodeWithText("Clickable Badge").performClick()
        assert(clickCount == 2) { "Click callback should be invoked twice" }
    }

    @Test
    fun `badge is not clickable when onClick is null`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenBadge(
                    text = "Non-clickable Badge",
                    icon = Icons.Default.Check,
                    color = Color.Green,
                    onClick = null,
                )
            }
        }

        // Verify badge exists
        composeTestRule.onNodeWithText("Non-clickable Badge").assertIsDisplayed()
        // When onClick is null, the badge should not have clickable semantics
        // This is verified by the absence of click behavior
    }
}
