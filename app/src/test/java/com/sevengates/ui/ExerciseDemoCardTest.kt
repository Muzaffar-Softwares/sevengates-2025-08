package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.sevengates.data.ExerciseDemoAsset
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ExerciseDemoCardTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `renders video state when a video asset path is present`() {
        composeTestRule.setContent {
            SevenTheme {
                ExerciseDemoCard(
                    demo =
                        ExerciseDemoAsset(
                            key = "hiphinge_l1",
                            title = "Step-Down",
                            videoAssetPath = "exercise_demos/foundation/hiphinge_l1.mp4",
                            whatToNotice = "Control the descent through the stance leg.",
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag("ExerciseDemoCard-hiphinge_l1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ExerciseDemoCard-hiphinge_l1-video").assertIsDisplayed()
        composeTestRule.onNodeWithText("Control the descent through the stance leg.").assertIsDisplayed()
    }

    @Test
    fun `renders poster state when only a poster asset path is present`() {
        composeTestRule.setContent {
            SevenTheme {
                ExerciseDemoCard(
                    demo =
                        ExerciseDemoAsset(
                            key = "balance_l1",
                            title = "Single-Leg Stance",
                            posterAssetPath = "exercise_demos/foundation/balance_l1.png",
                            whatToNotice = "Stand tall and stay quiet through the foot.",
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag("ExerciseDemoCard-balance_l1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ExerciseDemoCard-balance_l1-poster").assertIsDisplayed()
    }

    @Test
    fun `renders placeholder state when no media paths are available`() {
        composeTestRule.setContent {
            SevenTheme {
                ExerciseDemoCard(
                    demo =
                        ExerciseDemoAsset(
                            key = "bench-press",
                            title = "Bench Press",
                            whatToNotice = "Keep shoulders packed and wrists stacked.",
                        ),
                )
            }
        }

        composeTestRule.onNodeWithTag("ExerciseDemoCard-bench-press").assertIsDisplayed()
        composeTestRule.onNodeWithTag("ExerciseDemoCard-bench-press-placeholder").assertIsDisplayed()
        composeTestRule.onNodeWithText("Keep shoulders packed and wrists stacked.").assertIsDisplayed()
    }
}
