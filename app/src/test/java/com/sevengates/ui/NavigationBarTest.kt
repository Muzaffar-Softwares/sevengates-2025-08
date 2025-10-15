package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class NavigationBarTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun bottomNavigationShowsAllTabsAndHandlesSelection() {
        var selectedTab: AppTab? = null

        composeRule.setContent {
            SevenTheme {
                AppBottomNavigation(currentTab = AppTab.Daily, onSelectTab = { selectedTab = it })
            }
        }

        AppTab.values().forEach { tab ->
            composeRule.onNodeWithTag("BottomNav-${tab.analyticsId}", useUnmergedTree = true).assertIsDisplayed()
            composeRule.onNodeWithText(tab.label).assertIsDisplayed()
        }

        composeRule.onNodeWithTag("BottomNav-train", useUnmergedTree = true).performClick()
        assertEquals(AppTab.Train, selectedTab)
    }
}
