package com.sevengates.designsystem.components

import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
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
class SevenAccordionTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `expand and collapse state transitions work correctly`() {
        composeTestRule.setContent {
            SevenTheme {
                var expanded by remember { mutableStateOf(false) }
                SevenAccordion(
                    title = "Exercise Name",
                    state =
                        SevenAccordionState(
                            expanded = expanded,
                            onExpandChange = { expanded = it },
                        ),
                ) {
                    Text("Set 1: 10 reps")
                    Text("Set 2: 10 reps")
                }
            }
        }

        // Initially collapsed - content should not be visible
        composeTestRule.onNodeWithText("Exercise Name").assertIsDisplayed()
        composeTestRule.onNodeWithText("Set 1: 10 reps").assertIsNotDisplayed()

        // Click to expand
        composeTestRule.onNodeWithText("Exercise Name").performClick()
        composeTestRule.waitForIdle()

        // Content should now be visible
        composeTestRule.onNodeWithText("Set 1: 10 reps").assertIsDisplayed()
        composeTestRule.onNodeWithText("Set 2: 10 reps").assertIsDisplayed()

        // Click to collapse
        composeTestRule.onNodeWithText("Exercise Name").performClick()
        composeTestRule.waitForIdle()

        // Content should be hidden again
        composeTestRule.onNodeWithText("Set 1: 10 reps").assertIsNotDisplayed()
    }

    @Test
    fun `animation completes when expanding and collapsing`() {
        composeTestRule.setContent {
            SevenTheme {
                var expanded by remember { mutableStateOf(false) }
                SevenAccordion(
                    title = "Animated Exercise",
                    state =
                        SevenAccordionState(
                            expanded = expanded,
                            onExpandChange = { expanded = it },
                        ),
                ) {
                    Text("Content with animation")
                }
            }
        }

        // Expand and wait for animation
        composeTestRule.onNodeWithText("Animated Exercise").performClick()
        composeTestRule.waitForIdle()

        // Content should be visible after animation completes
        composeTestRule.onNodeWithText("Content with animation").assertIsDisplayed()

        // Collapse and wait for animation
        composeTestRule.onNodeWithText("Animated Exercise").performClick()
        composeTestRule.waitForIdle()

        // Content should be hidden after animation completes
        composeTestRule.onNodeWithText("Content with animation").assertIsNotDisplayed()
    }

    @Test
    fun `badge is rendered when provided`() {
        composeTestRule.setContent {
            SevenTheme {
                SevenAccordion(
                    title = "Exercise with Badge",
                    state =
                        SevenAccordionState(
                            expanded = false,
                            onExpandChange = {},
                        ),
                    badge = {
                        Text("3/3")
                    },
                ) {
                    Text("Exercise content")
                }
            }
        }

        // Verify title and badge are displayed
        composeTestRule.onNodeWithText("Exercise with Badge").assertIsDisplayed()
        composeTestRule.onNodeWithText("3/3").assertIsDisplayed()
    }

    @Test
    fun `state is preserved across configuration changes`() {
        val stateRestorationTester = StateRestorationTester(composeTestRule)

        stateRestorationTester.setContent {
            SevenTheme {
                var expanded by rememberSaveable { mutableStateOf(false) }
                SevenAccordion(
                    title = "Stateful Exercise",
                    state =
                        SevenAccordionState(
                            expanded = expanded,
                            onExpandChange = { expanded = it },
                        ),
                ) {
                    Text("Preserved content")
                }
            }
        }

        // Expand the accordion
        composeTestRule.onNodeWithText("Stateful Exercise").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Preserved content").assertIsDisplayed()

        // Simulate configuration change
        stateRestorationTester.emulateSavedInstanceStateRestore()

        // State should be preserved - content should still be visible
        composeTestRule.onNodeWithText("Stateful Exercise").assertIsDisplayed()
        composeTestRule.onNodeWithText("Preserved content").assertIsDisplayed()
    }
}
