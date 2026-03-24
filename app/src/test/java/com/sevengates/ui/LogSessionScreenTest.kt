package com.sevengates.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.sevengates.data.ExerciseDemoAsset
import com.sevengates.data.ExerciseDemoCatalog
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertTrue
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
                            draftId = "strength-2025-01-01",
                            sets =
                                listOf(
                                    SetLogDraft(
                                        id = "set-deadlift",
                                        exercise = "Trap-bar Deadlift",
                                        setNumber = 1,
                                        targetRepsLow = 5,
                                        targetRepsHigh = 8,
                                        targetWeightKg = 40f,
                                        completedReps = 5,
                                        weightKg = 40f,
                                        rir = 2,
                                    ),
                                ),
                            durationMinutes = 30,
                            activeToast = null,
                            missingRirSetIds = emptySet(),
                        ),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = {},
                )
            }
        }
        composeTestRule.onNodeWithText("Log strength session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Save session").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `shows RIR reminder when missing`() {
        composeTestRule.setContent {
            SevenTheme {
                LogSessionScreen(
                    draft =
                        SessionLogDraft(
                            draftId = "strength-2025-01-01",
                            sets =
                                listOf(
                                    SetLogDraft(
                                        id = "set-missing",
                                        exercise = "Trap-bar Deadlift",
                                        setNumber = 1,
                                        targetRepsLow = 5,
                                        targetRepsHigh = 8,
                                        targetWeightKg = 40f,
                                        completedReps = 5,
                                        weightKg = 40f,
                                        rirRequired = true,
                                        rir = null,
                                    ),
                                ),
                            durationMinutes = 30,
                            activeToast = null,
                            missingRirSetIds = setOf("set-missing"),
                        ),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("LogSession-Save").assertIsNotEnabled()
    }

    @Test
    fun `shows back button and invokes callback`() {
        var backPressed = false
        composeTestRule.setContent {
            SevenTheme {
                LogSessionScreen(
                    draft =
                        SessionLogDraft(
                            draftId = "strength-2025-01-01",
                            sets =
                                listOf(
                                    SetLogDraft(
                                        id = "set-deadlift",
                                        exercise = "Trap-bar Deadlift",
                                        setNumber = 1,
                                        targetRepsLow = 5,
                                        targetRepsHigh = 8,
                                        targetWeightKg = 40f,
                                        completedReps = 5,
                                        weightKg = 40f,
                                        rir = 2,
                                    ),
                                ),
                            durationMinutes = 30,
                        ),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = { backPressed = true },
                )
            }
        }

        composeTestRule.onNodeWithTag("LogSession-Back").assertIsDisplayed()
        composeTestRule.onNodeWithTag("LogSession-Back").performClick()
        assertTrue(backPressed)
    }

    @Test
    fun `shows screen title in TopAppBar`() {
        composeTestRule.setContent {
            SevenTheme {
                LogSessionScreen(
                    draft =
                        SessionLogDraft(
                            draftId = "strength-2025-01-01",
                            sets =
                                listOf(
                                    SetLogDraft(
                                        id = "set-deadlift",
                                        exercise = "Trap-bar Deadlift",
                                        setNumber = 1,
                                        targetRepsLow = 5,
                                        targetRepsHigh = 8,
                                        targetWeightKg = 40f,
                                        completedReps = 5,
                                        weightKg = 40f,
                                        rir = 2,
                                    ),
                                ),
                            durationMinutes = 30,
                        ),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = {},
                )
            }
        }

        composeTestRule.onNodeWithText("Log strength session").assertIsDisplayed()
    }

    @Test
    fun `back icon exposes icon semantics`() {
        composeTestRule.setContent {
            SevenTheme {
                LogSessionScreen(
                    draft =
                        SessionLogDraft(
                            draftId = "strength-2025-01-01",
                            sets =
                                listOf(
                                    SetLogDraft(
                                        id = "set-deadlift",
                                        exercise = "Trap-bar Deadlift",
                                        setNumber = 1,
                                        targetRepsLow = 5,
                                        targetRepsHigh = 8,
                                        targetWeightKg = 40f,
                                        completedReps = 5,
                                        weightKg = 40f,
                                        rir = 2,
                                    ),
                                ),
                            durationMinutes = 30,
                        ),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = {},
                )
            }
        }

        composeTestRule
            .onNodeWithTag("LogSession-Back-Icon", useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `shows exercise demo callout when catalog has a matching exercise`() {
        composeTestRule.setContent {
            SevenTheme {
                LogSessionScreen(
                    draft =
                        SessionLogDraft(
                            draftId = "strength-2025-01-01",
                            sets =
                                listOf(
                                    SetLogDraft(
                                        id = "set-deadlift",
                                        exercise = "Trap-bar Deadlift",
                                        setNumber = 1,
                                        targetRepsLow = 5,
                                        targetRepsHigh = 8,
                                        targetWeightKg = 40f,
                                        completedReps = 5,
                                        weightKg = 40f,
                                        rir = 2,
                                    ),
                                ),
                            durationMinutes = 30,
                        ),
                    exerciseDemoCatalog =
                        ExerciseDemoCatalog(
                            foundationById = emptyMap(),
                            strengthBySlug =
                                mapOf(
                                    "trap-bar-deadlift" to
                                        ExerciseDemoAsset(
                                            key = "trap-bar-deadlift",
                                            title = "Trap-bar Deadlift",
                                            whatToNotice = "Brace, push the floor away, finish tall.",
                                        ),
                                ),
                        ),
                    onRepsChange = { _, _ -> },
                    onWeightChange = { _, _ -> },
                    onRirChange = { _, _ -> },
                    onSecondsChange = { _, _ -> },
                    onToggleSide = {},
                    onAddSet = {},
                    onCompleteExercise = {},
                    onSave = {},
                    onScheduleSnack = {},
                    onBack = {},
                )
            }
        }

        composeTestRule
            .onNodeWithTag("ExerciseDemoCard-trap-bar-deadlift")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Brace, push the floor away, finish tall.").assertIsDisplayed()
    }

    private fun SemanticsNodeInteraction.assertExists(): SemanticsNodeInteraction = apply { fetchSemanticsNode() }
}
