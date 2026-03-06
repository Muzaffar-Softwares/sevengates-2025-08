package com.sevengates.ui

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import com.sevengates.data.Sex
import com.sevengates.data.UnitSystem
import com.sevengates.designsystem.SevenTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import kotlin.math.abs

@RunWith(RobolectricTestRunner::class)
class HeightInputCardTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun heightInputCard_displaysCentimeterAndFeetToggle() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state = OnboardingUiState(currentStep = OnboardingStep.ABOUT_YOU),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-Height-Unit-Cm").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("Onboarding-Height-Unit-Ft").assertIsDisplayed()
    }

    @Test
    fun heightInputCard_imperialInputConvertsFeetToCentimeters() {
        var capturedHeightCm: Float? = null
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            heightUnitSystem = UnitSystem.Imperial,
                        ),
                    onHeightChanged = { capturedHeightCm = it },
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onAdvanceStep = {},
                    onCompleteOnboarding = {},
                )
            }
        }

        composeRule.onNodeWithTag("Onboarding-Height-Input").performScrollTo().performTextInput("6")

        assert(capturedHeightCm != null && abs(capturedHeightCm!! - 182.88f) <= 0.01f) {
            "Expected 6 ft to convert to 182.88 cm, got $capturedHeightCm"
        }
    }

    @Test
    fun heightUnitToggle_updatesHeightUnitOnly() {
        var selectedHeightUnit: UnitSystem? = null
        var selectedWeightUnit: UnitSystem? = null

        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            age = 30,
                            sex = Sex.MALE,
                            heightCm = 180f,
                            heightUnitSystem = UnitSystem.Metric,
                            weightKg = 75f,
                            weightUnitSystem = UnitSystem.Metric,
                        ),
                    onHeightUnitChanged = { selectedHeightUnit = it },
                    onWeightUnitChanged = { selectedWeightUnit = it },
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
            .onNodeWithTag("Onboarding-Height-Unit-Ft")
            .performScrollTo()
            .performSemanticsAction(SemanticsActions.OnClick)

        composeRule.runOnIdle {
            assertEquals(
                "Height unit callback should receive the selected height unit",
                UnitSystem.Imperial,
                selectedHeightUnit,
            )
            assertNull(
                "Weight unit callback should not fire when height unit changes",
                selectedWeightUnit,
            )
        }
    }

    @Test
    fun aboutYouContinue_isDisabledWhenHeightIsOutOfRange() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            age = 30,
                            sex = Sex.MALE,
                            heightCm = 90f,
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

        composeRule.onNodeWithText("Continue").performScrollTo().assertIsNotEnabled()
    }

    @Test
    fun heightInputCard_showsValidationErrorWhenTooShort() {
        composeRule.setContent {
            SevenTheme {
                OnboardingScreen(
                    state =
                        OnboardingUiState(
                            currentStep = OnboardingStep.ABOUT_YOU,
                            heightCm = 90f,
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

        composeRule.onNodeWithText("Height must be at least 100 cm").performScrollTo().assertIsDisplayed()
    }
}
