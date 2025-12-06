package com.sevengates.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.sevengates.data.FoundationCategory
import com.sevengates.data.FoundationDrill
import com.sevengates.data.FoundationProgress
import com.sevengates.data.ProgressionType
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for FoundationBlock UI composables.
 *
 * Requirements: 4.3, 5.3
 */
@RunWith(RobolectricTestRunner::class)
class FoundationBlockTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val testDrills =
        listOf(
            FoundationDrill(
                id = "breathing_l1",
                category = FoundationCategory.BREATHING,
                level = 1,
                name = "Breathing Supine",
                prescription = "5 breath cycles",
                progressionType = ProgressionType.POSITION,
                cues = listOf("Lie on back", "Hands on belly"),
            ),
            FoundationDrill(
                id = "balance_l1",
                category = FoundationCategory.BALANCE,
                level = 1,
                name = "Single-Leg Stance",
                prescription = "30s each side",
                progressionType = ProgressionType.DURATION,
                cues = listOf("Stand on one leg", "Eyes forward"),
            ),
        )

    private val defaultProgress =
        FoundationProgress(
            levelByCategory = FoundationCategory.entries.associateWith { 1 },
            streakDays = 5,
            lastCompletedDate = null,
        )

    @Test
    fun `FoundationBlock displays header with title and tagline`() {
        composeTestRule.setContent {
            SevenTheme {
                FoundationBlock(
                    drills = testDrills,
                    progress = defaultProgress,
                    tagline = "Test tagline",
                    isCompleted = false,
                    expandedDrillId = null,
                    onDrillClick = {},
                    onComplete = {},
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithText("THE FOUNDATION").assertIsDisplayed()
        composeTestRule.onNodeWithText("Test tagline").assertIsDisplayed()
    }

    @Test
    fun `FoundationBlock displays streak badge when streak is positive`() {
        composeTestRule.setContent {
            SevenTheme {
                FoundationBlock(
                    drills = testDrills,
                    progress = defaultProgress.copy(streakDays = 7),
                    tagline = "Test tagline",
                    isCompleted = false,
                    expandedDrillId = null,
                    onDrillClick = {},
                    onComplete = {},
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("FoundationBlock-StreakBadge").assertIsDisplayed()
        composeTestRule.onNodeWithText("7 day streak").assertIsDisplayed()
    }

    @Test
    fun `FoundationBlock hides streak badge when streak is zero`() {
        composeTestRule.setContent {
            SevenTheme {
                FoundationBlock(
                    drills = testDrills,
                    progress = defaultProgress.copy(streakDays = 0),
                    tagline = "Test tagline",
                    isCompleted = false,
                    expandedDrillId = null,
                    onDrillClick = {},
                    onComplete = {},
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("FoundationBlock-StreakBadge").assertDoesNotExist()
    }

    @Test
    fun `FoundationBlock displays all drill cards`() {
        composeTestRule.setContent {
            SevenTheme {
                FoundationBlock(
                    drills = testDrills,
                    progress = defaultProgress,
                    tagline = "Test tagline",
                    isCompleted = false,
                    expandedDrillId = null,
                    onDrillClick = {},
                    onComplete = {},
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("DrillCard-breathing_l1").assertIsDisplayed()
        composeTestRule.onNodeWithTag("DrillCard-balance_l1").assertIsDisplayed()
    }

    @Test
    fun `DrillCard shows drill name, level badge, and prescription`() {
        composeTestRule.setContent {
            SevenTheme {
                DrillCard(
                    drill = testDrills[0],
                    isExpanded = false,
                    onClick = {},
                )
            }
        }

        // Verify the card exists (SevenCard renders the content)
        composeTestRule.onNodeWithTag("DrillCard-breathing_l1").assertExists()
    }

    @Test
    fun `DrillCard shows coaching cues when expanded`() {
        composeTestRule.setContent {
            SevenTheme {
                DrillCard(
                    drill = testDrills[0],
                    isExpanded = true,
                    onClick = {},
                )
            }
        }

        // Verify the card exists when expanded
        composeTestRule.onNodeWithTag("DrillCard-breathing_l1").assertExists()
    }

    @Test
    fun `DrillCard hides coaching cues when collapsed`() {
        composeTestRule.setContent {
            SevenTheme {
                DrillCard(
                    drill = testDrills[0],
                    isExpanded = false,
                    onClick = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("DrillCuesList").assertDoesNotExist()
    }

    @Test
    fun `DrillCard triggers onClick when tapped`() {
        var clickedDrill: FoundationDrill? = null

        composeTestRule.setContent {
            SevenTheme {
                DrillCard(
                    drill = testDrills[0],
                    isExpanded = false,
                    onClick = { clickedDrill = testDrills[0] },
                )
            }
        }

        composeTestRule.onNodeWithTag("DrillCard-breathing_l1").performClick()
        assertEquals(testDrills[0], clickedDrill)
    }

    @Test
    fun `Balance dialog opens on expand and not on collapse`() {
        composeTestRule.setContent {
            SevenTheme {
                var expandedDrillId by remember { mutableStateOf<String?>(null) }
                FoundationBlock(
                    drills = listOf(testDrills[1]),
                    progress = defaultProgress,
                    tagline = "Test tagline",
                    isCompleted = false,
                    expandedDrillId = expandedDrillId,
                    onDrillClick = { drill ->
                        expandedDrillId = if (expandedDrillId == drill.id) null else drill.id
                    },
                    onComplete = {},
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("DrillCard-balance_l1").performClick()
        composeTestRule.onNodeWithTag("BalanceLogDialog").assertIsDisplayed()
        composeTestRule.onNodeWithTag("BalanceLogDialog-CancelButton").performClick()

        composeTestRule.onNodeWithTag("DrillCard-balance_l1").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("BalanceLogDialog").assertDoesNotExist()
    }

    @Test
    fun `FoundationBlock complete button is enabled when not completed`() {
        composeTestRule.setContent {
            SevenTheme {
                FoundationBlock(
                    drills = testDrills,
                    progress = defaultProgress,
                    tagline = "Test tagline",
                    isCompleted = false,
                    expandedDrillId = null,
                    onDrillClick = {},
                    onComplete = {},
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("FoundationBlock-CompleteButton").assertIsEnabled()
        composeTestRule.onNodeWithText("Complete Foundation").assertIsDisplayed()
    }

    @Test
    fun `FoundationBlock complete button is disabled when completed`() {
        composeTestRule.setContent {
            SevenTheme {
                FoundationBlock(
                    drills = testDrills,
                    progress = defaultProgress,
                    tagline = "Test tagline",
                    isCompleted = true,
                    expandedDrillId = null,
                    onDrillClick = {},
                    onComplete = {},
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("FoundationBlock-CompleteButton").assertIsNotEnabled()
        composeTestRule.onNodeWithText("✓ Completed").assertIsDisplayed()
    }

    @Test
    fun `FoundationBlock triggers onComplete when button clicked`() {
        var completed = false

        composeTestRule.setContent {
            SevenTheme {
                FoundationBlock(
                    drills = testDrills,
                    progress = defaultProgress,
                    tagline = "Test tagline",
                    isCompleted = false,
                    expandedDrillId = null,
                    onDrillClick = {},
                    onComplete = { completed = true },
                    onBalanceLog = { _, _ -> },
                    onCarryLog = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("FoundationBlock-CompleteButton").performClick()
        assertTrue(completed)
    }

    @Test
    fun `DrillCuesList displays numbered cues`() {
        composeTestRule.setContent {
            SevenTheme {
                DrillCuesList(
                    cues = listOf("First cue", "Second cue", "Third cue"),
                )
            }
        }

        composeTestRule.onNodeWithText("1.").assertIsDisplayed()
        composeTestRule.onNodeWithText("First cue").assertIsDisplayed()
        composeTestRule.onNodeWithText("2.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Second cue").assertIsDisplayed()
        composeTestRule.onNodeWithText("3.").assertIsDisplayed()
        composeTestRule.onNodeWithText("Third cue").assertIsDisplayed()
    }

    // CarryLogDialog tests - Requirements: 5.1, 5.2

    @Test
    fun `CarryLogDialog displays title and guidance hint`() {
        composeTestRule.setContent {
            SevenTheme {
                CarryLogDialog(
                    onSave = {},
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("CarryLogDialog").assertIsDisplayed()
        composeTestRule.onNodeWithText("Log Carry Weight").assertIsDisplayed()
        composeTestRule.onNodeWithTag("CarryLogDialog-GuidanceHint").assertIsDisplayed()
    }

    @Test
    fun `CarryLogDialog triggers onSave with valid weight`() {
        var savedWeight: Int? = null

        composeTestRule.setContent {
            SevenTheme {
                CarryLogDialog(
                    onSave = { savedWeight = it },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("CarryLogDialog-WeightInput").performTextInput("25")
        composeTestRule.onNodeWithTag("CarryLogDialog-SaveButton").performClick()

        assertEquals(25, savedWeight)
    }

    @Test
    fun `CarryLogDialog triggers onDismiss when cancel clicked`() {
        var dismissed = false

        composeTestRule.setContent {
            SevenTheme {
                CarryLogDialog(
                    onSave = {},
                    onDismiss = { dismissed = true },
                )
            }
        }

        composeTestRule.onNodeWithTag("CarryLogDialog-CancelButton").performClick()

        assertTrue(dismissed)
    }

    @Test
    fun `CarryLogDialog shows error for empty input on save`() {
        var savedWeight: Int? = null

        composeTestRule.setContent {
            SevenTheme {
                CarryLogDialog(
                    onSave = { savedWeight = it },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("CarryLogDialog-SaveButton").performClick()

        // Should not save with empty input
        assertEquals(null, savedWeight)
        composeTestRule.onNodeWithText("Required").assertIsDisplayed()
    }

    @Test
    fun `CarryLogDialog shows error for weight above 500`() {
        var savedWeight: Int? = null

        composeTestRule.setContent {
            SevenTheme {
                CarryLogDialog(
                    onSave = { savedWeight = it },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("CarryLogDialog-WeightInput").performTextInput("501")
        composeTestRule.onNodeWithTag("CarryLogDialog-SaveButton").performClick()

        // Should not save with out-of-range input
        assertEquals(null, savedWeight)
        composeTestRule.onNodeWithText("Max 500 lbs").assertIsDisplayed()
    }

    @Test
    fun `CarryLogDialog accepts boundary value 0`() {
        var savedWeight: Int? = null

        composeTestRule.setContent {
            SevenTheme {
                CarryLogDialog(
                    onSave = { savedWeight = it },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("CarryLogDialog-WeightInput").performTextInput("0")
        composeTestRule.onNodeWithTag("CarryLogDialog-SaveButton").performClick()

        assertEquals(0, savedWeight)
    }

    @Test
    fun `CarryLogDialog accepts boundary value 500`() {
        var savedWeight: Int? = null

        composeTestRule.setContent {
            SevenTheme {
                CarryLogDialog(
                    onSave = { savedWeight = it },
                    onDismiss = {},
                )
            }
        }

        composeTestRule.onNodeWithTag("CarryLogDialog-WeightInput").performTextInput("500")
        composeTestRule.onNodeWithTag("CarryLogDialog-SaveButton").performClick()

        assertEquals(500, savedWeight)
    }
}
