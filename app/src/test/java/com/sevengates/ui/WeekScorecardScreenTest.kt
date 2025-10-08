package com.sevengates.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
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
    @get:Rule val composeTestRule = createComposeRule()

    @Test
    fun `vo2 unlocked expands inline with unlock criteria`() {
        val states = buildStatesFromFixture("gates/vo2_unlock.json")
        val vo2Index = states.indexOfFirst { it.gateName == "VO2" }
        assertTrue(vo2Index >= 0)

        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        composeTestRule.onAllNodesWithTag("GateTile", useUnmergedTree = true).assertCountEquals(states.size)
        composeTestRule.onNodeWithTag("GateTile-VO2", useUnmergedTree = true).assertExists()
        composeTestRule.onNode(    hasText("Unlocked", substring = false).and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),    useUnmergedTree = true,).assertExists()

        composeTestRule
            .onNodeWithTag("GateTile-VO2-Header", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText("What's next", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Recommended: VO2 intervals", useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `vo2 blocked shows red badge and reason`() {
        val states = buildStatesFromFixture("gates/vo2_block_shortfall.json")
        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        composeTestRule.onNodeWithTag("GateTile-VO2", useUnmergedTree = true).assertExists()
        composeTestRule.onNode(    hasText("Locked", substring = false).and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),    useUnmergedTree = true,).assertExists()
        composeTestRule.onNode(
            hasText("ACWR not in range", substring = true)
                .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
            useUnmergedTree = true,
        ).assertExists()
    }

    @Test
    fun `plyo budget card shows progress and tooltip`() {
        composeTestRule.setContent {
            PlyoBudgetCard(used = 60, target = 120)
        }

        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.tallyText(60, 120)).assertIsDisplayed()
        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.whyItMatters).assertIsDisplayed()
        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.whyItMatters).performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.onNodeWithText(Copy.Cards.PlyoBudget.safetyTooltip).assertIsDisplayed()
    }

    @Test
    fun `safety no-stack message appears once`() {
        composeTestRule.setContent {
            WeekScorecard(states = emptyList(), safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"))
        }

        composeTestRule.onNodeWithText(Copy.Cards.Safety.noStack).assertIsDisplayed()
        composeTestRule.onAllNodesWithText(Copy.Cards.Safety.noStack).assertCountEquals(1)
    }

    @Test
    fun `green week card shows trend and next focus`() {
        composeTestRule.setContent {
            GreenWeekCard(
                rangesMet = true,
                accomplishments = listOf("Hit Z2 target", "Stayed under Sprint Bank", "Balanced plyo across days"),
                trendSummary = "VO2 max work up 12% vs last week",
                nextFocus = "Add one Zone 2 ride",
            )
        }

        composeTestRule.onNodeWithTag("GreenWeekCard").assertIsDisplayed()
        composeTestRule.onNodeWithText("VO2 max work up 12% vs last week").assertIsDisplayed()
        composeTestRule.onNodeWithText("Next focus: Add one Zone 2 ride").assertIsDisplayed()
    }

    private fun buildStatesFromFixture(path: String): List<GateTileState> {
        val loader = FixtureLoader()
        val json = loader.loadText(path)
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        val names = listOf("Strength", "Hypertrophy", "Power", "Zone 2", "VO2", "Max Speed", "Speed Endurance")
        return names.map { name ->
            when (name) {
                "VO2" -> {
                    val isUnlocked = name in unlocked
                    GateTileState(
                        gateName = name,
                        status = if (isUnlocked) GateStatus.Unlocked else GateStatus.Locked,
                        progress = if (isUnlocked) 0.7f else 0.3f,
                        reason = if (isUnlocked) "ACWR moderate; adequate load" else "ACWR not in range or load too low",
                        recommendedSession = if (isUnlocked) "VO2 intervals" else "Hypertrophy base",
                        unlockCriteria = "ACWR between 0.8 and 1.5 and adequate load",
                    )
                }
                "Hypertrophy" -> {
                    val isSuggested = name in unlocked
                    GateTileState(
                        gateName = name,
                        status = if (isSuggested) GateStatus.Suggested else GateStatus.Unlocked,
                        progress = 0.5f,
                        reason = if (isSuggested) "Low ACWR suggests Hypertrophy" else "On track",
                        recommendedSession = "Upper body hypertrophy",
                        unlockCriteria = "N/A",
                    )
                }
                else -> {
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
}



