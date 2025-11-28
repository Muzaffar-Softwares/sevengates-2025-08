package com.sevengates.ui.components

import android.view.HapticFeedbackConstants
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests for stepper haptic feedback.
 * Requirements: 9.5
 *
 * 9.5: WHEN the User interacts with steppers, THE SevenGates System
 *      SHALL provide haptic feedback on value changes
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class StepperHapticFeedbackTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // ========== Haptic Feedback on Value Change Tests (Requirement 9.5) ==========

    @Test
    fun `haptic feedback is triggered on increment click`() {
        var hapticTriggered = false

        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepperWithHaptics(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    onHapticFeedback = { hapticTriggered = true },
                )
            }
        }

        composeTestRule.onNodeWithTag("SevenStepper-Increment").performClick()
        composeTestRule.waitForIdle()

        // Verify haptic feedback was triggered
        assert(hapticTriggered) { "Haptic feedback should be triggered on increment" }
    }

    @Test
    fun `haptic feedback is triggered on decrement click`() {
        var hapticTriggered = false

        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepperWithHaptics(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    onHapticFeedback = { hapticTriggered = true },
                )
            }
        }

        composeTestRule.onNodeWithTag("SevenStepper-Decrement").performClick()
        composeTestRule.waitForIdle()

        // Verify haptic feedback was triggered
        assert(hapticTriggered) { "Haptic feedback should be triggered on decrement" }
    }

    @Test
    fun `haptic feedback type is CLOCK_TICK for normal clicks`() {
        var feedbackType: Int? = null

        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(5) }
                SevenStepperWithHaptics(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    onHapticFeedback = { type -> feedbackType = type },
                )
            }
        }

        composeTestRule.onNodeWithTag("SevenStepper-Increment").performClick()
        composeTestRule.waitForIdle()

        // Verify the correct haptic feedback type
        assert(feedbackType == HapticFeedbackConstants.CLOCK_TICK) {
            "Haptic feedback type should be CLOCK_TICK for normal clicks, got $feedbackType"
        }
    }

    @Test
    fun `no haptic feedback when value does not change at minimum`() {
        var hapticTriggered = false

        composeTestRule.setContent {
            SevenTheme {
                var value by remember { mutableIntStateOf(0) }
                SevenStepperWithHaptics(
                    value = value,
                    onValueChange = { value = it },
                    label = "Reps",
                    minValue = 0,
                    onHapticFeedback = { hapticTriggered = true },
                )
            }
        }

        // Try to decrement below minimum
        composeTestRule.onNodeWithTag("SevenStepper-Decrement").performClick()
        composeTestRule.waitForIdle()

        // Haptic feedback should NOT be triggered when value doesn't change
        assert(!hapticTriggered) { "Haptic feedback should not be triggered when value doesn't change" }
    }
}
