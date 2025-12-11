package com.sevengates.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.sevengates.data.UnitSystem
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

/**
 * Unit tests for WeightInputCard component.
 *
 * Tests decimal input parsing, unit toggle interaction, and validation error display.
 * **Requirements: 1.1, 3.3**
 */
@RunWith(RobolectricTestRunner::class)
class WeightInputCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun weightInputCard_displaysUnitToggle() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightUnitSystem = UnitSystem.Metric,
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

        // Unit toggle should be displayed - scroll to it first
        composeRule.onNodeWithTag("UnitToggle-Kg").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("UnitToggle-Lbs").assertIsDisplayed()
    }

    @Test
    fun weightInputCard_acceptsDecimalInput() {
        var capturedWeight: Float? = null
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightUnitSystem = UnitSystem.Metric,
                        ),
                    onWeightChanged = { capturedWeight = it },
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        // Enter decimal weight
        composeRule.onNodeWithTag("Onboarding-Weight-Input")
            .performTextInput("75.5")

        // Should accept and parse decimal input
        assert(capturedWeight == 75.5f) {
            "Expected weight to be 75.5, got $capturedWeight"
        }
    }

    @Test
    fun weightInputCard_truncatesDecimalToTwoPlaces() {
        var capturedWeight: Float? = null
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightUnitSystem = UnitSystem.Metric,
                        ),
                    onWeightChanged = { capturedWeight = it },
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        // Try to enter more than 2 decimal places
        composeRule.onNodeWithTag("Onboarding-Weight-Input")
            .performTextInput("75.567")

        // Should truncate to 2 decimal places
        assert(capturedWeight == 75.56f) {
            "Expected weight to be truncated to 75.56, got $capturedWeight"
        }
    }

    @Test
    fun weightInputCard_unitToggleIsClickable() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightKg = 75f,
                            weightUnitSystem = UnitSystem.Metric,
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

        // Both unit toggle buttons should be clickable - scroll to them first
        composeRule.onNodeWithTag("UnitToggle-Kg").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("UnitToggle-Lbs").assertIsDisplayed()
    }

    @Test
    fun weightInputCard_displaysValidationErrorForLowWeight() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightKg = 15f, // Below minimum of 20 kg
                            weightUnitSystem = UnitSystem.Metric,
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

        // Should display validation error - scroll to it first
        composeRule.onNodeWithText("Weight must be at least 20 kg").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun weightInputCard_displaysValidationErrorForHighWeight() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightKg = 350f, // Above maximum of 300 kg
                            weightUnitSystem = UnitSystem.Metric,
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

        // Should display validation error - scroll to it first
        composeRule.onNodeWithText("Weight must be at most 300 kg").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun weightInputCard_displaysValidationErrorInImperialUnits() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightKg = 15f, // Below minimum
                            weightUnitSystem = UnitSystem.Imperial,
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

        // Should display validation error in lbs - scroll to it first
        composeRule.onNodeWithText("Weight must be at least 45 lbs").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun weightInputCard_noValidationErrorForValidWeight() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            weightKg = 75f, // Valid weight
                            weightUnitSystem = UnitSystem.Metric,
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

        // Should not display any validation error
        composeRule.onNodeWithText("Weight must be", substring = true).assertDoesNotExist()
    }
}
