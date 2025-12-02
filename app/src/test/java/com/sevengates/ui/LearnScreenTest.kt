package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class LearnScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `renders required lessons and handles completion`() {
        var completedLesson: String? = null
        val state =
            LearnUiState(
                tracks =
                    listOf(
                        LessonTrackUi(
                            title = "Foundation",
                            progressFraction = 0.5f,
                            lessons =
                                listOf(
                                    LessonUi(
                                        id = "foundation-baseline",
                                        title = "Baseline",
                                        description = "Readiness loop",
                                        durationLabel = "3 min",
                                        isRequired = true,
                                        requiredGateLabel = "Gate 1",
                                        completed = false,
                                    ),
                                    LessonUi(
                                        id = "foundation-load",
                                        title = "Load progression",
                                        description = "Double progression overview",
                                        durationLabel = "4 min",
                                        isRequired = false,
                                        requiredGateLabel = null,
                                        completed = true,
                                    ),
                                ),
                        ),
                    ),
            )

        composeTestRule.setContent {
            LearnScreen(state = state, onCompleteLesson = { completedLesson = it })
        }

        composeTestRule.onNodeWithTag("LearnTrack-Foundation").assertIsDisplayed()
        composeTestRule.onNodeWithTag("Lesson-foundation-baseline-Required").assertIsDisplayed()
        composeTestRule.onNodeWithText("Baseline").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mark done").performScrollTo().performClick()
        assertEquals("foundation-baseline", completedLesson)
        composeTestRule.onNodeWithTag("Lesson-foundation-load-CompletedIcon").assertIsDisplayed()
    }
}
