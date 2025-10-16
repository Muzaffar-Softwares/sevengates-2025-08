package com.sevengates.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TrainScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun plannerBadgesAndLessonTeaserVisible() {
        val state = sampleTrainState()

        composeRule.setContent {
            SevenTheme {
                TrainScreen(state = state, modifier = Modifier.fillMaxSize())
            }
        }

        composeRule.onNodeWithTag("TrainScreen").assertIsDisplayed()
        composeRule.onNodeWithTag("Train-Planner").assertIsDisplayed()
        composeRule.onNodeWithTag("PlannerDay-Sun").assertIsDisplayed()
        composeRule.onAllNodesWithText("G2").assertCountEquals(1)
        composeRule.onNodeWithTag("Train-WeekScorecard").assertIsDisplayed()
        composeRule.onNodeWithTag("Train-LessonTeaser", useUnmergedTree = true).assertExists()
    }

    @Test
    fun lessonTeaserHiddenWhenNotProvided() {
        val state = sampleTrainState().copy(lessonTeaser = null)

        composeRule.setContent {
            SevenTheme {
                TrainScreen(state = state, modifier = Modifier.fillMaxSize())
            }
        }

        composeRule.onAllNodesWithTag("Train-LessonTeaser", useUnmergedTree = true).assertCountEquals(0)
    }
}

private fun sampleTrainState(): TrainUiState {
    val planner =
        listOf(
            PlannerDayUi(dayLabel = "Sun", status = PlannerDayStatus.Completed, gateBadges = listOf("G1")),
            PlannerDayUi(dayLabel = "Mon", status = PlannerDayStatus.Completed, gateBadges = emptyList()),
            PlannerDayUi(dayLabel = "Tue", status = PlannerDayStatus.Upcoming, gateBadges = listOf("G2")),
        )
    val gates =
        listOf(
            GateTileState(
                gateName = "Gate 1 - Safety",
                status = GateStatus.Unlocked,
                progress = 1f,
                reason = "Calibrated onboarding",
                recommendedSession = "Maintain",
                unlockCriteria = "Keep safety streak",
            ),
            GateTileState(
                gateName = "Gate 2 - Strength",
                status = GateStatus.Suggested,
                progress = 0.5f,
                reason = "Volume trending up",
                recommendedSession = "Strength session",
                unlockCriteria = "Hit 3 sessions at RIR >= 2",
            ),
        )
    return TrainUiState(
        planner = planner,
        gateStates = gates,
        safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"),
        plyoBudget = PlyoBudgetUi(used = 1, target = 3),
        lessonTeaser =
            LessonTeaserUi(
                title = "Next lesson",
                description = "Warm-up primer",
                actionLabel = "Review lesson",
            ),
    )
}
