package com.sevengates.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.sevengates.data.TextScalePreference
import com.sevengates.data.ThemePreference
import com.sevengates.data.UnitSystem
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
            label = unitLabel,
            description = unitDescription,
            selected = option == settings.unitSystem,
            onClick = { callbacks.onSelectUnitSystem(option) },
            testTag = "ProfileSettings-Units-${option.storageValue}",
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
            label = themeLabel,
            description = null,
            selected = option == settings.theme,
            onClick = { callbacks.onSelectTheme(option) },
            testTag = "ProfileSettings-Theme-${option.storageValue}",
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
            label = label,
            description = description,
            selected = option == settings.textScale,
            onClick = { callbacks.onSelectTextScale(option) },
            testTag = "ProfileSettings-TextScale-${option.storageValue}",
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
            label = "High contrast",
            description = "Increase contrast for improved legibility.",
            checked = settings.highContrast,
            onCheckedChange = callbacks.onToggleHighContrast,
            testTag = "ProfileSettings-HighContrast",
        )
        SettingsToggleRow(
            label = "Reduce motion",
            description = "Limit animations for sensitive users.",
            checked = settings.reduceMotion,
            onCheckedChange = callbacks.onToggleReduceMotion,
            testTag = "ProfileSettings-ReduceMotion",
        )
        SettingsToggleRow(
            label = "Haptics",
            description = "Vibration feedback during key actions.",
            checked = settings.hapticsEnabled,
            onCheckedChange = callbacks.onToggleHaptics,
            testTag = "ProfileSettings-Haptics",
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
            label = integration.providerLabel,
            description = providerDescription,
            checked = integration.connected,
            onCheckedChange = callbacks.onToggleHealthIntegration,
            testTag = "ProfileSettings-HealthProvider",
        )
        SettingsToggleRow(
            label = "Sleep data",
            description = "Use nightly sleep duration for readiness.",
            checked = integration.sleepGranted,
            onCheckedChange = callbacks.onToggleHealthSleep,
            enabled = integration.connected,
            testTag = "ProfileSettings-HealthSleep",
        )
        SettingsToggleRow(
            label = "Resting heart rate",
            description = "Track resting HR trends to flag fatigue.",
            checked = integration.restingHeartRateGranted,
            onCheckedChange = callbacks.onToggleHealthRestingHeartRate,
            enabled = integration.connected,
            testTag = "ProfileSettings-HealthRestingHr",
        )
        HealthSyncStatusRow(
            integration = integration,
            onSyncNow = callbacks.onRequestHealthSync,
        )
    }
}

@Suppress("FunctionName")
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
                label = option.label,
                description = option.description,
                selected = option.id == settings.selectedRestPresetId,
                onClick = { callbacks.onSelectRestPreset(option) },
                testTag = "ProfileSettings-RestPreset-${option.id}",
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsToggleRow(
            label = "Auto-start rest",
            description = "Start rest timers automatically after completing a set.",
            checked = settings.autoStartRest,
            onCheckedChange = callbacks.onToggleAutoStartRest,
            testTag = "ProfileSettings-AutoStartRest",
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

@Suppress("FunctionName")
@Composable
private fun SettingsRadioRow(
    label: String,
    description: String?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(testTag)
                .selectable(selected = selected, onClick = onClick, role = Role.RadioButton)
                .padding(vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = null)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(start = 12.dp),
            )
        }
        description?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 52.dp),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun SettingsToggleRow(
    label: String,
    description: String?,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
    enabled: Boolean = true,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .testTag(testTag)
                .toggleable(
                    value = checked,
                    onValueChange = onCheckedChange,
                    role = Role.Switch,
                    enabled = enabled,
                )
                .padding(vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(text = label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Switch(checked = checked, onCheckedChange = null, enabled = enabled)
        }
        description?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
