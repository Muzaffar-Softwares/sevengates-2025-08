package com.sevengates.ui

import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class OnboardingScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    // Task 9: Hero screen tests
    @Test
    fun heroScreen_displaysValueProposition() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.HERO),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-Hero").assertIsDisplayed()
        composeRule.onNodeWithText(Copy.Onboarding.Hero.valueProposition, substring = true).assertIsDisplayed()
    }

    @Test
    fun heroScreen_displaysTimeCommitment() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.HERO),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithText(Copy.Onboarding.Hero.timeCommitment, substring = true).assertIsDisplayed()
    }

    @Test
    fun heroScreen_displaysWhatsNext() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.HERO),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithText(Copy.Onboarding.Hero.whatsNext, substring = true).assertIsDisplayed()
    }

    @Test
    fun heroScreen_progressIndicatorAtZero() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.HERO),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-Progress").assertIsDisplayed()
        composeRule.onNodeWithText("Step 0 of", substring = true).assertIsDisplayed()
    }

    @Test
    fun heroScreen_continueAdvancesToConfiguration() {
        var advancedStep: OnboardingStep? = null
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.HERO),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = { advancedStep = it },
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-Hero-Continue").performClick()
        assert(advancedStep == OnboardingStep.CONFIGURATION) {
            "Expected Continue to advance to CONFIGURATION, got $advancedStep"
        }
    }

    @Test
    fun showsContinueCta() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.CONFIGURATION),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithText(Copy.Onboarding.title).assertIsDisplayed()
        composeRule.onNodeWithText(Copy.Onboarding.ctaContinue).assertIsDisplayed()
    }

    // Task 9.2: Today preview screen tests
    @Test
    fun todayPreview_displaysPersonalizedDashboardPreview() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.TODAY_PREVIEW),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-TodayPreview").assertIsDisplayed()
        composeRule.onNodeWithText(Copy.Onboarding.TodayPreview.subheadline, substring = true).assertIsDisplayed()
    }

    @Test
    fun todayPreview_displaysMilestoneMarkers() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.TODAY_PREVIEW),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-TodayPreview-Milestones").assertIsDisplayed()
        composeRule.onNodeWithText(Copy.Onboarding.TodayPreview.milestoneLabel, substring = true).assertIsDisplayed()
    }

    @Test
    fun todayPreview_displaysSafetyBadgeWhenCautionEnabled() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.TODAY_PREVIEW, caution = true),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-TodayPreview-SafetyBadge").assertIsDisplayed()
        composeRule.onNodeWithText("Safety Mode", substring = true).assertIsDisplayed()
    }

    @Test
    fun todayPreview_commitCtaCompletesOnboarding() {
        var completed = false
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.TODAY_PREVIEW),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = { completed = true },
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-TodayPreview-Commit").performClick()
        assert(completed) { "Expected Commit to complete onboarding" }
    }

    // Task 9.4-9.5: Session length default recommendation tests
    @Test
    fun sessionLength_defaultsTo30Minutes() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.CONFIGURATION),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        // The default should be 30 minutes (per OnboardingUiState default)
        composeRule.onNodeWithTag("Onboarding-Session-30").assertIsDisplayed()
    }

    @Test
    fun sessionLength_displaysRecommendationTip() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.CONFIGURATION),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        // Session tip should be displayed explaining tradeoffs
        composeRule.onNodeWithText(Copy.Onboarding.sessionTip, substring = true).assertIsDisplayed()
    }

    @Test
    fun safetyAlternativesVisibleWhenCautionEnabled() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.CONFIGURATION,
                            caution = true,
                            cautionAcknowledged = true,
                        ),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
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
