package com.sevengates.ui

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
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

    @Test
    fun safetyAlternativesVisibleWhenCautionEnabled() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            caution = true,
                            cautionAcknowledged = true,
                        ),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onContinue = {},
                )
            }
        }

        composeRule
            .onNodeWithText(Copy.Onboarding.cautionAlternativesTitle, useUnmergedTree = true)
            .assert(hasText(Copy.Onboarding.cautionAlternativesTitle))
        Copy.Onboarding.cautionAlternatives.forEachIndexed { index, guidance ->
            val expected = "${index + 1}. $guidance"
            composeRule
                .onNodeWithText(expected, useUnmergedTree = true)
                .assert(hasText(expected))
        }
        val stepLabel = Copy.Onboarding.Progress.stepLabel(step = 3)
        composeRule
            .onNodeWithText(stepLabel, useUnmergedTree = true)
            .assert(hasText(stepLabel))
        val help = Copy.Onboarding.cautionHelp(enabled = true)
        composeRule
            .onNodeWithText(help, useUnmergedTree = true)
            .assert(hasText(help))
    }
}
