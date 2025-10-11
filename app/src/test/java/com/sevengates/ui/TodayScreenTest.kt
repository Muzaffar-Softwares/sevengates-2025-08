package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TodayScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `shows heading and session preview`() {
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = listOf("Protein on track")),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength - 30 min",
                        bulletPoints = listOf("Trap-bar deadlift 3A-5"),
                        primaryActionLabel = "Start strength session",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
            )
        composeTestRule.setContent {
            TodayScreen(
                state = state,
                onDailyLogChange = {},
                onStartSession = {},
                onScheduleSnack = {},
            )
        }
        composeTestRule.onNodeWithText("Today").assertIsDisplayed()
        composeTestRule.onNodeWithText("Strength - 30 min").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start strength session").assertIsDisplayed()
    }
}
