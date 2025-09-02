package com.sevengates.ui

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.fixtures.FixtureLoader
import com.sevengates.gates.GateEngine
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WeekScorecardScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `vo2 unlocked shows green status and reason, and modal shows criteria`() {
        val loader = FixtureLoader()
        val json = loader.loadText("gates/vo2_unlock.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)

        val states = buildStatesFromUnlocked(unlocked)

        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        // Renders seven tiles
        composeTestRule.onAllNodesWithTag("GateTile").assertCountEquals(7)

        // VO2 tile is unlocked (green) with reason text
        composeTestRule.onNodeWithTag("GateTile-VO2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Unlocked").assertIsDisplayed()
        composeTestRule.onNodeWithText("ACWR moderate").assertIsDisplayed()
        composeTestRule.onNodeWithTag("GateTile-VO2-Status-Green").assertIsDisplayed()

        // Tap to open details modal with unlock criteria
        composeTestRule.onNodeWithTag("GateTile-VO2").performClick()
        composeTestRule.onNodeWithText("Unlock criteria").assertIsDisplayed()
        composeTestRule
            .onNodeWithText("ACWR between 0.8 and 1.5 and adequate load")
            .assertIsDisplayed()
    }

    @Test
    fun `vo2 blocked shows red status and reason`() {
        val loader = FixtureLoader()
        val json = loader.loadText("gates/vo2_block_shortfall.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)

        val states = buildStatesFromUnlocked(unlocked)

        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        // VO2 tile is locked (red) with reason text
        composeTestRule.onNodeWithTag("GateTile-VO2").assertIsDisplayed()
        composeTestRule.onNodeWithText("Locked").assertIsDisplayed()
        composeTestRule.onNodeWithText("ACWR not in range").assertIsDisplayed()
        composeTestRule.onNodeWithTag("GateTile-VO2-Status-Red").assertIsDisplayed()
    }

    private fun buildStatesFromUnlocked(unlocked: List<String>): List<GateTileState> {
        val names = listOf("Strength", "Hypertrophy", "Power", "Zone 2", "VO2", "Max Speed", "Speed Endurance")
        return names.map { name ->
            if (name == "VO2") {
                val isUnlocked = "VO2" in unlocked
                GateTileState(
                    gateName = name,
                    status = if (isUnlocked) GateStatus.Unlocked else GateStatus.Locked,
                    progress = if (isUnlocked) 0.7f else 0.3f,
                    reason = if (isUnlocked) "ACWR moderate; adequate load" else "ACWR not in range or load too low",
                    recommendedSession = if (isUnlocked) "VO2 intervals" else "Hypertrophy base",
                    unlockCriteria = "ACWR between 0.8 and 1.5 and adequate load",
                )
            } else if (name == "Hypertrophy") {
                val isRecommended = "Hypertrophy" in unlocked
                GateTileState(
                    gateName = name,
                    status = if (isRecommended) GateStatus.Suggested else GateStatus.Unlocked,
                    progress = 0.5f,
                    reason = if (isRecommended) "Low ACWR suggests Hypertrophy" else "On track",
                    recommendedSession = "Upper body hypertrophy",
                    unlockCriteria = "N/A",
                )
            } else {
                GateTileState(
                    gateName = name,
                    status = GateStatus.Unlocked,
                    progress = 0.5f,
                    reason = "On track",
                    recommendedSession = "$name session",
                    unlockCriteria = "N/A",
                )
            }
        }
    }
}
