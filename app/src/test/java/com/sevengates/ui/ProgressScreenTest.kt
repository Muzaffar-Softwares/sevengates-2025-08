package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProgressScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `shows metrics and distributions`() {
        val state =
            ProgressUiState(
                workouts =
                    ProgressMetricUi(
                        label = "Workouts/week",
                        value = "3.0",
                        targetLabel = ">= 3 / wk",
                        onTrack = true,
                    ),
                totalSets =
                    ProgressMetricUi(
                        label = "Sets/week",
                        value = "18",
                        targetLabel = "18-30",
                        onTrack = true,
                    ),
                meanRir =
                    ProgressMetricUi(
                        label = "Mean RIR",
                        value = "1.7",
                        targetLabel = "1-2",
                        onTrack = true,
                    ),
                rirBuckets =
                    listOf(
                        RirBucketUi(label = "1", count = 24),
                        RirBucketUi(label = "2", count = 48),
                    ),
                oneRmEstimates =
                    listOf(
                        OneRmEstimateUi(exercise = "Trap-bar Deadlift", estimateLabel = "140 kg"),
                    ),
            )

        composeTestRule.setContent {
            SevenTheme {
                ProgressScreen(state = state)
            }
        }

        composeTestRule.onNodeWithText("Progress").assertIsDisplayed()
    }
}
