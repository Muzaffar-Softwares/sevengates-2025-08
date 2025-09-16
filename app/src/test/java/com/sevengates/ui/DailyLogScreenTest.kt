package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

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
}
