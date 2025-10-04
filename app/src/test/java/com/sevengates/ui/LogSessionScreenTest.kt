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
class LogSessionScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `shows session editor and Save button`() {
        composeTestRule.setContent {
            SevenTheme {
                LogSessionScreen(
                    draft =
                        SessionLogDraft(
                            sets =
                                listOf(
                                    SetLogDraft(
                                        exercise = "Trap-bar Deadlift",
                                        setNumber = 1,
                                        targetReps = 5,
                                        targetWeightKg = 40f,
                                        completedReps = 5,
                                        weightKg = 40f,
                                    ),
                                ),
                            durationMinutes = 30,
                            perceivedExertion = 6,
                        ),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRpeChange = {},
                    onSave = {},
                    onScheduleSnack = {},
                )
            }
        }
        composeTestRule.onNodeWithText("Log strength session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save session").assertIsDisplayed()
    }
}
