package com.sevengates.ui.components

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

/**
 * Tests for SetAccordion composite component.
 * Requirements: 6.1, 6.2
 *
 * 6.1: WHEN the User enters rep values that deviate more than two units from the target,
 *      THE SevenGates System SHALL highlight the deviation with a visual indicator
 *
 * 6.2: WHEN the User enters weight values that deviate more than 10% from the target,
 *      THE SevenGates System SHALL display coaching feedback explaining the impact
 */
@Config(sdk = [33])
@RunWith(RobolectricTestRunner::class)
class SetAccordionTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    // ========== ExerciseLog and SetLog Data Model Tests ==========

    @Test
    fun `ExerciseLog data model contains required fields`() {
        val exerciseLog =
            ExerciseLog(
                exerciseId = "ex-001",
                exerciseName = "Back Squat",
                sets =
                    listOf(
                        SetLog(
                            setId = "set-001",
                            setNumber = 1,
                            targetReps = 8,
                            completedReps = 8,
                            targetWeightKg = 100f,
                            completedWeightKg = 100f,
                        ),
                    ),
                expanded = false,
            )

        assertEquals("ex-001", exerciseLog.exerciseId)
        assertEquals("Back Squat", exerciseLog.exerciseName)
        assertEquals(1, exerciseLog.sets.size)
        assertFalse(exerciseLog.expanded)
    }

    @Test
    fun `SetLog data model contains required fields`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 10,
                targetWeightKg = 100f,
                completedWeightKg = 95f,
            )

        assertEquals("set-001", setLog.setId)
        assertEquals(1, setLog.setNumber)
        assertEquals(8, setLog.targetReps)
        assertEquals(10, setLog.completedReps)
        assertEquals(100f, setLog.targetWeightKg, 0.01f)
        assertEquals(95f, setLog.completedWeightKg, 0.01f)
    }

    @Test
    fun `SetLog calculates rep deviation correctly`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 5,
                targetWeightKg = 100f,
                completedWeightKg = 100f,
            )

        assertEquals(3, setLog.repDeviation)
    }

    @Test
    fun `SetLog calculates weight deviation percentage correctly`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 8,
                targetWeightKg = 100f,
                completedWeightKg = 85f,
            )

        // 15% deviation (100 - 85) / 100 = 0.15
        assertEquals(0.15f, setLog.weightDeviationPercent, 0.01f)
    }

    // ========== Deviation Detection Logic Tests ==========

    @Test
    fun `deviation detector identifies rep deviation greater than 2`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 5, // 3 reps under target
                targetWeightKg = 100f,
                completedWeightKg = 100f,
            )

        assertTrue(DeviationDetector.hasSignificantRepDeviation(setLog))
    }

    @Test
    fun `deviation detector does not flag rep deviation of 2 or less`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 6, // 2 reps under target
                targetWeightKg = 100f,
                completedWeightKg = 100f,
            )

        assertFalse(DeviationDetector.hasSignificantRepDeviation(setLog))
    }

    @Test
    fun `deviation detector identifies weight deviation greater than 10 percent`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 8,
                targetWeightKg = 100f,
                completedWeightKg = 85f, // 15% deviation
            )

        assertTrue(DeviationDetector.hasSignificantWeightDeviation(setLog))
    }

    @Test
    fun `deviation detector does not flag weight deviation of 10 percent or less`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 8,
                targetWeightKg = 100f,
                completedWeightKg = 92f, // 8% deviation
            )

        assertFalse(DeviationDetector.hasSignificantWeightDeviation(setLog))
    }

    @Test
    fun `deviation detector handles zero target weight gracefully`() {
        val setLog =
            SetLog(
                setId = "set-001",
                setNumber = 1,
                targetReps = 8,
                completedReps = 8,
                targetWeightKg = 0f, // Bodyweight exercise
                completedWeightKg = 0f,
            )

        assertFalse(DeviationDetector.hasSignificantWeightDeviation(setLog))
    }

    // ========== Highlighting Threshold Tests ==========

    @Test
    fun `SetAccordion highlights set with rep deviation greater than 2`() {
        val exerciseLog =
            ExerciseLog(
                exerciseId = "ex-001",
                exerciseName = "Back Squat",
                sets =
                    listOf(
                        SetLog(
                            setId = "set-001",
                            setNumber = 1,
                            targetReps = 8,
                            completedReps = 4, // 4 reps under target
                            targetWeightKg = 100f,
                            completedWeightKg = 100f,
                        ),
                    ),
                expanded = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SetAccordion(
                    exerciseLog = exerciseLog,
                    onSetUpdate = { _, _ -> },
                    onExpandChange = {},
                )
            }
        }

        // Verify deviation indicator is displayed
        composeTestRule.onNodeWithTag("SetAccordion-Deviation-set-001").assertIsDisplayed()
    }

    @Test
    fun `SetAccordion does not highlight set with rep deviation of 2 or less`() {
        val exerciseLog =
            ExerciseLog(
                exerciseId = "ex-001",
                exerciseName = "Back Squat",
                sets =
                    listOf(
                        SetLog(
                            setId = "set-001",
                            setNumber = 1,
                            targetReps = 8,
                            completedReps = 7, // 1 rep under target
                            targetWeightKg = 100f,
                            completedWeightKg = 100f,
                        ),
                    ),
                expanded = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SetAccordion(
                    exerciseLog = exerciseLog,
                    onSetUpdate = { _, _ -> },
                    onExpandChange = {},
                )
            }
        }

        // Verify deviation indicator is NOT displayed
        composeTestRule.onNodeWithTag("SetAccordion-Deviation-set-001").assertDoesNotExist()
    }

    // ========== Tooltip Display Condition Tests ==========

    @Test
    fun `SetAccordion shows coaching tooltip for weight deviation greater than 10 percent`() {
        val exerciseLog =
            ExerciseLog(
                exerciseId = "ex-001",
                exerciseName = "Back Squat",
                sets =
                    listOf(
                        SetLog(
                            setId = "set-001",
                            setNumber = 1,
                            targetReps = 8,
                            completedReps = 8,
                            targetWeightKg = 100f,
                            completedWeightKg = 80f, // 20% deviation
                        ),
                    ),
                expanded = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SetAccordion(
                    exerciseLog = exerciseLog,
                    onSetUpdate = { _, _ -> },
                    onExpandChange = {},
                )
            }
        }

        // Verify coaching tooltip is displayed
        composeTestRule.onNodeWithTag("SetAccordion-CoachingTooltip-set-001").assertIsDisplayed()
    }

    @Test
    fun `SetAccordion does not show coaching tooltip for weight deviation of 10 percent or less`() {
        val exerciseLog =
            ExerciseLog(
                exerciseId = "ex-001",
                exerciseName = "Back Squat",
                sets =
                    listOf(
                        SetLog(
                            setId = "set-001",
                            setNumber = 1,
                            targetReps = 8,
                            completedReps = 8,
                            targetWeightKg = 100f,
                            completedWeightKg = 95f, // 5% deviation
                        ),
                    ),
                expanded = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SetAccordion(
                    exerciseLog = exerciseLog,
                    onSetUpdate = { _, _ -> },
                    onExpandChange = {},
                )
            }
        }

        // Verify coaching tooltip is NOT displayed
        composeTestRule.onNodeWithTag("SetAccordion-CoachingTooltip-set-001").assertDoesNotExist()
    }

    @Test
    fun `coaching tooltip explains impact of weight deviation`() {
        val exerciseLog =
            ExerciseLog(
                exerciseId = "ex-001",
                exerciseName = "Back Squat",
                sets =
                    listOf(
                        SetLog(
                            setId = "set-001",
                            setNumber = 1,
                            targetReps = 8,
                            completedReps = 8,
                            targetWeightKg = 100f,
                            completedWeightKg = 85f, // 15% deviation
                        ),
                    ),
                expanded = true,
            )

        composeTestRule.setContent {
            SevenTheme {
                SetAccordion(
                    exerciseLog = exerciseLog,
                    onSetUpdate = { _, _ -> },
                    onExpandChange = {},
                )
            }
        }

        // Verify tooltip contains impact explanation
        composeTestRule.onNodeWithText("Weight differs from target", substring = true)
            .assertIsDisplayed()
    }

    // ========== Accordion Expand/Collapse Tests ==========

    @Test
    fun `SetAccordion expands and collapses on header click`() {
        composeTestRule.setContent {
            SevenTheme {
                var exerciseLog by remember {
                    mutableStateOf(
                        ExerciseLog(
                            exerciseId = "ex-001",
                            exerciseName = "Back Squat",
                            sets =
                                listOf(
                                    SetLog(
                                        setId = "set-001",
                                        setNumber = 1,
                                        targetReps = 8,
                                        completedReps = 8,
                                        targetWeightKg = 100f,
                                        completedWeightKg = 100f,
                                    ),
                                ),
                            expanded = false,
                        ),
                    )
                }
                SetAccordion(
                    exerciseLog = exerciseLog,
                    onSetUpdate = { _, _ -> },
                    onExpandChange = { exerciseLog = exerciseLog.copy(expanded = it) },
                )
            }
        }

        // Initially collapsed - set content should not be visible
        composeTestRule.onNodeWithText("Back Squat").assertIsDisplayed()
        composeTestRule.onNodeWithTag("SetAccordion-SetRow-set-001").assertDoesNotExist()

        // Click to expand
        composeTestRule.onNodeWithText("Back Squat").performClick()
        composeTestRule.waitForIdle()

        // Set content should now be visible
        composeTestRule.onNodeWithTag("SetAccordion-SetRow-set-001").assertIsDisplayed()

        // Click to collapse
        composeTestRule.onNodeWithText("Back Squat").performClick()
        composeTestRule.waitForIdle()

        // Set content should be hidden again
        composeTestRule.onNodeWithTag("SetAccordion-SetRow-set-001").assertDoesNotExist()
    }

    @Test
    fun `SetAccordion displays set count badge`() {
        val exerciseLog =
            ExerciseLog(
                exerciseId = "ex-001",
                exerciseName = "Back Squat",
                sets =
                    listOf(
                        createSetLog("set-001", 1),
                        createSetLog("set-002", 2),
                        createSetLog("set-003", 3),
                    ),
                expanded = false,
            )

        composeTestRule.setContent {
            SevenTheme {
                SetAccordion(
                    exerciseLog = exerciseLog,
                    onSetUpdate = { _, _ -> },
                    onExpandChange = {},
                )
            }
        }

        // Verify set count badge is displayed
        composeTestRule.onNodeWithText("3 sets").assertIsDisplayed()
    }

    private fun createSetLog(
        setId: String,
        setNumber: Int,
    ): SetLog =
        SetLog(
            setId = setId,
            setNumber = setNumber,
            targetReps = 8,
            completedReps = 8,
            targetWeightKg = 100f,
            completedWeightKg = 100f,
        )
}
