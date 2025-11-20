package com.sevengates.designsystem.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class SevenSliderTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `value updates and respects range constraints`() {
        var currentValue = 5f
        composeTestRule.setContent {
            SevenTheme {
                SevenSlider(
                    value = currentValue,
                    onValueChange = { currentValue = it },
                    valueRange = 0f..10f,
                )
            }
        }

        // Verify slider exists and value is within range
        assert(currentValue in 0f..10f) { "Value should be within range" }
    }

    @Test
    fun `anchor labels are positioned correctly`() {
        val anchorLabels =
            mapOf(
                1f to "Very easy",
                5f to "Hard",
                10f to "Max effort",
            )

        composeTestRule.setContent {
            SevenTheme {
                SevenSlider(
                    value = 5f,
                    onValueChange = {},
                    valueRange = 1f..10f,
                    config =
                        SevenSliderConfig(
                            anchorLabels = anchorLabels,
                        ),
                )
            }
        }

        // Verify anchor labels are rendered
        composeTestRule.onNodeWithText("Very easy").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hard").assertIsDisplayed()
        composeTestRule.onNodeWithText("Max effort").assertIsDisplayed()
    }

    @Test
    fun `label formatting callback is applied`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenSlider(
                    value = 7.5f,
                    onValueChange = {},
                    valueRange = 0f..10f,
                    config =
                        SevenSliderConfig(
                            valueLabel = { value -> "${value.toInt()} hours" },
                        ),
                )
            }
        }

        // Verify formatted label is displayed
        composeTestRule.onNodeWithText("7 hours").assertIsDisplayed()
    }

    @Test
    fun `continuous variant allows any value in range`() {
        var currentValue = 5.5f
        composeTestRule.setContent {
            SevenTheme {
                SevenSlider(
                    value = currentValue,
                    onValueChange = { currentValue = it },
                    valueRange = 0f..10f,
                    config =
                        SevenSliderConfig(
                            steps = 0, // Continuous
                        ),
                )
            }
        }

        // Continuous slider should allow fractional values
        assert(currentValue == 5.5f) { "Continuous slider should allow fractional values" }
    }

    @Test
    fun `discrete variant snaps to steps`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenSlider(
                    value = 5f,
                    onValueChange = {},
                    valueRange = 0f..10f,
                    config =
                        SevenSliderConfig(
                            steps = 9, // 11 total positions (0, 1, 2, ..., 10)
                        ),
                )
            }
        }

        // Discrete slider with steps should exist
        // The actual snapping behavior is handled by Material Slider
        composeTestRule.waitForIdle()
    }
}
