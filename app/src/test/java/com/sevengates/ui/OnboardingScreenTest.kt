package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OnboardingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun showsContinueCta() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onContinue = {},
                )
            }
        }

        composeRule.onNodeWithText(Copy.Onboarding.title).assertIsDisplayed()
        composeRule.onNodeWithText(Copy.Onboarding.ctaContinue).assertIsDisplayed()
    }
}
