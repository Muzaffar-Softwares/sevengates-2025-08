@file:Suppress("TooManyFunctions")

package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sevengates.data.TextScalePreference
import com.sevengates.data.ThemePreference
import com.sevengates.data.UnitSystem
import com.sevengates.ui.components.SettingsRadioRow
import com.sevengates.ui.components.SettingsRowMetadata
import com.sevengates.ui.components.SettingsToggleRow
import kotlin.math.roundToInt

@Suppress("FunctionName")
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    callbacks: ProfileScreenCallbacks,
    modifier: Modifier = Modifier,
) {
    val settings = state.settings
    Box(modifier = modifier.fillMaxSize().testTag("ProfileScreen")) {
        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("ProfileSettingsList"),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp),
        ) {
            item {
                DisplaySettingsSection(settings = settings, callbacks = callbacks)
            }

            item {
                AccessibilitySettingsSection(settings = settings, callbacks = callbacks)
            }

            item {
                IntegrationsSettingsSection(settings = settings, callbacks = callbacks)
            }

            item {
                MovementSnacksSettingsSection(settings = settings, callbacks = callbacks)
            }

            item {
                RestSettingsSection(settings = settings, callbacks = callbacks)
            }
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun HealthSyncStatusRow(
    integration: HealthIntegrationUi,
    onSyncNow: () -> Unit,
) {
    val status = integration.syncStatus
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag("ProfileSettings-HealthSyncStatus")
                .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        val statusColor =
            if (status.isError) {
                MaterialTheme.colorScheme.error
            } else {
                MaterialTheme.colorScheme.onSurface
            }
        Text(
            text = status.label,
            style = MaterialTheme.typography.bodyLarge,
            color = statusColor,
            fontWeight = FontWeight.Medium,
        )
        status.detail?.let { detail ->
            Text(
                text = detail,
                style = MaterialTheme.typography.bodySmall,
                color =
                    if (status.isError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
            )
        }
        if (integration.manualSyncEnabled && !status.isSyncing) {
            Text(
                text = "Sync now",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium,
                modifier =
                    Modifier
                        .padding(top = 4.dp)
                        .clickable(onClick = onSyncNow)
                        .testTag("ProfileSettings-HealthSyncNow"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun DisplaySettingsSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    SettingsSection(title = "Display & Units") {
        UnitSystemSection(settings = settings, callbacks = callbacks)
        Spacer(modifier = Modifier.height(16.dp))
        ThemeSection(settings = settings, callbacks = callbacks)
        Spacer(modifier = Modifier.height(16.dp))
        TextScaleSection(settings = settings, callbacks = callbacks)
    }
}

@Suppress("FunctionName")
@Composable
private fun UnitSystemSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    Text(text = "Units", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
    settings.unitOptions.forEach { option ->
        val unitLabel = if (option == UnitSystem.Metric) "Metric" else "Imperial"
        val unitDescription = if (option == UnitSystem.Metric) "Kilograms, centimeters" else "Pounds, inches"
        SettingsRadioRow(
            metadata =
                SettingsRowMetadata(
                    label = unitLabel,
                    description = unitDescription,
                    testTag = "ProfileSettings-Units-${option.storageValue}",
                ),
            selected = option == settings.unitSystem,
            onClick = { callbacks.onSelectUnitSystem(option) },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun ThemeSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    Text(text = "Theme", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
    settings.themeOptions.forEach { option ->
        val themeLabel =
            when (option) {
                ThemePreference.System -> "Match device"
                ThemePreference.Light -> "Light"
                ThemePreference.Dark -> "Dark"
            }
        SettingsRadioRow(
            metadata =
                SettingsRowMetadata(
                    label = themeLabel,
                    testTag = "ProfileSettings-Theme-${option.storageValue}",
                ),
            selected = option == settings.theme,
            onClick = { callbacks.onSelectTheme(option) },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun TextScaleSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    Text(text = "Text size", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Medium)
    settings.textScaleOptions.forEach { option ->
        val percent = (option.scaleMultiplier * 100f).roundToInt()
        val label =
            when (option) {
                TextScalePreference.Small -> "Small ($percent%)"
                TextScalePreference.Normal -> "Default ($percent%)"
                TextScalePreference.Large -> "Large ($percent%)"
                TextScalePreference.ExtraLarge -> "Extra large ($percent%)"
            }
        val description =
            when (option) {
                TextScalePreference.Small -> "Slightly smaller body text."
                TextScalePreference.Normal -> "Recommended size for most users."
                TextScalePreference.Large -> "Increase readability without reflow."
                TextScalePreference.ExtraLarge -> "Highest contrast with reflow allowances."
            }
        SettingsRadioRow(
            metadata =
                SettingsRowMetadata(
                    label = label,
                    description = description,
                    testTag = "ProfileSettings-TextScale-${option.storageValue}",
                ),
            selected = option == settings.textScale,
            onClick = { callbacks.onSelectTextScale(option) },
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun AccessibilitySettingsSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    SettingsSection(title = "Accessibility") {
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "High contrast",
                    description = "Increase contrast for improved legibility.",
                    testTag = "ProfileSettings-HighContrast",
                ),
            checked = settings.highContrast,
            onCheckedChange = callbacks.onToggleHighContrast,
        )
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Reduce motion",
                    description = "Limit animations for sensitive users.",
                    testTag = "ProfileSettings-ReduceMotion",
                ),
            checked = settings.reduceMotion,
            onCheckedChange = callbacks.onToggleReduceMotion,
        )
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Haptics",
                    description = "Vibration feedback during key actions.",
                    testTag = "ProfileSettings-Haptics",
                ),
            checked = settings.hapticsEnabled,
            onCheckedChange = callbacks.onToggleHaptics,
        )
    }
}

@Suppress("FunctionName")
@Composable
private fun IntegrationsSettingsSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    val integration = settings.healthIntegration
    SettingsSection(title = "Integrations") {
        val providerDescription =
            if (integration.connected) {
                "Connected to ${integration.providerLabel}."
            } else {
                "Connect to import steps automatically."
            }
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = integration.providerLabel,
                    description = providerDescription,
                    testTag = "ProfileSettings-HealthProvider",
                ),
            checked = integration.connected,
            onCheckedChange = callbacks.onToggleHealthIntegration,
        )
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Sleep data",
                    description = "Use nightly sleep duration for readiness.",
                    testTag = "ProfileSettings-HealthSleep",
                ),
            checked = integration.sleepGranted,
            onCheckedChange = callbacks.onToggleHealthSleep,
            enabled = integration.connected,
        )
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Resting heart rate",
                    description = "Track resting HR trends to flag fatigue.",
                    testTag = "ProfileSettings-HealthRestingHr",
                ),
            checked = integration.restingHeartRateGranted,
            onCheckedChange = callbacks.onToggleHealthRestingHeartRate,
            enabled = integration.connected,
        )
        HealthSyncStatusRow(
            integration = integration,
            onSyncNow = callbacks.onRequestHealthSync,
        )
    }
}

