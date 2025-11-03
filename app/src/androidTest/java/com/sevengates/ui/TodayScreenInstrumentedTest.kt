package com.sevengates.ui

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TodayScreenInstrumentedTest {
    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun heroCardRendersAndActivatesCta() {
        var triggeredAction: CtaAction? = null
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = listOf("Trap-bar deadlift 3A-5"),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
                focusCard =
                    DailyFocusCard(
                        type = FocusType.GREEN_DAY,
                        headline = "Hit your plyo target",
                        description = "Contacts remaining: 60",
                        icon = "💥",
                        primaryCtaLabel = "Start Session",
                        primaryCtaAction = CtaAction.StartSession,
                    ),
            )

        composeRule.setContent {
            SevenTheme {
                TodayScreen(
                    state = state,
                    onDailyLogChange = {},
                    onStartSession = { triggeredAction = CtaAction.StartSession },
                    onScheduleSnack = {},
                    onViewSession = { triggeredAction = CtaAction.ViewSession },
                    onStartTest = { triggeredAction = CtaAction.StartTest },
                    onScrollToLog = { triggeredAction = CtaAction.ScrollToLog },
                    onViewWeek = { triggeredAction = CtaAction.ViewWeek },
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("Today-HeroCard").assertIsDisplayed()
        composeRule.onNodeWithText("Hit your plyo target").assertIsDisplayed()
        composeRule.onNodeWithText("Contacts remaining: 60").assertIsDisplayed()

        composeRule.onNodeWithText("Start Session").performClick()
        composeRule.waitForIdle()

        assertEquals(CtaAction.StartSession, triggeredAction)
    }
}
