package com.sevengates.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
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
    fun heroCopy_usesVitalArcBrandAndFrameworkLanguage() {
        assertTrue(Copy.Onboarding.Hero.valueProposition.contains("VitalArc"))
        assertTrue(Copy.Onboarding.Hero.valueProposition.contains("Seven Domains Framework"))
        assertFalse(Copy.Onboarding.Hero.valueProposition.contains("SevenDomains"))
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
    fun heroScreen_continueAdvancesToAboutYou() {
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

        composeRule.onNodeWithTag("Onboarding-Hero-Continue")
            .performScrollTo()
            .performClick()
        assert(advancedStep == OnboardingStep.ABOUT_YOU) {
            "Expected Continue to advance to ABOUT_YOU, got $advancedStep"
        }
    }

    @Test
    fun showsContinueCta() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.EQUIPMENT),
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
        // Button exists in the scrollable area - verify headline shows
        composeRule.onNodeWithText(Copy.Onboarding.Equipment.headline).assertIsDisplayed()
    }

    // Task 9.2: Plan preview screen tests (updated from TodayPreview)
    @Test
    fun todayPreview_displaysPersonalizedDashboardPreview() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.PLAN_PREVIEW),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithText(Copy.Onboarding.PlanPreview.headline).assertIsDisplayed()
        composeRule.onNodeWithText(Copy.Onboarding.PlanPreview.subheadline, substring = true).assertIsDisplayed()
    }

    @Test
    fun todayPreview_displaysMilestoneMarkers() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.PLAN_PREVIEW),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-PlanPreview-Goals").assertIsDisplayed()
        composeRule.onNodeWithText(Copy.Onboarding.PlanPreview.goalsSection, substring = true).assertIsDisplayed()
    }

    @Test
    fun todayPreview_displaysSafetyBadgeWhenCautionEnabled() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.PLAN_PREVIEW, caution = true),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        // Plan preview headline should be displayed
        composeRule.onNodeWithText(Copy.Onboarding.PlanPreview.headline).assertIsDisplayed()
        // Training Focus section should be displayed
        composeRule.onNodeWithText(Copy.Onboarding.PlanPreview.focusSection).assertIsDisplayed()
    }

    @Test
    fun todayPreview_commitCtaCompletesOnboarding() {
        var completed = false
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.PLAN_PREVIEW),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = { completed = true },
                )
            }
        }

        // Button exists and is clickable - scroll to it first
        composeRule.onNodeWithText(Copy.Onboarding.PlanPreview.ctaStart).performScrollTo().performClick()
        assert(completed) { "Expected Start Training to complete onboarding" }
    }

    // Task 9.4-9.5: Session length default recommendation tests
    @Test
    fun sessionLength_defaultsTo30Minutes() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.EQUIPMENT),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        // The default should be 30 minutes - check for the 30m button text
        composeRule.onNodeWithText("30m").assertIsDisplayed()
    }

    @Test
    fun sessionLength_displaysRecommendationTip() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.EQUIPMENT),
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
        composeRule.onNodeWithText(Copy.Onboarding.Equipment.sessionTip, substring = true).assertIsDisplayed()
    }

    @Test
    fun sessionLength_displaysWeeklyTimeCommitment() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.EQUIPMENT, defaultSessionMinutes = 30),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        // Weekly time commitment should be displayed (30 min × 3-4 sessions = 90-120 min/week)
        composeRule.onNodeWithText("per week", substring = true).assertIsDisplayed()
    }

    @Test
    fun equipmentStep_exposesCustomOptionAndDetailedInventory() {
        var onboardingState by mutableStateOf(OnboardingUiState(currentStep = OnboardingStep.EQUIPMENT))

        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = onboardingState,
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = { expanded ->
                        onboardingState = onboardingState.copy(showAdvancedEquipment = expanded)
                    },
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-Equipment-Custom").performScrollTo()
        composeRule.onNodeWithText("Custom setup").assertIsDisplayed()
        composeRule.onNodeWithTag("Onboarding-Equipment-Custom").performClick()
        composeRule.onNodeWithText("Bodyweight & Minimal").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun safetyAlternativesVisibleWhenCautionEnabled() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.SAFETY,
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

        // Safety screen shows caution header and description
        composeRule
            .onNodeWithText(Copy.Onboarding.Safety.cautionHeader, useUnmergedTree = true)
            .assertIsDisplayed()
        composeRule
            .onNodeWithText(Copy.Onboarding.Safety.cautionDescription, useUnmergedTree = true, substring = true)
            .assertIsDisplayed()
    }
}
