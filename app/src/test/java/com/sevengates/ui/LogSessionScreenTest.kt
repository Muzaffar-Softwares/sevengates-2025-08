package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LogSessionScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `shows form heading and Save button`() {
        composeTestRule.setContent {
            LogSessionScreen(onSave = {})
        }
        composeTestRule.onNodeWithText("Log Session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save").assertIsDisplayed()
    }
}
