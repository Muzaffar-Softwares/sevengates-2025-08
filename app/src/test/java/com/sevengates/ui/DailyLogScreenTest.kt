package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class DailyLogScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun `renders nutrition checkboxes and sleep slider`() {
        compose.setContent {
            DailyLogScreen(
                proteinMet = false,
                creatineTaken = false,
                sleepHours = 0f,
                onProteinChange = {},
                onCreatineChange = {},
                onSleepChange = {},
            )
        }
        compose.onNodeWithTag("DailyLog-Protein").assertIsDisplayed()
        compose.onNodeWithTag("DailyLog-Creatine").assertIsDisplayed()
        compose.onNodeWithTag("DailyLog-Sleep").assertIsDisplayed()
        compose.onNodeWithTag("DailyLog-WeeklyInsights").assertIsDisplayed()
    }

    // ============================================================
    // Migration Tests - These tests verify Seven Design System usage
    // Requirements: 2.1, 2.2, 2.3, 2.4, 2.5
    // ============================================================

    @Test
    fun `sleep slider uses SevenSlider component with proper test tag`() {
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = false,
                    creatineTaken = false,
                    sleepHours = 7f,
                    onProteinChange = {},
                    onCreatineChange = {},
                    onSleepChange = {},
                )
            }
        }
        // SevenSlider should be tagged with DailyLog-SevenSlider-Sleep
        // This test will fail until Material Slider is replaced with SevenSlider
        compose.onNodeWithTag("DailyLog-SevenSlider-Sleep").assertIsDisplayed()
    }

    @Test
    fun `numeric value is displayed prominently above sleep slider`() {
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = false,
                    creatineTaken = false,
                    sleepHours = 8f,
                    onProteinChange = {},
                    onCreatineChange = {},
                    onSleepChange = {},
                )
            }
        }
        // The numeric value should be displayed using SevenText with prominent styling
        // SevenSlider's valueLabel should show "8 hours" prominently
        compose.onNodeWithTag("DailyLog-SleepValue").assertIsDisplayed()
        compose.onNodeWithText("8 hours").assertIsDisplayed()
    }

    @Test
    fun `daily log screen is wrapped in SevenCard with consistent padding`() {
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = false,
                    creatineTaken = false,
                    sleepHours = 7f,
                    onProteinChange = {},
                    onCreatineChange = {},
                    onSleepChange = {},
                )
            }
        }
        // DailyLogScreen should be wrapped in SevenCard
        // This test will fail until SevenCard wrapping is added
        compose.onNodeWithTag("DailyLog-Card").assertIsDisplayed()
    }

    @Test
    fun `checkbox uses Seven Design System styling with proper interaction`() {
        var proteinChecked = false
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = proteinChecked,
                    creatineTaken = false,
                    sleepHours = 7f,
                    onProteinChange = { proteinChecked = it },
                    onCreatineChange = {},
                    onSleepChange = {},
                )
            }
        }
        // Checkbox should use Seven Design System equivalent (SevenChip or styled checkbox)
        // with proper test tag for Seven Design System component
        compose.onNodeWithTag("DailyLog-SevenToggle-Protein").assertIsDisplayed()
        compose.onNodeWithTag("DailyLog-SevenToggle-Protein").assertIsEnabled()
    }

    @Test
    fun `creatine checkbox uses Seven Design System styling`() {
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = false,
                    creatineTaken = true,
                    sleepHours = 7f,
                    onProteinChange = {},
                    onCreatineChange = {},
                    onSleepChange = {},
                )
            }
        }
        // Creatine toggle should use Seven Design System component
        compose.onNodeWithTag("DailyLog-SevenToggle-Creatine").assertIsDisplayed()
    }

    @Test
    fun `checkbox toggle state is reflected correctly with Seven Design System`() {
        var proteinChecked = false
        var creatineChecked = true
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = proteinChecked,
                    creatineTaken = creatineChecked,
                    sleepHours = 7f,
                    onProteinChange = { proteinChecked = it },
                    onCreatineChange = { creatineChecked = it },
                    onSleepChange = {},
                )
            }
        }
        // Seven Design System toggles should reflect their state
        // Protein is unchecked, Creatine is checked
        compose.onNodeWithTag("DailyLog-SevenToggle-Protein").assertIsOff()
        compose.onNodeWithTag("DailyLog-SevenToggle-Creatine").assertIsOn()
    }

    @Test
    fun `sleep slider displays anchor labels for key values`() {
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = false,
                    creatineTaken = false,
                    sleepHours = 7f,
                    onProteinChange = {},
                    onCreatineChange = {},
                    onSleepChange = {},
                )
            }
        }
        // SevenSlider should display anchor labels at key points (0, 6, 8, 12)
        compose.onNodeWithText("0h").assertIsDisplayed()
        compose.onNodeWithText("6h").assertIsDisplayed()
        compose.onNodeWithText("8h").assertIsDisplayed()
        compose.onNodeWithText("12h").assertIsDisplayed()
    }

    @Test
    fun `accessibility content descriptions are maintained for toggles`() {
        compose.setContent {
            SevenTheme {
                DailyLogScreen(
                    proteinMet = false,
                    creatineTaken = false,
                    sleepHours = 7f,
                    onProteinChange = {},
                    onCreatineChange = {},
                    onSleepChange = {},
                )
            }
        }
        // Content descriptions should be maintained for accessibility
        compose.onNodeWithContentDescription("Protein target met").assertIsDisplayed()
        compose.onNodeWithContentDescription("Creatine taken").assertIsDisplayed()
    }
}
