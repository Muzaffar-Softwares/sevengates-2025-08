package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrill
import com.sevengates.data.FoundationProgress
import com.sevengates.data.ProgressionType
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TodayScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    @org.junit.Ignore("TODO: Fix button text rendering after hero card integration - TASK-UX-016")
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
        composeTestRule.onNodeWithTag("Today-StartSession").assertIsDisplayed()
    }

    @Test
    fun `swap filters render counts`() {
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start strength session",
                        swapFilters =
                            listOf(
                                SwapFilterUi(id = "barbell", label = "Barbell", count = 2),
                                SwapFilterUi(id = "dumbbell", label = "Dumbbell", count = 1),
                            ),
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

        composeTestRule.onNodeWithTag("Today-SessionPreview").performScrollTo()
        composeTestRule.onNodeWithTag("SwapFilter-barbell").assertIsDisplayed()
        composeTestRule.onNodeWithTag("SwapFilter-dumbbell").assertIsDisplayed()
        composeTestRule.onNodeWithText("Barbell (2)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Dumbbell (1)").assertIsDisplayed()
    }

    @Test
    fun `hero card displays when focusCard is provided`() {
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
                focusCard =
                    DailyFocusCard(
                        type = FocusType.GREEN_DAY,
                        headline = "You're primed for training",
                        description = "Let's build on last week's gains",
                        icon = "💪",
                        primaryCtaLabel = "Start Session",
                        primaryCtaAction = CtaAction.StartSession,
                    ),
            )

        composeTestRule.setContent {
            TodayScreen(
                state = state,
                onDailyLogChange = {},
                onStartSession = {},
                onScheduleSnack = {},
            )
        }

        composeTestRule.onNodeWithTag("Today-HeroCard").assertIsDisplayed()
        composeTestRule.onNodeWithText("You're primed for training").assertIsDisplayed()
        composeTestRule.onNodeWithText("Let's build on last week's gains").assertIsDisplayed()
    }

    @Test
    fun `today foundation block does not render exercise demos by default`() {
        val foundationDrill =
            FoundationDrill(
                id = "hiphinge_l1",
                category = FoundationCategory.HIP_HINGE,
                level = 1,
                name = "Hip Hinge Drill",
                prescription = "2 reps",
                progressionType = ProgressionType.ECCENTRIC,
                cues = listOf("Stay long through the spine"),
            )
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
                foundationState =
                    FoundationUiState(
                        drills = listOf(foundationDrill),
                        progress =
                            FoundationProgress(
                                levelByCategory = FoundationCategory.entries.associateWith { 1 },
                                streakDays = 0,
                                lastCompletedDate = null,
                            ),
                        tagline = "Test tagline",
                        isCompleted = false,
                        expandedDrillId = foundationDrill.id,
                    ),
            )

        composeTestRule.setContent {
            SevenTheme {
                TodayScreen(
                    state = state,
                    onDailyLogChange = {},
                    onStartSession = {},
                    onScheduleSnack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("ExerciseDemoCard-${foundationDrill.id}").assertDoesNotExist()
    }

    @Test
    fun `hero card triggers mapped primary action`() {
        var triggered: CtaAction? = null
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
                focusCard =
                    DailyFocusCard(
                        type = FocusType.HABIT_REMINDER,
                        headline = "Log your sleep and nutrition",
                        description = "Keep your plan accurate with daily habits",
                        icon = "✅",
                        primaryCtaLabel = "Quick Log",
                        primaryCtaAction = CtaAction.ScrollToLog,
                    ),
            )

        composeTestRule.setContent {
            TodayScreen(
                state = state,
                onDailyLogChange = {},
                onStartSession = { triggered = CtaAction.StartSession },
                onScheduleSnack = {},
                onViewSession = { triggered = CtaAction.ViewSession },
                onStartTest = { triggered = CtaAction.StartTest },
                onViewWeek = { triggered = CtaAction.ViewWeek },
                dailyLogOffsetProvider = { triggered = CtaAction.ScrollToLog },
            )
        }

        composeTestRule.onNodeWithText("Quick Log").performClick()

        assertEquals(CtaAction.ScrollToLog, triggered)
    }

    @Test
    fun heroCardRendersAndActivatesCta_whenFocusCardProvided() {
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

        composeTestRule.setContent {
            SevenTheme {
                TodayScreen(
                    state = state,
                    onDailyLogChange = {},
                    onStartSession = { triggeredAction = CtaAction.StartSession },
                    onScheduleSnack = {},
                    onViewSession = { triggeredAction = CtaAction.ViewSession },
                    onStartTest = { triggeredAction = CtaAction.StartTest },
                    onViewWeek = { triggeredAction = CtaAction.ViewWeek },
                    dailyLogOffsetProvider = { triggeredAction = CtaAction.ScrollToLog },
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("Today-HeroCard").assertIsDisplayed()
        composeTestRule.onNodeWithText("Hit your plyo target").assertIsDisplayed()
        composeTestRule.onNodeWithText("Contacts remaining: 60").assertIsDisplayed()

        composeTestRule.onNodeWithText("Start Session").performClick()
        composeTestRule.waitForIdle()

        assertEquals(CtaAction.StartSession, triggeredAction)
    }

    @Test
    fun `readiness section displays with signals`() {
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
                readinessSignals =
                    listOf(
                        ReadinessSignal(
                            id = "sleep",
                            label = "Sleep",
                            value = "8.0h (target 7-9h)",
                            status = SignalStatus.GREEN,
                            monogram = "Z",
                            explanation = "Sleep impacts recovery",
                        ),
                    ),
            )

        composeTestRule.setContent {
            TodayScreen(
                state = state,
                onDailyLogChange = {},
                onStartSession = {},
                onScheduleSnack = {},
            )
        }

        composeTestRule.onNodeWithTag("Today-ReadinessSection").assertIsDisplayed()
        composeTestRule.onNodeWithText("Readiness snapshot").assertIsDisplayed()
    }

    @Test
    fun `before readiness submit shows readiness card and hides recommendation card`() {
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
                microdoseReadiness = MicrodoseReadinessUiState(submittedForToday = false),
                microdoseRecommendation =
                    MicrodoseRecommendationUiState(
                        sessionTypeLabel = "Zone 5",
                        durationMinutes = 15,
                        reasonText = "Should stay hidden until readiness is submitted.",
                    ),
            )

        composeTestRule.setContent {
            TodayScreen(
                state = state,
                onDailyLogChange = {},
                onStartSession = {},
                onScheduleSnack = {},
            )
        }

        composeTestRule.onNodeWithTag("Today-MicrodoseReadinessCard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("Today-MicrodoseRecommendationCard").assertDoesNotExist()
    }

    @Test
    fun `after readiness submit shows recommendation and reason text`() {
        val reason = "Zone 5 intervals recommended to improve VO2max."
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(),
                microdoseReadiness = MicrodoseReadinessUiState(submittedForToday = true),
                microdoseRecommendation =
                    MicrodoseRecommendationUiState(
                        sessionTypeLabel = "Zone 5",
                        durationMinutes = 15,
                        reasonText = reason,
                    ),
            )

        composeTestRule.setContent {
            TodayScreen(
                state = state,
                onDailyLogChange = {},
                onStartSession = {},
                onScheduleSnack = {},
            )
        }

        composeTestRule.onNodeWithTag("Today-MicrodoseRecommendationCard").performScrollTo()
        composeTestRule.onNodeWithTag("Today-MicrodoseRecommendationCard").assertIsDisplayed()
        composeTestRule.onNodeWithText(reason).assertIsDisplayed()
    }

    @Test
    @org.junit.Ignore("TODO: Fix streak badge rendering - TASK-UX-016")
    fun `daily log shows streak badge when streak is positive`() {
        val state =
            TodayUiState(
                readiness = ReadinessSummary(headline = "Ready", details = emptyList()),
                sessionPreview =
                    SessionPlanPreview(
                        headline = "Strength",
                        bulletPoints = emptyList(),
                        primaryActionLabel = "Start",
                    ),
                snackDueCount = 0,
                dailyLog = DailyLogEntry(weeklyStreak = 5),
            )

        composeTestRule.setContent {
            TodayScreen(
                state = state,
                onDailyLogChange = {},
                onStartSession = {},
                onScheduleSnack = {},
            )
        }

        composeTestRule.onNodeWithTag("Today-DailyLog").assertIsDisplayed()
        composeTestRule.onNodeWithText("🔥 5 day streak").assertIsDisplayed()
    }
}
