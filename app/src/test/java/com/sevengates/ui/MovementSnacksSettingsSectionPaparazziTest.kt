package com.sevengates.ui

import app.cash.paparazzi.DeviceConfig
import app.cash.paparazzi.Paparazzi
import com.sevengates.data.MovementSnackConfig
import com.sevengates.designsystem.SevenTheme
import com.sevengates.domain.microdose.PainRegion
import org.junit.Rule
import org.junit.Test

class MovementSnacksSettingsSectionPaparazziTest {
    @get:Rule val paparazzi = Paparazzi(deviceConfig = DeviceConfig.PIXEL_6.copy(locale = "en"))

    @Test
    fun snacks_section_light() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = false) {
                MovementSnacksSettingsSection(
                    settings = sampleSettings(),
                    callbacks = sampleCallbacks(),
                )
            }
        }
    }

    @Test
    fun snacks_section_dark() {
        paparazzi.snapshot {
            SevenTheme(useDarkTheme = true) {
                MovementSnacksSettingsSection(
                    settings = sampleSettings(),
                    callbacks = sampleCallbacks(),
                )
            }
        }
    }

    private fun sampleSettings(): SettingsUiState =
        SettingsUiState(
            unitSystem = com.sevengates.data.UnitSystem.Metric,
            theme = com.sevengates.data.ThemePreference.System,
            textScale = com.sevengates.data.TextScalePreference.Normal,
            unitOptions = com.sevengates.data.UnitSystem.values().toList(),
            themeOptions = com.sevengates.data.ThemePreference.values().toList(),
            textScaleOptions = com.sevengates.data.TextScalePreference.values().toList(),
            reduceMotion = false,
            highContrast = false,
            hapticsEnabled = true,
            restPresetOptions = emptyList(),
            selectedRestPresetId = "standard",
            autoStartRest = false,
            healthIntegration =
                HealthIntegrationUi(
                    providerLabel = "Health Connect",
                    connected = false,
                    sleepGranted = false,
                    restingHeartRateGranted = false,
                    syncStatus =
                        HealthSyncStatusUi(
                            label = "Not synced",
                            detail = null,
                            isError = false,
                            isSyncing = false,
                        ),
                    manualSyncEnabled = false,
                ),
            movementSnackConfig =
                MovementSnackConfig(
                    enabled = true,
                    activeDaysBitmask = 0b1111111,
                    startHour = 9,
                    endHour = 18,
                ),
            selectedEquipment = EquipmentOption.BODYWEIGHT,
            equipmentOptions = EquipmentOption.entries.toList(),
            constraintRegions = setOf(PainRegion.KNEE),
            advancedLoggingEnabled = false,
            advancedModeEnabled = false,
        )

    private fun sampleCallbacks(): ProfileScreenCallbacks =
        ProfileScreenCallbacks(
            onSelectUnitSystem = {},
            onSelectTheme = {},
            onSelectTextScale = {},
            onToggleReduceMotion = {},
            onToggleHighContrast = {},
            onToggleHaptics = {},
            onToggleAutoStartRest = {},
            onSelectRestPreset = {},
            onToggleHealthIntegration = {},
            onToggleHealthSleep = {},
            onToggleHealthRestingHeartRate = {},
            onRequestHealthSync = {},
            onToggleMovementSnacks = {},
            onSelectSnackDaysMask = {},
            onSelectSnackWindow = { _, _ -> },
            onSelectSnackSound = {},
            onSelectAlarmMode = {},
            onSelectPlanEquipment = {},
            onToggleConstraintRegion = {},
            onToggleAdvancedLogging = {},
            onToggleAdvancedMode = {},
            onResetPlan = {},
        )
}
