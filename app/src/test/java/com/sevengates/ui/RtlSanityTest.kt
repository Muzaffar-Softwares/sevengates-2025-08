package com.sevengates.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.LayoutDirection
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class RtlSanityTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun todayScreen_rendersInRtl_light() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = false) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    TodayScreen(onStartSession = {})
                }
            }
        }
    }

    @Test
    fun todayScreen_rendersInRtl_dark() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    TodayScreen(onStartSession = {})
                }
            }
        }
    }

    @Test
    fun weekScorecard_rendersInRtl_light() {
        val sampleState = defaultGateTileState()
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = false) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    WeekScorecard(states = listOf(sampleState))
                }
            }
        }
    }

    @Test
    fun weekScorecard_rendersInRtl_dark() {
        val sampleState = defaultGateTileState()
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = true) {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    WeekScorecard(states = listOf(sampleState))
                }
            }
        }
    }

    private fun defaultGateTileState() =
        GateTileState(
            gateName = "Strength",
            status = GateStatus.Locked,
            progress = 0.2f,
            reason = "Need more recovery",
            recommendedSession = "Recovery",
            unlockCriteria = "Sleep 8h",
        )
}
