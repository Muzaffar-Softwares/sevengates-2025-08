package com.sevengates.ui

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import com.sevengates.fixtures.FixtureLoader
import com.sevengates.gates.GateEngine
import com.sevengates.ui.testing.assertAllMinTouchTarget
import com.sevengates.ui.testing.assertMinTouchTarget
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class WeekScorecardAccessibilityTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sampleState =
        GateTileState(
            gateName = "Strength",
            status = GateStatus.Suggested,
            progress = 0.4f,
            reason = "Lift twice this week",
            recommendedSession = "Session",
            unlockCriteria = "Criteria",
        )

    @Test
    fun gateTiles_exposeUniqueTagsWhenMultipleStates() {
        val states =
            listOf(
                sampleState,
                sampleState.copy(gateName = "VO2", status = GateStatus.Unlocked, reason = "ACWR moderate"),
                sampleState.copy(gateName = "Max Speed", status = GateStatus.Locked, reason = "Rest"),
            )

        composeTestRule.setContent {
            SevenTheme(useDarkTheme = false) {
                WeekScorecard(states = states)
            }
        }

        composeTestRule.onNodeWithTag("GateTile-VO2", useUnmergedTree = true).assertExists()
        composeTestRule.onNodeWithTag("GateTile-MaxSpeed", useUnmergedTree = true).assertExists()
    }

    @Test
    fun gateTiles_includeVo2TagWithFixtureStates() {
        val loader = FixtureLoader()
        val json = loader.loadText("gates/vo2_unlock.json")
        val daily = json.trim().trimStart('[').trimEnd(']').split(',').map { it.trim().toDouble() }
        val engine = GateEngine()
        val unlocked = engine.evaluate(daily)
        val states = buildStatesFromUnlocked(unlocked)

        composeTestRule.setContent {
            SevenTheme(useDarkTheme = false) {
                WeekScorecard(states = states)
            }
        }

        composeTestRule.onNodeWithTag("GateTile-VO2", useUnmergedTree = true).assertExists()
    }

    @Test
    fun gateTileAndDialogActions_haveMinimumTouchTargets_light() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = false) {
                WeekScorecard(states = listOf(sampleState))
            }
        }

        assertGateTileInteractions()
    }

    @Test
    fun gateTileAndDialogActions_haveMinimumTouchTargets_dark() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = true) {
                WeekScorecard(states = listOf(sampleState))
            }
        }

        assertGateTileInteractions()
    }

    private fun assertGateTileInteractions() {
        val gates = composeTestRule.onAllNodesWithTag("GateTile", useUnmergedTree = true)
        gates.assertAllMinTouchTarget()
        repeat(gates.fetchSemanticsNodes().size) { index ->
            gates[index].assert(hasClickAction())
        }

        composeTestRule
            .onNodeWithTag(
                "GateTile-" + sampleState.gateName.replace(" ", ""),
                useUnmergedTree = true,
            )
            .assertExists()

        gates[0].performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("WeekScorecard-AlertClose")
            .assertMinTouchTarget()
    }

    private fun buildStatesFromUnlocked(unlocked: List<String>): List<GateTileState> {
        val names = listOf("Strength", "Hypertrophy", "Power", "Zone 2", "VO2", "Max Speed", "Speed Endurance")
        return names.map { name ->
            when (name) {
                "VO2" -> {
                    val isUnlocked = "VO2" in unlocked
                    GateTileState(
                        gateName = name,
                        status = if (isUnlocked) GateStatus.Unlocked else GateStatus.Locked,
                        progress = if (isUnlocked) 0.7f else 0.3f,
                        reason =
                            if (isUnlocked) {
                                "ACWR moderate; adequate load"
                            } else {
                                "ACWR not in range or load too low"
                            },
                        recommendedSession = if (isUnlocked) "VO2 intervals" else "Hypertrophy base",
                        unlockCriteria = "ACWR between 0.8 and 1.5 and adequate load",
                    )
                }
                "Hypertrophy" -> {
                    val isRecommended = "Hypertrophy" in unlocked
                    GateTileState(
                        gateName = name,
                        status = if (isRecommended) GateStatus.Suggested else GateStatus.Unlocked,
                        progress = 0.5f,
                        reason = if (isRecommended) "Low ACWR suggests Hypertrophy" else "On track",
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
