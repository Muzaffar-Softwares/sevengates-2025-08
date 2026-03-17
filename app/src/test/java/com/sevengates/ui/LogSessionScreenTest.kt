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
import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrill
import com.sevengates.data.FoundationProgress
import com.sevengates.data.ProgressionType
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

    @Test
    fun `forwards injected demo catalog to FoundationBlock`() {
        val foundationDrillId = "test-foundation-drill"

        composeTestRule.setContent {
            SevenTheme {
                LogSessionScreen(
                    draft = emptySessionLogDraft(),
                    foundationState = foundationState(drillId = foundationDrillId),
                    exerciseDemoCatalog = foundationDemoCatalog(drillId = foundationDrillId),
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
            .onNodeWithTag("ExerciseDemoCard-$foundationDrillId", useUnmergedTree = true)
            .assertIsDisplayed()
        composeTestRule.onNodeWithText("Drive through the whole foot.").assertIsDisplayed()
    }

    private fun emptySessionLogDraft() =
        SessionLogDraft(
            draftId = "strength-2025-01-01",
            sets = emptyList(),
            durationMinutes = 30,
        )

    private fun foundationState(drillId: String) =
        FoundationUiState(
            drills =
                listOf(
                    FoundationDrill(
                        id = drillId,
                        category = FoundationCategory.HIP_HINGE,
                        level = 1,
                        name = "Test Foundation Drill",
                        prescription = "2 reps",
                        progressionType = ProgressionType.ECCENTRIC,
                        cues = listOf("Stay tall"),
                    ),
                ),
            progress =
                FoundationProgress(
                    levelByCategory = FoundationCategory.entries.associateWith { 1 },
                    streakDays = 0,
                    lastCompletedDate = null,
                ),
            tagline = "Test tagline",
            isCompleted = false,
            expandedDrillId = drillId,
        )

    private fun foundationDemoCatalog(drillId: String) =
        ExerciseDemoCatalog(
            foundationById =
                mapOf(
                    drillId to
                        ExerciseDemoAsset(
                            key = drillId,
                            title = "Test Foundation Demo",
                            whatToNotice = "Drive through the whole foot.",
                        ),
                ),
            strengthBySlug = emptyMap(),
        )

    private fun SemanticsNodeInteraction.assertExists(): SemanticsNodeInteraction = apply { fetchSemanticsNode() }
}
