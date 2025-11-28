package com.sevengates.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests for stepper accessibility enhancements.
 * Requirements: 9.1, 9.2, 9.3, 9.4
 *
 * 9.1: THE SevenGates System SHALL maintain existing content descriptions
 *      for all increment and decrement buttons
 * 9.2: WHEN the User long-presses stepper controls, THE SevenGates System
 *      SHALL accelerate value changes
 * 9.3: THE SevenGates System SHALL offer optional direct numeric input
 *      as an alternative to steppers
 * 9.4: THE SevenGates System SHALL preserve existing 48dp minimum touch target sizes
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class StepperAccessibilityTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // ========== Content Description Tests (Requirement 9.1) ==========

    @Test
    fun `increment button has content description`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        // Verify increment button has content description
        composeTestRule.onNodeWithContentDescription("Increase Reps").assertIsDisplayed()
    }

    @Test
    fun `decrement button has content description`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        // Verify decrement button has content description
        composeTestRule.onNodeWithContentDescription("Decrease Reps").assertIsDisplayed()
    }

    @Test
    fun `stepper row has semantic content description`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    contentDescription = "Adjust reps for set 1",
                )
            }
        }

        // Verify the stepper row has a content description
        composeTestRule.onNodeWithContentDescription("Adjust reps for set 1").assertIsDisplayed()
    }

    // ========== Touch Target Size Tests (Requirement 9.4) ==========

    @Test
    fun `increment button has minimum 48dp touch target`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        // Verify increment button has at least 48dp touch target
        composeTestRule.onNodeWithTag("SevenStepper-Increment")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
    }

    @Test
    fun `decrement button has minimum 48dp touch target`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        // Verify decrement button has at least 48dp touch target
        composeTestRule.onNodeWithTag("SevenStepper-Decrement")
            .assertWidthIsAtLeast(48.dp)
            .assertHeightIsAtLeast(48.dp)
    }

    // ========== Long-Press Acceleration Tests (Requirement 9.2) ==========
    // Note: Long press gesture testing is limited in Compose UI tests.
    // The implementation includes long-press acceleration via pointerInput.
    // These tests verify the basic click functionality works.

    @Test
    fun `multiple clicks on increment increases value multiple times`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        // Click increment multiple times
        repeat(3) {
            composeTestRule.onNodeWithTag("SevenStepper-Increment").performClick()
            composeTestRule.waitForIdle()
        }

        // Value should have increased by 3 - verify by checking displayed text
        composeTestRule.onNodeWithText("8").assertIsDisplayed()
    }

    @Test
    fun `multiple clicks on decrement decreases value multiple times`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(10) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        // Click decrement multiple times
        repeat(3) {
            composeTestRule.onNodeWithTag("SevenStepper-Decrement").performClick()
            composeTestRule.waitForIdle()
        }

        // Value should have decreased by 3 - verify by checking displayed text
        composeTestRule.onNodeWithText("7").assertIsDisplayed()
    }

    // ========== Direct Numeric Input Tests (Requirement 9.3) ==========

    @Test
    fun `value label is clickable when direct input is enabled`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    allowDirectInput = true,
                )
            }
        }

        // Verify value label is displayed and can be clicked
        composeTestRule.onNodeWithTag("SevenStepper-ValueLabel").assertIsDisplayed()
        composeTestRule.onNodeWithTag("SevenStepper-ValueLabel").performClick()
        composeTestRule.waitForIdle()

        // After clicking, direct input should be visible
        composeTestRule.onNodeWithTag("SevenStepper-DirectInput").assertIsDisplayed()
    }

    @Test
    fun `direct numeric input is hidden when disabled`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    allowDirectInput = false,
                )
            }
        }

        // Verify direct input field is not displayed (value label is shown instead)
        composeTestRule.onNodeWithTag("SevenStepper-DirectInput").assertDoesNotExist()
        composeTestRule.onNodeWithTag("SevenStepper-ValueLabel").assertIsDisplayed()
    }

    @Test
    fun `tapping value label opens direct input when enabled`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    allowDirectInput = true,
                )
            }
        }

        // Tap on the value label to open direct input
        composeTestRule.onNodeWithTag("SevenStepper-ValueLabel").performClick()
        composeTestRule.waitForIdle()

        // Verify direct input field is now focused/visible
        composeTestRule.onNodeWithTag("SevenStepper-DirectInput").assertIsDisplayed()
    }

    // ========== Basic Functionality Tests ==========

    @Test
    fun `increment button increases value by 1`() {
        var value = 5

        composeTestRule.setContent {
            SevenTheme {
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        composeTestRule.onNodeWithTag("SevenStepper-Increment").performClick()
        composeTestRule.waitForIdle()

        assertEquals(6, value)
    }

    @Test
    fun `decrement button decreases value by 1`() {
        var value = 5

        composeTestRule.setContent {
            SevenTheme {
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        composeTestRule.onNodeWithTag("SevenStepper-Decrement").performClick()
        composeTestRule.waitForIdle()

        assertEquals(4, value)
    }

    @Test
    fun `value is displayed correctly`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(42) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        composeTestRule.onNodeWithText("42").assertIsDisplayed()
    }

    @Test
    fun `label is displayed correctly`() {
        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepper(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                )
            }
        }

        composeTestRule.onNodeWithText("Reps").assertIsDisplayed()
    }
}