@Suppress("FunctionName")
@Composable
internal fun MovementSnacksSettingsSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    SettingsSection(title = "Movement snacks") {
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Enable movement snacks",
                    description = "Gentle reminders to get up and move during active hours.",
                    testTag = "ProfileSettings-Snacks-Enabled",
                ),
            checked = settings.movementSnackConfig.enabled,
            onCheckedChange = callbacks.onToggleMovementSnacks,
        )

        Text(
            text = "Active days",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )
        SettingsRadioRow(
            metadata =
                SettingsRowMetadata(
                    label = "All days (Mon–Sun)",
                    description = null,
                    testTag = "ProfileSettings-Snacks-Days-All",
                ),
            selected = settings.movementSnackConfig.activeDaysBitmask == 0b1111111,
            onClick = { callbacks.onSelectSnackDaysMask(0b1111111) },
        )
        SettingsRadioRow(
            metadata =
                SettingsRowMetadata(
                    label = "Weekdays only (Mon–Fri)",
                    description = null,
                    testTag = "ProfileSettings-Snacks-Days-Weekdays",
                ),
            selected = settings.movementSnackConfig.activeDaysBitmask == 0b0111110,
            onClick = { callbacks.onSelectSnackDaysMask(0b0111110) },
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Active hours",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )
        val current = settings.movementSnackConfig
        val windows = listOf(9 to 18, 8 to 20, 7 to 21)
        windows.forEach { (start, end) ->
            val tag = "ProfileSettings-Snacks-Window-$start-$end"
            val label = "%02d:00–%02d:00".format(java.util.Locale.US, start, end)
            SettingsRadioRow(
                metadata = SettingsRowMetadata(label = label, testTag = tag),
                selected = current.startHour == start && current.endHour == end,
                onClick = { callbacks.onSelectSnackWindow(start, end) },
            )
        }
    }
}

@Suppress("FunctionName", "TooManyFunctions")
@Composable
private fun RestSettingsSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    SettingsSection(title = "Rest timers") {
        Text(
            text = "Presets",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )
        settings.restPresetOptions.forEach { option ->
            SettingsRadioRow(
                metadata =
                    SettingsRowMetadata(
                        label = option.label,
                        description = option.description,
                        testTag = "ProfileSettings-RestPreset-${option.id}",
                    ),
                selected = option.id == settings.selectedRestPresetId,
                onClick = { callbacks.onSelectRestPreset(option) },
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Auto-start rest",
                    description = "Start rest timers automatically after completing a set.",
                    testTag = "ProfileSettings-AutoStartRest",
                ),
            checked = settings.autoStartRest,
            onCheckedChange = callbacks.onToggleAutoStartRest,
        )
    }
}

data class ProfileScreenCallbacks(
    val onSelectUnitSystem: (UnitSystem) -> Unit,
    val onSelectTheme: (ThemePreference) -> Unit,
    val onSelectTextScale: (TextScalePreference) -> Unit,
    val onToggleReduceMotion: (Boolean) -> Unit,
    val onToggleHighContrast: (Boolean) -> Unit,
    val onToggleHaptics: (Boolean) -> Unit,
    val onToggleAutoStartRest: (Boolean) -> Unit,
    val onSelectRestPreset: (RestPresetOption) -> Unit,
    val onToggleHealthIntegration: (Boolean) -> Unit,
    val onToggleHealthSleep: (Boolean) -> Unit,
    val onToggleHealthRestingHeartRate: (Boolean) -> Unit,
    val onRequestHealthSync: () -> Unit,
    val onToggleMovementSnacks: (Boolean) -> Unit,
    val onSelectSnackDaysMask: (Int) -> Unit,
    val onSelectSnackWindow: (Int, Int) -> Unit,
)

@Suppress("FunctionName")
@Composable
private fun SettingsSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.testTag("ProfileSettings-Section-${title.replace(' ', '-')}"),
        )
        content()
    }
}
