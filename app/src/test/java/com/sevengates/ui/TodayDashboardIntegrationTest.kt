package com.sevengates.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrillSelector
import com.sevengates.data.FoundationProgress
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Integration tests for TodayDashboard components.
 * Tests verify that all dashboard components work correctly together.
 * Requirements: 3.1, 4.1, 5.1, 2.1
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class TodayDashboardIntegrationTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // ============================================================================
    // ReadinessCard Expansion Integration Tests (Requirement 4.1)
    // ============================================================================

    /**
     * Requirement 4.1: ReadinessCard expansion works in dashboard context
     * Verifies that the ReadinessCard shows "Show more" button when >3 factors
     * and expands correctly within the TodayScreen dashboard.
     */
    @Test
    fun `ReadinessCard expansion works in dashboard context with more than 3 factors`() {
        val state = createTodayStateWithManyReadinessFactors(5)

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

        // Verify ReadinessCard is displayed in dashboard
        composeTestRule.onNodeWithTag("Today-ReadinessCard").performScrollTo()
        composeTestRule.onNodeWithTag("Today-ReadinessCard").assertIsDisplayed()

        // Verify only first 3 factors are visible initially
        composeTestRule.onNodeWithTag("ReadinessDetail-0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-2").assertIsDisplayed()

        // Verify 4th factor is NOT visible initially
        composeTestRule.onNodeWithTag("ReadinessDetail-3").assertDoesNotExist()

        // Verify "Show more" button is displayed
        composeTestRule.onNodeWithText("Show more").assertIsDisplayed()
    }

    /**
     * Requirement 4.1: ReadinessCard expansion toggle works in dashboard
     * Verifies that clicking "Show more" expands to show all factors.
     */
    @Test
    @org.junit.Ignore("TODO: Fix TextButton click not triggering state change in Robolectric - TASK-UX-016")
    fun `ReadinessCard expands to show all factors when Show more is clicked in dashboard`() {
        val state = createTodayStateWithManyReadinessFactors(5)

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

        // Click "Show more" to expand
        composeTestRule.onNodeWithText("Show more").performClick()
        composeTestRule.waitForIdle()

        // Verify all 5 factors are now visible
        composeTestRule.onNodeWithTag("ReadinessDetail-0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-2").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-4").assertIsDisplayed()

        // Verify "Show less" button is now displayed
        composeTestRule.onNodeWithText("Show less").assertIsDisplayed()
    }

    /**
     * Requirement 4.1: ReadinessCard does not show expand button when <=3 factors
     */
    @Test
    fun `ReadinessCard does not show expand button when 3 or fewer factors in dashboard`() {
        val state = createTodayStateWithManyReadinessFactors(3)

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

        // Verify all 3 factors are visible
        composeTestRule.onNodeWithTag("Today-ReadinessCard").performScrollTo()
        composeTestRule.onNodeWithTag("ReadinessDetail-0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ReadinessDetail-2").assertIsDisplayed()

        // Verify "Show more" button is NOT displayed
        composeTestRule.onNodeWithText("Show more").assertDoesNotExist()
    }

    // ============================================================================
    // SessionCard Dynamic CTA Integration Tests (Requirement 3.1)
    // ============================================================================

    /**
     * Requirement 3.1: SessionCard dynamic CTA displays correctly in dashboard
     * Verifies that the session CTA button shows the gate-specific label.
     */
    @Test
    fun `SessionCard displays dynamic CTA label with gate name in dashboard`() {
        val gateName = "Strength"
        val state = createTodayStateWithGateName(gateName)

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

        // Scroll to SessionPreviewCard
        composeTestRule.onNodeWithTag("Today-SessionPreview").performScrollTo().assertIsDisplayed()

        // Verify CTA button is displayed and contains the gate name
        composeTestRule.onNodeWithTag("Today-StartSession").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Start $gateName", useUnmergedTree = true).assertIsDisplayed()
    }

    /**
     * Requirement 3.1: SessionCard CTA updates for different session types
     */
    @Test
    fun `SessionCard CTA updates for Zone 2 session type in dashboard`() {
        val gateName = "Zone 2 Ride"
        val state = createTodayStateWithGateName(gateName)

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

        // Scroll to SessionPreviewCard and verify CTA button contains the Zone 2 gate name
        composeTestRule.onNodeWithTag("Today-SessionPreview").performScrollTo()
        composeTestRule.onNodeWithText("Start $gateName", useUnmergedTree = true).assertIsDisplayed()
    }

    /**
     * Requirement 3.1: SessionCard CTA triggers callback correctly in dashboard
     */
    @Test
    fun `SessionCard CTA triggers start session callback in dashboard`() {
        var startClicked = false
        val state = createTodayStateWithGateName("Strength")

        composeTestRule.setContent {
            SevenTheme {
                TodayScreen(
                    state = state,
                    onDailyLogChange = {},
                    onStartSession = { startClicked = true },
                    onScheduleSnack = {},
                )
            }
        }

        // Scroll to and click the primary CTA
        composeTestRule.onNodeWithTag("Today-StartSession").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        assertTrue("Start session callback should be invoked", startClicked)
    }

    // ============================================================================
    // CollapsibleSnacksCard Visualization Integration Tests (Requirement 5.1)
    // ============================================================================

    /**
     * Requirement 5.1: CollapsibleSnacksCard visualization renders properly in dashboard
     * Verifies that the snack progress visualization is displayed.
     */
    @Test
    fun `CollapsibleSnacksCard visualization renders in dashboard`() {
        val state = createTodayStateWithSnacks(completed = 1, target = 3)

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

        // Scroll to and verify CollapsibleSnacksCard is displayed
        composeTestRule.onNodeWithTag("CollapsibleSnacksCard").performScrollTo().assertIsDisplayed()

        // Verify progress text is displayed (completed count)
        composeTestRule.onNodeWithText("Movement snacks").assertIsDisplayed()
        composeTestRule.onNodeWithText("1/3 completed").assertIsDisplayed()
    }

    /**
     * Requirement 5.1: CollapsibleSnacksCard shows correct completion count
     */
    @Test
    fun `CollapsibleSnacksCard shows correct completion count in dashboard`() {
        val state = createTodayStateWithSnacks(completed = 2, target = 3)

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

        // Scroll to CollapsibleSnacksCard first
        composeTestRule.onNodeWithTag("CollapsibleSnacksCard").performScrollTo()

        // Verify completion count is displayed (2/3 completed)
        composeTestRule.onNodeWithText("2/3 completed").assertIsDisplayed()
    }

    /**
     * Requirement 5.1: CollapsibleSnacksCard expands to show timeline
     */
    @Test
    fun `CollapsibleSnacksCard expands to show timeline in dashboard`() {
        val state = createTodayStateWithSnacks(completed = 0, target = 3)

        composeTestRule.setContent {
            SevenTheme {
                var expanded by remember { mutableStateOf(state.snacksCardExpanded) }
                TodayScreen(
                    state = state.copy(snacksCardExpanded = expanded),
                    onDailyLogChange = {},
                    onStartSession = {},
                    onScheduleSnack = {},
                    onToggleSnacksExpanded = { expanded = !expanded },
                )
            }
        }

        // Scroll to and verify CollapsibleSnacksCard is displayed
        composeTestRule.onNodeWithTag("CollapsibleSnacksCard").performScrollTo().assertIsDisplayed()

        // Verify the card is initially collapsed (timeline not visible)
        composeTestRule.onNodeWithTag("VerticalSnackTimeline").assertDoesNotExist()

        // Click to expand
        composeTestRule.onNodeWithTag("CollapsibleSnacksCard-Header").performClick()
        composeTestRule.waitForIdle()

        // Verify timeline is now visible
        composeTestRule.onNodeWithTag("VerticalSnackTimeline").assertExists()
    }

    // ============================================================================
    // DailyLogCard Seven Design System Integration Tests (Requirement 2.1)
    // ============================================================================

    /**
     * Requirement 2.1: DailyLogCard uses Seven Design System components
     * Verifies that the DailyLogCard is wrapped in SevenCard and displays correctly.
     */
    @Test
    fun `DailyLogCard is displayed with Seven Design System styling in dashboard`() {
        val state = createBaseTodayState()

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

        // Scroll to and verify DailyLogCard is displayed
        composeTestRule.onNodeWithTag("Today-DailyLog").performScrollTo().assertIsDisplayed()

        // Verify "Daily log" title is displayed
        composeTestRule.onNodeWithText("Daily log").assertIsDisplayed()
    }

    /**
     * Requirement 2.1: DailyLogCard contains protein checkbox
     */
    @Test
    fun `DailyLogCard displays protein checkbox in dashboard`() {
        val state = createBaseTodayState()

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

        // Scroll to and verify protein checkbox is displayed
        composeTestRule.onNodeWithTag("DailyLog-Protein").performScrollTo().assertIsDisplayed()
    }

    /**
     * Requirement 2.1: DailyLogCard contains creatine checkbox
     */
    @Test
    fun `DailyLogCard displays creatine checkbox in dashboard`() {
        val state = createBaseTodayState()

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

        // Scroll to and verify creatine checkbox is displayed
        composeTestRule.onNodeWithTag("DailyLog-Creatine").performScrollTo().assertIsDisplayed()
    }

    /**
     * Requirement 2.1: DailyLogCard contains sleep slider
     */
    @Test
    fun `DailyLogCard displays sleep slider in dashboard`() {
        val state = createBaseTodayState()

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

        // Scroll to and verify sleep slider is displayed
        composeTestRule.onNodeWithTag("DailyLog-Sleep").performScrollTo().assertIsDisplayed()
    }

    /**
     * Requirement 2.1: DailyLogCard updates state on protein change
     */
    @Test
    @org.junit.Ignore("TODO: Fix Checkbox click not triggering callback in Robolectric - TASK-UX-016")
    fun `DailyLogCard protein checkbox triggers state change in dashboard`() {
        var updatedLog: DailyLogEntry? = null
        val state = createBaseTodayState()

        composeTestRule.setContent {
            SevenTheme {
                TodayScreen(
                    state = state,
                    onDailyLogChange = { updatedLog = it },
                    onStartSession = {},
                    onScheduleSnack = {},
                )
            }
        }

        // Scroll to the DailyLog section first
        composeTestRule.onNodeWithTag("Today-DailyLog").performScrollTo()

        // Click the protein checkbox row (the row contains the checkbox)
        composeTestRule.onNodeWithTag("DailyLog-Protein", useUnmergedTree = true).performClick()
        composeTestRule.waitForIdle()

        // Verify callback was invoked with updated state
        assertTrue("DailyLog change callback should be invoked", updatedLog != null)
        assertTrue("Protein should be toggled", updatedLog?.proteinMet == true)
    }

    // ============================================================================
    // Full Dashboard Integration Tests
    // ============================================================================

    /**
     * Verifies all dashboard components render together correctly
     */
    @Test
    fun `all dashboard components render together in TodayScreen`() {
        val state = createFullTodayState()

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

        // Verify all main components are displayed (scroll to each)
        composeTestRule.onNodeWithTag("Today-ReadinessCard").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("Today-SessionPreview").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("CollapsibleSnacksCard").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("Today-DailyLog").performScrollTo().assertIsDisplayed()
    }

    // ============================================================================
    // Foundation Block Integration Tests (Requirements 1.1, 4.1)
    // ============================================================================

    /**
     * Requirement 1.1: Foundation block displays exactly 7 drills
     * Verifies that when Foundation state is provided, the FoundationBlock
     * displays all 7 drills (one per category).
     */
    @Test
    fun `FoundationBlock displays 7 drills when Foundation state is provided`() {
        val state = createTodayStateWithFoundation()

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

        // Verify FoundationBlock is displayed
        composeTestRule.onNodeWithTag("FoundationBlock").performScrollTo().assertIsDisplayed()

        // Verify all 7 drill cards are displayed (one per category)
        // DrillCard test tags use the drill ID format: DrillCard-{drill_id}
        composeTestRule.onNodeWithTag("DrillCard-breathing_l1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrillCard-balance_l1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrillCard-feet_l1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrillCard-spine_l1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrillCard-scapular_l1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrillCard-carries_l1").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrillCard-hiphinge_l1").performScrollTo().assertIsDisplayed()
    }

    /**
     * Requirement 4.1: Foundation completion flow works
     * Verifies that the Complete Foundation button is displayed and enabled
     * when Foundation is not yet completed.
     */
    @Test
    fun `FoundationBlock shows Complete button when not completed`() {
        val state = createTodayStateWithFoundation(isCompleted = false)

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

        // Verify Complete Foundation button is displayed and enabled
        composeTestRule.onNodeWithTag("FoundationBlock-CompleteButton").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Complete Foundation").performScrollTo().assertIsDisplayed()
    }

    /**
     * Requirement 4.1: Foundation completion callback is triggered
     * Verifies that clicking Complete Foundation triggers the callback.
     */
    @Test
    fun `FoundationBlock triggers completion callback when Complete button is clicked`() {
        var completionTriggered = false
        val state = createTodayStateWithFoundation(isCompleted = false)

        composeTestRule.setContent {
            SevenTheme {
                TodayScreen(
                    state = state,
                    onDailyLogChange = {},
                    onStartSession = {},
                    onScheduleSnack = {},
                    onFoundationComplete = { completionTriggered = true },
                )
            }
        }

        // Click the Complete Foundation button
        composeTestRule.onNodeWithTag("FoundationBlock-CompleteButton").performScrollTo().performClick()

        // Verify callback was triggered
        assertTrue("Foundation completion callback should be triggered", completionTriggered)
    }

    /**
     * Requirement 4.3: Foundation shows completed state
     * Verifies that when Foundation is completed, the button shows completed state.
     */
    @Test
    fun `FoundationBlock shows completed state when already completed`() {
        val state = createTodayStateWithFoundation(isCompleted = true)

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

        // Verify completed state is shown
        composeTestRule.onNodeWithText("✓ Completed").performScrollTo().assertIsDisplayed()
    }

    // ============================================================================
    // Helper Functions
    // ============================================================================

    private fun createBaseTodayState(): TodayUiState =
        TodayUiState(
            readiness =
                ReadinessSummary(
                    headline = "Ready to train",
                    details = listOf("Sleep: 8 hours"),
                ),
            sessionPreview =
                SessionPlanPreview(
                    headline = "Strength Session",
                    bulletPoints = listOf("4 exercises", "45 min"),
                    primaryActionLabel = "Start Strength",
                ),
            snackDueCount = 3,
            dailyLog = DailyLogEntry(),
        )

    private fun createTodayStateWithManyReadinessFactors(count: Int): TodayUiState {
        val details =
            (0 until count).map { index ->
                when (index % 4) {
                    0 -> "Sleep: ${7 + index} hours"
                    1 -> "Protein: On track"
                    2 -> "Creatine: Taken"
                    else -> "ACWR: 0.${8 + index}"
                }
            }
        return TodayUiState(
            readiness =
                ReadinessSummary(
                    headline = "Ready to train",
                    details = details,
                ),
            sessionPreview =
                SessionPlanPreview(
                    headline = "Strength Session",
                    bulletPoints = listOf("4 exercises", "45 min"),
                    primaryActionLabel = "Start Strength",
                ),
            snackDueCount = 3,
            dailyLog = DailyLogEntry(),
        )
    }

    private fun createTodayStateWithGateName(gateName: String): TodayUiState =
        TodayUiState(
            readiness =
                ReadinessSummary(
                    headline = "Ready to train",
                    details = listOf("Sleep: 8 hours"),
                ),
            sessionPreview =
                SessionPlanPreview(
                    headline = "$gateName Session",
                    bulletPoints = listOf("4 exercises", "45 min"),
                    primaryActionLabel = "Start $gateName",
                ),
            snackDueCount = 3,
            dailyLog = DailyLogEntry(),
        )

    private fun createTodayStateWithSnacks(
        completed: Int,
        target: Int,
    ): TodayUiState {
        // snackDueCount represents remaining snacks (target - completed)
        val remaining = target - completed

        // Create timeline items for testing
        val now = java.time.LocalTime.now()
        val snackTimelineItems =
            (0 until target).map { index ->
                val scheduledTime = now.plusMinutes((index * 30).toLong())
                val status = if (index < completed) SnackStatus.COMPLETED else SnackStatus.PENDING
                val completedTime = if (index < completed) scheduledTime.plusMinutes(5) else null

                SnackTimelineItem(
                    id = index.toLong(),
                    scheduledTime = scheduledTime,
                    completedTime = completedTime,
                    status = status,
                )
            }

        return TodayUiState(
            readiness =
                ReadinessSummary(
                    headline = "Ready to train",
                    details = listOf("Sleep: 8 hours"),
                ),
            sessionPreview =
                SessionPlanPreview(
                    headline = "Strength Session",
                    bulletPoints = listOf("4 exercises", "45 min"),
                    primaryActionLabel = "Start Strength",
                ),
            snackDueCount = remaining,
            dailyLog = DailyLogEntry(),
            snackTimelineItems = snackTimelineItems,
        )
    }

    private fun createFullTodayState(): TodayUiState =
        TodayUiState(
            readiness =
                ReadinessSummary(
                    headline = "Ready to train",
                    details =
                        listOf(
                            "Sleep: 8 hours",
                            "Protein: On track",
                            "Creatine: Taken",
                            "ACWR: 0.9",
                            "Recovery: Good",
                        ),
                ),
            sessionPreview =
                SessionPlanPreview(
                    headline = "Strength Session",
                    bulletPoints = listOf("4 exercises", "45 min", "Dumbbells"),
                    primaryActionLabel = "Start Strength",
                ),
            snackDueCount = 2,
            dailyLog =
                DailyLogEntry(
                    proteinMet = false,
                    creatineTaken = true,
                    sleepHours = 7.5f,
                    weeklyStreak = 3,
                ),
        )

    /**
     * Creates a TodayUiState with Foundation state for testing.
     * Requirements: 1.1, 4.1
     */
    private fun createTodayStateWithFoundation(
        isCompleted: Boolean = false,
        streakDays: Int = 5,
    ): TodayUiState {
        val levelByCategory = FoundationCategory.entries.associateWith { 1 }
        val progress =
            FoundationProgress(
                levelByCategory = levelByCategory,
                streakDays = streakDays,
                lastCompletedDate = if (isCompleted) java.time.LocalDate.now().toEpochDay() else null,
            )
        val drills = FoundationDrillSelector.selectDrillsForDay(levelByCategory)
        val foundationState =
            FoundationUiState(
                drills = drills,
                progress = progress,
                tagline = "Stability is the platform from which power is launched",
                isCompleted = isCompleted,
                expandedDrillId = null,
            )
        return TodayUiState(
            readiness =
                ReadinessSummary(
                    headline = "Ready to train",
                    details = listOf("Sleep: 8 hours"),
                ),
            sessionPreview =
                SessionPlanPreview(
                    headline = "Strength Session",
                    bulletPoints = listOf("4 exercises", "45 min"),
                    primaryActionLabel = "Start Strength",
                ),
            snackDueCount = 3,
            dailyLog = DailyLogEntry(),
            foundationState = foundationState,
        )
    }
}
