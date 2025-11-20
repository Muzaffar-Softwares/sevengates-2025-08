package com.sevengates.designsystem.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertDoesNotExist
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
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
class SevenTooltipTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `content is rendered when tooltip is displayed`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenTooltip(
                    text = "This is helpful tooltip content",
                )
            }
        }

        // Verify tooltip text is displayed
        composeTestRule.onNodeWithText("This is helpful tooltip content").assertIsDisplayed()
    }

    @Test
    fun `learn more callback is invoked when learn more link is clicked`() {
        var learnMoreClicked = false
        composeTestRule.setContent {
            SevenTheme {
                SevenTooltip(
                    text = "Tooltip with learn more",
                    onLearnMore = { learnMoreClicked = true },
                )
            }
        }

        // Verify tooltip is displayed
        composeTestRule.onNodeWithText("Tooltip with learn more").assertIsDisplayed()

        // Click the "Learn more" link
        composeTestRule.onNodeWithText("Learn more").performClick()

        // Verify callback was invoked
        assert(learnMoreClicked) { "Learn more callback should be invoked when link is clicked" }
    }

    @Test
    fun `learn more link is not displayed when onLearnMore is null`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenTooltip(
                    text = "Tooltip without learn more",
                    onLearnMore = null,
                )
            }
        }

        // Verify tooltip text is displayed
        composeTestRule.onNodeWithText("Tooltip without learn more").assertIsDisplayed()

        // Verify "Learn more" link does not exist
        composeTestRule.onNodeWithText("Learn more").assertDoesNotExist()
    }

    @Test
    fun `tooltip is dismissed on outside tap`() {
        var dismissCalled = false
        composeTestRule.setContent {
            SevenTheme {
                Box(modifier = Modifier.fillMaxSize()) {
                    SevenTooltip(
                        text = "Dismissible tooltip",
                        onDismiss = { dismissCalled = true },
                    )
                }
            }
        }

        // Verify tooltip is initially displayed
        composeTestRule.onNodeWithText("Dismissible tooltip").assertIsDisplayed()

        // Click the scrim/backdrop outside the tooltip to dismiss it
        // The tooltip should provide a content description for the dismiss area
        composeTestRule.onNodeWithContentDescription("Dismiss tooltip").performClick()

        // Wait for recomposition
        composeTestRule.waitForIdle()

        // Verify dismiss callback was invoked
        assert(dismissCalled) { "Dismiss callback should be invoked when scrim is clicked" }
    }
}
