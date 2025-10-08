package com.sevengates.ui

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.ui.testing.assertMinTouchTarget
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TodayScreenAccessibilityTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun startSessionButton_hasMinimumTouchTarget_light() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = false) {
                TodayScreen(state = sampleState(), onDailyLogChange = {}, onStartSession = {}, onScheduleSnack = {})
            }
        }

        assertStartSessionButton()
    }

    @Test
    fun startSessionButton_hasMinimumTouchTarget_dark() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = true) {
                TodayScreen(state = sampleState(), onDailyLogChange = {}, onStartSession = {}, onScheduleSnack = {})
            }
        }

        assertStartSessionButton()
    }

    private fun assertStartSessionButton() {
        val startNode = composeTestRule.onNodeWithTag("Today-StartSession")
        startNode.assert(hasClickAction())
        startNode.assertMinTouchTarget()
    }

    private fun sampleState(): TodayUiState =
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
}
