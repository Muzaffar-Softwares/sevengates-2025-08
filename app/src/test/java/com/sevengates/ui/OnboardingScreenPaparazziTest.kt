package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.designsystem.SevenTheme
import org.junit.Rule
import org.junit.Test

class OnboardingScreenPaparazziTest {
    @get:Rule
    val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    @Test
    fun onboarding_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                OnboardingScreen(
                    state = sampleState(),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onContinue = {},
                )
            }
        }
    }

    @Test
    fun onboarding_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                OnboardingScreen(
                    state = sampleState(),
                    onMinutesSelected = {},
                    onCautionToggle = {},
                    onEquipmentSelected = {},
                    onToggleAdvancedEquipment = {},
                    onContinue = {},
                )
            }
        }
    }

    private fun sampleState(): OnboardingUiState =
        OnboardingUiState(
            sessionMinutes = 30,
            caution = true,
            equipment = EquipmentOption.DUMBBELLS,
            cautionAcknowledged = true,
            showAdvancedEquipment = true,
        )
}
