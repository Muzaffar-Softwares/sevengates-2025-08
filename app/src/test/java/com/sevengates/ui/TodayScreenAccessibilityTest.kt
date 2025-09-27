package com.sevengates.ui

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import com.sevengates.designsystem.SevenTheme
import com.sevengates.ui.testing.assertMinTouchTarget
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class TodayScreenAccessibilityTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun startSessionButton_hasMinimumTouchTarget_light() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = false) {
                TodayScreen(onStartSession = {})
            }
        }

        assertStartSessionButton()
    }

    @Test
    fun startSessionButton_hasMinimumTouchTarget_dark() {
        composeTestRule.setContent {
            SevenTheme(useDarkTheme = true) {
                TodayScreen(onStartSession = {})
            }
        }

        assertStartSessionButton()
    }

    private fun assertStartSessionButton() {
        val startNode = composeTestRule.onNodeWithTag("Today-StartSession")
        startNode.assert(hasClickAction())
        startNode.assertMinTouchTarget()
    }
}
