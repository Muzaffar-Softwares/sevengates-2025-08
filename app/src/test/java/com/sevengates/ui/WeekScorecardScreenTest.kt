package com.sevengates.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import com.sevengates.fixtures.FixtureLoader
import com.sevengates.gates.GateEngine
import org.junit.Assert.assertTrue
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
        val vo2Index = states.indexOfFirst { it.gateName == "VO2" }
        assertTrue("Expected VO2 gate in states", vo2Index >= 0)

        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        // Renders seven tiles
        composeTestRule.onAllNodesWithTag("GateTile").assertCountEquals(7)

        // VO2 tile is unlocked (green) with reason text
        composeTestRule.onNodeWithTag("GateTile-VO2", useUnmergedTree = true)
            .assertExists()
        composeTestRule.onNode(
            hasText("Unlocked", substring = false)
                .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
            useUnmergedTree = true,
        ).assertExists()
        composeTestRule.onNode(
            hasText("ACWR moderate", substring = false)
                .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
            useUnmergedTree = true,
        ).assertExists()
        composeTestRule.onNodeWithTag("GateTile-VO2-Status-Green", useUnmergedTree = true)
            .assertExists()

        // Tap to open details modal with unlock criteria
        composeTestRule.onNode(
            hasClickAction().and(hasAnyDescendant(hasTestTag("GateTile-VO2"))),
            useUnmergedTree = true,
        ).performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("WeekScorecard-AlertClose")
            .assertExists()
        composeTestRule.onNodeWithText("Unlock criteria", useUnmergedTree = true).assertExists()
        composeTestRule
            .onNodeWithText("ACWR between", substring = true, useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `vo2 blocked shows red status and reason`() {
        val loader = FixtureLoader()
        val json = loader.loadText("gates/vo2_block_shortfall.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)

        val states = buildStatesFromUnlocked(unlocked)
        val vo2Index = states.indexOfFirst { it.gateName == "VO2" }
        assertTrue("Expected VO2 gate in states", vo2Index >= 0)

        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        // VO2 tile is locked (red) with reason text
        composeTestRule.onNodeWithTag("GateTile-VO2", useUnmergedTree = true)
            .assertExists()
        composeTestRule.onNode(
            hasText("Locked", substring = false)
                .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
            useUnmergedTree = true,
        ).assertExists()
        composeTestRule.onNode(
            hasText("ACWR not in range", substring = false)
                .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
            useUnmergedTree = true,
        ).assertExists()
        composeTestRule.onNodeWithTag("GateTile-VO2-Status-Red", useUnmergedTree = true)
            .assertExists()
    }

    @Test
    fun `shows Plyo Budget card with tally and tip text`() {
        composeTestRule.setContent {
            PlyoBudgetCard(used = 60, target = 120)
        }
        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.title).assertIsDisplayed()
        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.subtitle).assertIsDisplayed()
        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.tallyText(60, 120)).assertIsDisplayed()
        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.tip).assertIsDisplayed()
    }

    @Test
    fun `shows safety no-stack message once when flag present`() {
        composeTestRule.setContent {
            WeekScorecard(states = emptyList(), safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"))
        }
        composeTestRule.onNodeWithText(Copy.Cards.Safety.noStack).assertIsDisplayed()
        composeTestRule.onAllNodesWithText(Copy.Cards.Safety.noStack).assertCountEquals(1)
    }

    @Test
    fun `shows Green Week card with accomplishments when ranges met`() {
        composeTestRule.setContent {
            // Temporary: directly render the card for TDD; later integrate within WeekScorecard
            GreenWeekCard(
                rangesMet = true,
                accomplishments = listOf("Hit Z2 target", "Stayed under Sprint Bank", "Balanced plyo across days"),
            )
        }
        composeTestRule.onNodeWithTag("GreenWeekCard").assertIsDisplayed()
        composeTestRule.onNodeWithTag("GreenWeek-Accomplishment-0").assertIsDisplayed()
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
