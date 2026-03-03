@file:Suppress("TooManyFunctions")

package com.sevengates.ui

import android.app.Activity
import android.app.TimePickerDialog
import android.content.Intent
import android.media.RingtoneManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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

            item {
                ProgramSettingsSection(settings = settings, callbacks = callbacks)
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
    val current = settings.movementSnackConfig

    SettingsSection(title = "Movement snacks") {
        MovementSnackEnabledToggle(
            enabled = current.enabled,
            onToggleMovementSnacks = callbacks.onToggleMovementSnacks,
        )

        if (current.enabled) {
            MovementSnackActiveDays(
                activeDaysBitmask = current.activeDaysBitmask,
                onSelectSnackDaysMask = callbacks.onSelectSnackDaysMask,
            )
            Spacer(modifier = Modifier.height(16.dp))
            MovementSnackActiveHours(
                startHour = current.startHour,
                endHour = current.endHour,
                onSelectSnackWindow = callbacks.onSelectSnackWindow,
            )
            Spacer(modifier = Modifier.height(16.dp))
            MovementSnackSoundPicker(
                currentSoundUri = current.soundUri,
                onSelectSnackSound = callbacks.onSelectSnackSound,
            )
            Spacer(modifier = Modifier.height(16.dp))
            MovementSnackAlarmModeSelector(
                currentAlarmMode = current.alarmMode,
                onSelectAlarmMode = callbacks.onSelectAlarmMode,
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun MovementSnackEnabledToggle(
    enabled: Boolean,
    onToggleMovementSnacks: (Boolean) -> Unit,
) {
    SettingsToggleRow(
        metadata =
            SettingsRowMetadata(
                label = "Enable movement snacks",
                description = "Gentle reminders to get up and move during active hours.",
                testTag = "ProfileSettings-Snacks-Enabled",
            ),
        checked = enabled,
        onCheckedChange = onToggleMovementSnacks,
    )
}

@Suppress("FunctionName")
@Composable
private fun MovementSnackActiveDays(
    activeDaysBitmask: Int,
    onSelectSnackDaysMask: (Int) -> Unit,
) {
    Text(
        text = "Active days",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        val days = listOf("M", "T", "W", "T", "F", "S", "S")
        days.forEachIndexed { index, label ->
            val bit = 1 shl index
            val isSelected = (activeDaysBitmask and bit) != 0
            FilterChip(
                selected = isSelected,
                onClick = {
                    val newMask =
                        if (isSelected) {
                            activeDaysBitmask and bit.inv()
                        } else {
                            activeDaysBitmask or bit
                        }
                    onSelectSnackDaysMask(newMask)
                },
                label = { Text(label) },
                modifier = Modifier.testTag("ProfileSettings-Snacks-Day-$index"),
            )
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun MovementSnackActiveHours(
    startHour: Int,
    endHour: Int,
    onSelectSnackWindow: (Int, Int) -> Unit,
) {
    val context = LocalContext.current

    Text(
        text = "Active hours",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        OutlinedButton(
            onClick = {
                TimePickerDialog(
                    context,
                    { _, hour, _ -> onSelectSnackWindow(hour, endHour) },
                    startHour,
                    0,
                    true,
                ).show()
            },
            modifier = Modifier.weight(1f).testTag("ProfileSettings-Snacks-StartTime"),
        ) {
            Text("Start: %02d:00".format(startHour))
        }

        OutlinedButton(
            onClick = {
                TimePickerDialog(
                    context,
                    { _, hour, _ -> onSelectSnackWindow(startHour, hour) },
                    endHour,
                    0,
                    true,
                ).show()
            },
            modifier = Modifier.weight(1f).testTag("ProfileSettings-Snacks-EndTime"),
        ) {
            Text("End: %02d:00".format(endHour))
        }
    }
}

@Suppress("FunctionName")
@Composable
private fun MovementSnackSoundPicker(
    currentSoundUri: String?,
    onSelectSnackSound: (String?) -> Unit,
) {
    val soundLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.StartActivityForResult(),
        ) { result ->
            if (result.resultCode == Activity.RESULT_OK) {
                val uri: Uri? = result.data?.getParcelableExtra(RingtoneManager.EXTRA_RINGTONE_PICKED_URI)
                onSelectSnackSound(uri?.toString())
            }
        }

    Text(
        text = "Alarm sound",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
    )

    val soundName = if (currentSoundUri == null) "Default" else "Custom"
    OutlinedButton(
        onClick = {
            val intent =
                Intent(RingtoneManager.ACTION_RINGTONE_PICKER).apply {
                    putExtra(RingtoneManager.EXTRA_RINGTONE_TYPE, RingtoneManager.TYPE_ALARM)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_TITLE, "Select alarm sound")
                    putExtra(
                        RingtoneManager.EXTRA_RINGTONE_EXISTING_URI,
                        currentSoundUri?.let { Uri.parse(it) },
                    )
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_SILENT, true)
                    putExtra(RingtoneManager.EXTRA_RINGTONE_SHOW_DEFAULT, true)
                }
            soundLauncher.launch(intent)
        },
        modifier = Modifier.fillMaxWidth().testTag("ProfileSettings-Snacks-Sound"),
    ) {
        Text("Sound: $soundName")
    }
}

@Suppress("FunctionName")
@Composable
private fun MovementSnackAlarmModeSelector(
    currentAlarmMode: com.sevengates.data.AlarmMode,
    onSelectAlarmMode: (com.sevengates.data.AlarmMode) -> Unit,
) {
    Text(
        text = "Alarm mode",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Medium,
    )

    val alarmModes =
        listOf(
            com.sevengates.data.AlarmMode.SOUND_AND_VIBRATE,
            com.sevengates.data.AlarmMode.SOUND_ONLY,
            com.sevengates.data.AlarmMode.VIBRATE_ONLY,
        )

    alarmModes.forEach { mode ->
        val label =
            when (mode) {
                com.sevengates.data.AlarmMode.SOUND_AND_VIBRATE -> "Sound and vibrate"
                com.sevengates.data.AlarmMode.SOUND_ONLY -> "Sound only"
                com.sevengates.data.AlarmMode.VIBRATE_ONLY -> "Vibrate only"
            }
        val description =
            when (mode) {
                com.sevengates.data.AlarmMode.SOUND_AND_VIBRATE -> "Play alarm sound with vibration."
                com.sevengates.data.AlarmMode.SOUND_ONLY -> "Play alarm sound without vibration."
                com.sevengates.data.AlarmMode.VIBRATE_ONLY -> "Vibrate without playing sound."
            }
        SettingsRadioRow(
            metadata =
                SettingsRowMetadata(
                    label = label,
                    description = description,
                    testTag = "ProfileSettings-Snacks-AlarmMode-${mode.storageValue}",
                ),
            selected = mode == currentAlarmMode,
            onClick = { onSelectAlarmMode(mode) },
        )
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

@Suppress("FunctionName", "LongMethod")
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProgramSettingsSection(
    settings: SettingsUiState,
    callbacks: ProfileScreenCallbacks,
) {
    SettingsSection(title = "Program settings") {
        Text(
            text = "Equipment",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            settings.equipmentOptions.forEach { option ->
                FilterChip(
                    selected = option == settings.selectedEquipment,
                    onClick = { callbacks.onSelectPlanEquipment(option) },
                    label = { Text(option.name.lowercase()) },
                    modifier = Modifier.testTag("ProfileSettings-PlanEquipment-${option.storageValue}"),
                )
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "Constraints / injuries",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Medium,
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            com.sevengates.domain.microdose.PainRegion.entries
                .filter { it != com.sevengates.domain.microdose.PainRegion.NONE }
                .forEach { region ->
                    val selected = region in settings.constraintRegions
                    FilterChip(
                        selected = selected,
                        onClick = { callbacks.onToggleConstraintRegion(region) },
                        label = { Text(region.name.lowercase()) },
                        modifier = Modifier.testTag("ProfileSettings-Constraint-${region.name}"),
                    )
                }
        }
        Spacer(modifier = Modifier.height(12.dp))
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Advanced logging (numeric RPE)",
                    description = "Enable additional effort logging fields.",
                    testTag = "ProfileSettings-AdvancedLogging",
                ),
            checked = settings.advancedLoggingEnabled,
            onCheckedChange = callbacks.onToggleAdvancedLogging,
        )
        SettingsToggleRow(
            metadata =
                SettingsRowMetadata(
                    label = "Advanced mode",
                    description = "Opt in to advanced recommendations within safety limits.",
                    testTag = "ProfileSettings-AdvancedMode",
                ),
            checked = settings.advancedModeEnabled,
            onCheckedChange = callbacks.onToggleAdvancedMode,
        )
        OutlinedButton(
            onClick = callbacks.onResetPlan,
            modifier = Modifier.fillMaxWidth().testTag("ProfileSettings-ResetPlan"),
        ) {
            Text("Reset / regenerate plan")
        }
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
    val onSelectSnackSound: (String?) -> Unit,
    val onSelectAlarmMode: (com.sevengates.data.AlarmMode) -> Unit,
    val onSelectPlanEquipment: (EquipmentOption) -> Unit,
    val onToggleConstraintRegion: (com.sevengates.domain.microdose.PainRegion) -> Unit,
    val onToggleAdvancedLogging: (Boolean) -> Unit,
    val onToggleAdvancedMode: (Boolean) -> Unit,
    val onResetPlan: () -> Unit,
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
