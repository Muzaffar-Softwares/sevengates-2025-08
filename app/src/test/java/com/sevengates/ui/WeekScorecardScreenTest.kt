package com.sevengates.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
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
        composeTestRule
            .onNode(
                hasText("Unlocked", substring = false)
                    .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
                useUnmergedTree = true,
            ).assertExists()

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
        composeTestRule
            .onNode(
                hasText("Locked", substring = false)
                    .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
                useUnmergedTree = true,
            ).assertExists()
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

        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.tallyText(60, 120))
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.whyItMatters)
            .assertIsDisplayed()
        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.whyItMatters)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.safetyTooltip)
            .assertIsDisplayed()
    }

    @Test
    fun `safety no-stack message appears once`() {
        composeTestRule.setContent {
            WeekScorecard(states = emptyList(), safetyFlags = setOf("NO_STACK_L4_L5_MAXSPEED"))
        }

        composeTestRule.onNodeWithTag("WeekScorecard-SafetyGuidance").assertIsDisplayed()
        composeTestRule
            .onNodeWithText(Copy.Cards.Safety.noStack, useUnmergedTree = true)
            .assert(hasText(Copy.Cards.Safety.noStack))
        composeTestRule.onAllNodesWithText(Copy.Cards.Safety.noStack, useUnmergedTree = true).assertCountEquals(1)
        composeTestRule
            .onNodeWithText(Copy.Cards.Safety.reassurance, useUnmergedTree = true)
            .assert(hasText(Copy.Cards.Safety.reassurance))
        val firstGuidance = Copy.Onboarding.cautionAlternatives.first()
        val numbered = "1. $firstGuidance"
        composeTestRule
            .onNodeWithText(numbered, useUnmergedTree = true)
            .assert(hasText(numbered))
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

    // Task 10: Additional test for inline expansion requirements 7.1, 7.2
    @Test
    fun `gate tile expands inline to show what you did and whats next sections`() {
        val states = buildStatesFromFixture("gates/vo2_unlock.json")
        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        // Before expansion, "What you did" should not be visible
        composeTestRule.onNodeWithText("What you did", useUnmergedTree = true).assertDoesNotExist()
        composeTestRule.onNodeWithText("What's next", useUnmergedTree = true).assertDoesNotExist()

        // Tap to expand
        composeTestRule
            .onNodeWithTag("GateTile-VO2-Header", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()

        // After expansion, both sections should be visible inline
        composeTestRule.onNodeWithText("What you did", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("What's next", useUnmergedTree = true).assertIsDisplayed()

        // Recommended session info should also be visible (Requirement 7.5)
        composeTestRule.onNodeWithText("Recommended:", substring = true, useUnmergedTree = true).assertIsDisplayed()
    }

    @Test
    fun `gate tile maintains progress indicator when expanded`() {
        val states = buildStatesFromFixture("gates/vo2_unlock.json")
        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        // Progress indicator should exist for VO2 gate before expansion
        composeTestRule
            .onNode(
                hasText("Progress", substring = true)
                    .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
                useUnmergedTree = true,
            ).assertExists()

        // Expand the tile
        composeTestRule
            .onNodeWithTag("GateTile-VO2-Header", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()

        // Progress indicator should still exist for VO2 gate after expansion (Requirement 7.3)
        composeTestRule
            .onNode(
                hasText("Progress", substring = true)
                    .and(hasAnyAncestor(hasTestTag("GateTile-VO2"))),
                useUnmergedTree = true,
            ).assertExists()
    }

    // Task 10: Test for status badges maintained during expansion (Requirement 7.3)
    @Test
    fun `gate tile maintains status badge when expanded`() {
        val states = buildStatesFromFixture("gates/vo2_unlock.json")
        composeTestRule.setContent {
            WeekScorecard(states = states)
        }

        // Status badge should exist for VO2 gate before expansion
        composeTestRule
            .onNodeWithTag("GateTile-VO2-Status-Green", useUnmergedTree = true)
            .assertExists()

        // Expand the tile
        composeTestRule
            .onNodeWithTag("GateTile-VO2-Header", useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.OnClick)
        composeTestRule.waitForIdle()

        // Status badge should still exist for VO2 gate after expansion (Requirement 7.3)
        composeTestRule
            .onNodeWithTag("GateTile-VO2-Status-Green", useUnmergedTree = true)
            .assertExists()
    }

    // Task 10: Test for PlyoBudgetCard preserved in WeekScorecard (Requirement 7.4)
    @Test
    fun `week scorecard preserves plyo budget card with progress bar and tooltip`() {
        val states = buildStatesFromFixture("gates/vo2_unlock.json")
        val plyoBudget = PlyoBudgetUi(used = 80, target = 120)
        composeTestRule.setContent {
            WeekScorecard(states = states, plyoBudget = plyoBudget)
        }

        // PlyoBudgetCard should display progress tally
        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.tallyText(80, 120))
            .assertIsDisplayed()

        // "Why it matters" button should be visible
        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.whyItMatters)
            .assertIsDisplayed()

        // Tap to show tooltip
        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.whyItMatters)
            .performSemanticsAction(SemanticsActions.OnClick)

        // Safety tooltip should be displayed (Requirement 7.4)
        composeTestRule
            .onNodeWithText(Copy.Cards.PlyoBudget.safetyTooltip)
            .assertIsDisplayed()
    }

    private fun buildStatesFromFixture(path: String): List<GateTileState> {
        return buildWeekScorecardStatesFromFixture(path)
    }
}
