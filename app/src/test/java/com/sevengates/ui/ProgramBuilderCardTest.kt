package com.sevengates.ui

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProgramBuilderCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `locked template messaging is shown while gate pending`() {
        val state =
            sampleBuilderState().copy(
                lockedTemplatesMessage = "Pass Gate 2 to unlock Strength 45 min template.",
            )

        composeRule.setContent {
            SevenTheme {
                ProgramBuilderCard(
                    state = state,
                    onSplitChange = {},
                    onGoalChange = {},
                    onDurationChange = {},
                    onEquipmentChange = {},
                )
            }
        }

        composeRule.onNodeWithTag("ProgramBuilderCard").assertExists()
        composeRule.onNodeWithTag("ProgramBuilder-LockedMessage").assertExists()
        composeRule.onNodeWithText("Pass Gate 2 to unlock Strength 45 min template.").assertExists()
    }

    @Test
    fun `warm up ladder renders before main session`() {
        val state = sampleBuilderState()

        composeRule.setContent {
            SevenTheme {
                ProgramBuilderCard(
                    state = state,
                    onSplitChange = {},
                    onGoalChange = {},
                    onDurationChange = {},
                    onEquipmentChange = {},
                )
            }
        }

        composeRule.onNodeWithTag("ProgramBuilder-Warmup-0").assertExists()
        composeRule.onNodeWithTag("ProgramBuilder-Warmup-1").assertExists()
    }
}

private fun sampleBuilderState(): ProgramBuilderUiState =
    ProgramBuilderUiState(
        splitOptions = listOf(ProgramSplit.THREE_DAY, ProgramSplit.FOUR_DAY),
        selectedSplit = ProgramSplit.THREE_DAY,
        goalOptions = listOf(ProgramGoal.STRENGTH, ProgramGoal.HYPERTROPHY),
        selectedGoal = ProgramGoal.STRENGTH,
        durationMinutesOptions = listOf(30, 45, 60),
        selectedDurationMinutes = 45,
        equipmentOptions = EquipmentOption.values().toList(),
        selectedEquipment = EquipmentOption.DUMBBELLS,
        gateProgress =
            listOf(
                GateProgressUi(
                    gateId = "G1",
                    unlocked = true,
                    consecutivePasses = 2,
                    badgeLabel = "G1",
                    lockedMessage = "",
                ),
                GateProgressUi(
                    gateId = "G2",
                    unlocked = false,
                    consecutivePasses = 1,
                    badgeLabel = "G2",
                    lockedMessage = "Pass Gate 2 to unlock Strength 45 min template.",
                ),
            ),
        lockedTemplatesMessage = null,
        warmupSets =
            listOf(
                WarmupSetUi(
                    title = "40 kg x 10",
                    subtitle = "Easy ramp",
                ),
                WarmupSetUi(
                    title = "60 kg x 8",
                    subtitle = "Prime pattern",
                ),
            ),
    )
