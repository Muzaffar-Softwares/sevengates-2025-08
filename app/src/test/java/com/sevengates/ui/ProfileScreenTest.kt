package com.sevengates.ui

import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollToNode
import com.sevengates.data.RestPreset
import com.sevengates.data.TextScalePreference
import com.sevengates.data.ThemePreference
import com.sevengates.data.UnitSystem
import com.sevengates.designsystem.SevenTheme
import com.sevengates.domain.microdose.PainRegion
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class ProfileScreenTest {
    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun profileScreenExposesInteractiveSettings() {
        composeRule.setContent {
            SevenTheme {
                ProfileScreen(state = defaultProfileState(), callbacks = noopCallbacks())
            }
        }

        composeRule.onNodeWithTag("ProfileScreen", useUnmergedTree = true).assertIsDisplayed()

        val interactiveTags =
            listOf(
                "ProfileSettings-Units-imperial",
                "ProfileSettings-Theme-dark",
                "ProfileSettings-TextScale-extra_large",
                "ProfileSettings-ReduceMotion",
                "ProfileSettings-HealthProvider",
                "ProfileSettings-HealthSleep",
                "ProfileSettings-HealthRestingHr",
                "ProfileSettings-AutoStartRest",
            )
        val list = composeRule.onNodeWithTag("ProfileSettingsList")
        interactiveTags.forEach { tag ->
            list.performScrollToNode(hasTestTag(tag))
            composeRule.onNodeWithTag(tag, useUnmergedTree = true).assertExists()
        }
    }

    private fun defaultProfileState(): ProfileUiState =
        ProfileUiState(
            settings =
                SettingsUiState(
                    unitSystem = UnitSystem.Metric,
                    theme = ThemePreference.System,
                    textScale = TextScalePreference.Normal,
                    unitOptions = UnitSystem.values().toList(),
                    themeOptions = ThemePreference.values().toList(),
                    textScaleOptions = TextScalePreference.values().toList(),
                    reduceMotion = false,
                    highContrast = false,
                    hapticsEnabled = true,
                    restPresetOptions =
                        listOf(
                            RestPresetOption(
                                id = "standard",
                                label = "Standard",
                                description = "Main 2 min / Accessory 1 min",
                                preset = RestPreset(120, 60),
                            ),
                            RestPresetOption(
                                id = "power",
                                label = "Power",
                                description = "Main 3 min / Accessory 90s",
                                preset = RestPreset(180, 90),
                            ),
                        ),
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
                                    detail = "Connect to import steps automatically.",
                                    isError = false,
                                    isSyncing = false,
                                ),
                            manualSyncEnabled = false,
                        ),
                    movementSnackConfig =
                        com.sevengates.data.MovementSnackConfig(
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
                ),
        )

    private fun noopCallbacks(): ProfileScreenCallbacks =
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

    private fun SemanticsNodeInteraction.assertExists(): SemanticsNodeInteraction = apply { fetchSemanticsNode() }
}
