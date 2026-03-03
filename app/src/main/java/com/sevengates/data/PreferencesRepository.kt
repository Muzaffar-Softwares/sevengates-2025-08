package com.sevengates.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sevengates.domain.Persona
import com.sevengates.domain.microdose.MicrodoseTrainingAge
import com.sevengates.domain.microdose.PainRegion
import com.sevengates.ui.EquipmentOption
import com.sevengates.ui.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "sevengates_prefs")

interface HealthIntegrationPreferences {
    val healthIntegrationFlow: Flow<HealthIntegrationSettings>

    suspend fun setHealthIntegrationConnected(
        connected: Boolean,
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    )

    suspend fun updateHealthOptionalScopes(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    )

    suspend fun markHealthSyncInProgress()

    suspend fun markHealthSyncSuccess(timestampEpochMillis: Long)

    suspend fun markHealthSyncFailure(
        timestampEpochMillis: Long,
        errorMessage: String?,
    )
}

@Suppress("TooManyFunctions")
class PreferencesRepository(
    private val context: Context,
    private val dataStore: DataStore<Preferences> = context.appPreferencesDataStore,
) : HealthIntegrationPreferences {
    // TODO(satria): persist notification/program settings for Profile tab (docs/PROGRESS_PROFILE_DATA_CONTRACT.md).
    val profileFlow: Flow<UserProfile?> =
        dataStore.data.map { prefs ->
            if (prefs[KEY_ONBOARDING_COMPLETE] != true) return@map null
            val minutes =
                prefs[KEY_DEFAULT_SESSION_MINUTES] ?: prefs[KEY_SESSION_MINUTES]
                    ?: DEFAULT_SESSION_MINUTES
            val caution = prefs[KEY_RISK_FLAG] ?: false
            val equipment =
                prefs[KEY_EQUIPMENT]?.let { stored ->
                    EquipmentOption.values().firstOrNull { it.storageValue == stored }
                } ?: EquipmentOption.BODYWEIGHT
            UserProfile(sessionMinutes = minutes, caution = caution, equipment = equipment)
        }

    val settingsFlow: Flow<UserSettings> =
        dataStore.data.map { prefs ->
            val unitSystem =
                UnitSystem
                    .values()
                    .firstOrNull { it.storageValue == prefs[KEY_UNIT_SYSTEM] }
                    ?: DEFAULT_UNIT_SYSTEM
            val theme =
                ThemePreference
                    .values()
                    .firstOrNull { it.storageValue == prefs[KEY_THEME] }
                    ?: DEFAULT_THEME
            val textScale =
                TextScalePreference
                    .values()
                    .firstOrNull { it.storageValue == prefs[KEY_TEXT_SCALE] }
                    ?: DEFAULT_TEXT_SCALE
            val restMain = prefs[KEY_REST_MAIN_SECONDS] ?: DEFAULT_REST_MAIN_SECONDS
            val restAccessory = prefs[KEY_REST_ACCESSORY_SECONDS] ?: DEFAULT_REST_ACCESSORY_SECONDS
            val autoStartRest = prefs[KEY_AUTO_START_REST] ?: DEFAULT_AUTO_START_REST
            UserSettings(
                unitSystem = unitSystem,
                theme = theme,
                textScale = textScale,
                reduceMotion = prefs[KEY_REDUCE_MOTION] ?: DEFAULT_REDUCE_MOTION,
                highContrast = prefs[KEY_HIGH_CONTRAST] ?: DEFAULT_HIGH_CONTRAST,
                hapticsEnabled = prefs[KEY_HAPTICS_ENABLED] ?: DEFAULT_HAPTICS_ENABLED,
                restPreset = RestPreset(mainSeconds = restMain, accessorySeconds = restAccessory),
                autoStartRest = autoStartRest,
            )
        }

    override val healthIntegrationFlow: Flow<HealthIntegrationSettings> =
        dataStore.data.map { prefs ->
            val connected = prefs[KEY_HEALTH_CONNECTED] ?: false
            HealthIntegrationSettings(
                connected = connected,
                sleepScopeGranted = prefs[KEY_HEALTH_SLEEP_SCOPE] ?: false,
                restingHeartRateScopeGranted = prefs[KEY_HEALTH_RESTING_HEART_RATE_SCOPE] ?: false,
                lastSyncEpochMillis = prefs[KEY_HEALTH_LAST_SYNC_AT],
                syncStatus =
                    HealthSyncStatusValue
                        .values()
                        .firstOrNull { it.storageValue == prefs[KEY_HEALTH_SYNC_STATUS] }
                        ?: HealthSyncStatusValue.Never,
                lastErrorMessage = prefs[KEY_HEALTH_LAST_ERROR],
            )
        }

    // Movement snack configuration
    val movementSnackConfigFlow: Flow<MovementSnackConfig> =
        dataStore.data.map { prefs ->
            val alarmModeValue = prefs[KEY_SNACK_ALARM_MODE]
            val alarmMode =
                AlarmMode
                    .values()
                    .firstOrNull { it.storageValue == alarmModeValue }
                    ?: DEFAULT_SNACK_ALARM_MODE
            MovementSnackConfig(
                enabled = prefs[KEY_SNACK_ENABLED] ?: DEFAULT_SNACK_ENABLED,
                activeDaysBitmask = prefs[KEY_SNACK_DAYS_MASK] ?: DEFAULT_SNACK_DAYS_MASK,
                startHour = prefs[KEY_SNACK_START_HOUR] ?: DEFAULT_SNACK_START_HOUR,
                endHour = prefs[KEY_SNACK_END_HOUR] ?: DEFAULT_SNACK_END_HOUR,
                soundUri = prefs[KEY_SNACK_SOUND_URI],
                alarmMode = alarmMode,
            )
        }

    suspend fun updateMovementSnackConfig(config: MovementSnackConfig) {
        dataStore.edit { prefs ->
            prefs[KEY_SNACK_ENABLED] = config.enabled
            prefs[KEY_SNACK_DAYS_MASK] = config.activeDaysBitmask
            prefs[KEY_SNACK_START_HOUR] = config.startHour
            prefs[KEY_SNACK_END_HOUR] = config.endHour
            prefs[KEY_SNACK_ALARM_MODE] = config.alarmMode.storageValue
            if (config.soundUri != null) {
                prefs[KEY_SNACK_SOUND_URI] = config.soundUri
            } else {
                prefs.remove(KEY_SNACK_SOUND_URI)
            }
        }
    }

    // Movement snack pause (e.g., during/after sessions)
    val movementSnackPauseUntilFlow: Flow<Long?> =
        dataStore.data.map { prefs -> prefs[KEY_SNACK_PAUSE_UNTIL] }

    val microdoseTrainingAgeFlow: Flow<MicrodoseTrainingAge> =
        dataStore.data.map { prefs ->
            when ((prefs[KEY_MICRODOSE_TRAINING_AGE] ?: DEFAULT_MICRODOSE_TRAINING_AGE).lowercase()) {
                "beginner" -> MicrodoseTrainingAge.BEGINNER
                "advanced" -> MicrodoseTrainingAge.ADVANCED
                else -> MicrodoseTrainingAge.INTERMEDIATE
            }
        }

    val symptomChestPainFlow: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_SYMPTOM_CHEST_PAIN] ?: false }

    val symptomFaintingFlow: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_SYMPTOM_FAINTING] ?: false }

    val symptomNewSevereBreathlessnessFlow: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_SYMPTOM_NEW_SEVERE_BREATHLESSNESS] ?: false }

    val symptomFlagsAnyFlow: Flow<Boolean> =
        dataStore.data.map { prefs ->
            (prefs[KEY_SYMPTOM_CHEST_PAIN] ?: false) ||
                (prefs[KEY_SYMPTOM_FAINTING] ?: false) ||
                (prefs[KEY_SYMPTOM_NEW_SEVERE_BREATHLESSNESS] ?: false)
        }

    val zone5PausedUntilEpochDayFlow: Flow<Long?> =
        dataStore.data.map { prefs -> prefs[KEY_ZONE5_PAUSED_UNTIL_EPOCH_DAY] }

    val plyoPausedUntilEpochDayFlow: Flow<Long?> =
        dataStore.data.map { prefs -> prefs[KEY_PLYO_PAUSED_UNTIL_EPOCH_DAY] }

    val advancedLoggingEnabledFlow: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_ADVANCED_LOGGING_ENABLED] ?: false }

    val advancedModeEnabledFlow: Flow<Boolean> =
        dataStore.data.map { prefs -> prefs[KEY_ADVANCED_MODE_ENABLED] ?: false }

    val constraintRegionsFlow: Flow<Set<PainRegion>> =
        dataStore.data.map { prefs ->
            parseConstraintRegions(prefs[KEY_CONSTRAINT_REGIONS])
        }

    // Personal details for personalized recommendations
    @Suppress("ComplexCondition")
    val personalDetailsFlow: Flow<PersonalDetails?> =
        dataStore.data.map { prefs ->
            val age = prefs[KEY_AGE]
            val sexValue = prefs[KEY_SEX]
            val heightCm = prefs[KEY_HEIGHT_CM]
            val weightKg = prefs[KEY_WEIGHT_KG]
            val sex = sexValue?.let { Sex.fromStorageValue(it) }
            if (age != null && sex != null && heightCm != null && weightKg != null) {
                PersonalDetails(age = age, sex = sex, heightCm = heightCm, weightKg = weightKg)
            } else {
                null
            }
        }

    // Equipment inventory (expanded multi-select)
    val equipmentInventoryFlow: Flow<EquipmentInventory> =
        dataStore.data.map { prefs ->
            EquipmentInventory.fromStorageString(prefs[KEY_EQUIPMENT_INVENTORY])
        }

    // Decathlon goals
    val decathlonGoalsFlow: Flow<UserDecathlonGoals> =
        dataStore.data.map { prefs ->
            UserDecathlonGoals.fromStorageString(prefs[KEY_DECATHLON_GOALS])
        }

    // Baseline fitness assessment
    val baselineAssessmentFlow: Flow<BaselineAssessment> =
        dataStore.data.map { prefs ->
            BaselineAssessment.fromStorageString(prefs[KEY_BASELINE_ASSESSMENT])
        }

    // Default session length
    val defaultSessionMinutesFlow: Flow<Int> =
        dataStore.data.map { prefs ->
            prefs[KEY_DEFAULT_SESSION_MINUTES] ?: prefs[KEY_SESSION_MINUTES]
                ?: DEFAULT_SESSION_MINUTES
        }

    // Persona preference for quick lookup
    val personaFlow: Flow<Persona?> =
        dataStore.data.map { prefs ->
            prefs[KEY_PERSONA]?.let { stored ->
                Persona
                    .values()
                    .firstOrNull { it.name == stored }
            }
        }

    // Foundation progress tracking
    val foundationProgressFlow: Flow<FoundationProgress> =
        dataStore.data.map { prefs ->
            val levelByCategory =
                FoundationCategory.entries.associateWith { category ->
                    prefs[foundationLevelKey(category)] ?: DEFAULT_FOUNDATION_LEVEL
                }
            FoundationProgress(
                levelByCategory = levelByCategory,
                streakDays = prefs[KEY_FOUNDATION_STREAK] ?: 0,
                lastCompletedDate = prefs[KEY_FOUNDATION_LAST_COMPLETED],
            )
        }

    // Days at current level per category (for advancement tracking)
    val foundationDaysAtLevelFlow: Flow<Map<FoundationCategory, Int>> =
        dataStore.data.map { prefs ->
            FoundationCategory.entries.associateWith { category ->
                prefs[foundationDaysAtLevelKey(category)] ?: 0
            }
        }

    // Carry L1 baseline weight (stored when advancing from L1 to L2)
    val carryL1BaselineFlow: Flow<Int?> =
        dataStore.data.map { prefs ->
            prefs[KEY_CARRY_L1_BASELINE]
        }

    suspend fun saveFoundationLevel(
        category: FoundationCategory,
        level: Int,
    ) {
        dataStore.edit { prefs ->
            prefs[foundationLevelKey(category)] = level.coerceIn(1, 3)
        }
    }

    suspend fun saveFoundationStreak(streakDays: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_FOUNDATION_STREAK] = streakDays
        }
    }

    suspend fun saveFoundationLastCompleted(epochDay: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_FOUNDATION_LAST_COMPLETED] = epochDay
        }
    }

    suspend fun saveFoundationDaysAtLevel(
        category: FoundationCategory,
        days: Int,
    ) {
        dataStore.edit { prefs ->
            prefs[foundationDaysAtLevelKey(category)] = days
        }
    }

    suspend fun resetFoundationDaysAtLevel(category: FoundationCategory) {
        dataStore.edit { prefs ->
            prefs[foundationDaysAtLevelKey(category)] = 0
        }
    }

    suspend fun saveCarryL1Baseline(weightLbs: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_CARRY_L1_BASELINE] = weightLbs
        }
    }

    suspend fun updateMovementSnackPauseUntil(pauseUntilEpochMillis: Long?) {
        dataStore.edit { prefs ->
            if (pauseUntilEpochMillis == null) {
                prefs.remove(KEY_SNACK_PAUSE_UNTIL)
            } else {
                prefs[KEY_SNACK_PAUSE_UNTIL] = pauseUntilEpochMillis
            }
        }
    }

    suspend fun setMicrodoseTrainingAge(trainingAge: MicrodoseTrainingAge) {
        dataStore.edit { prefs ->
            prefs[KEY_MICRODOSE_TRAINING_AGE] = trainingAge.name.lowercase()
        }
    }

    suspend fun setSymptomChestPain(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_SYMPTOM_CHEST_PAIN] = enabled
        }
    }

    suspend fun setSymptomFainting(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_SYMPTOM_FAINTING] = enabled
        }
    }

    suspend fun setSymptomNewSevereBreathlessness(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_SYMPTOM_NEW_SEVERE_BREATHLESSNESS] = enabled
        }
    }

    suspend fun setZone5PausedUntilEpochDay(epochDay: Long?) {
        dataStore.edit { prefs ->
            if (epochDay == null) {
                prefs.remove(KEY_ZONE5_PAUSED_UNTIL_EPOCH_DAY)
            } else {
                prefs[KEY_ZONE5_PAUSED_UNTIL_EPOCH_DAY] = epochDay
            }
        }
    }

    suspend fun setPlyoPausedUntilEpochDay(epochDay: Long?) {
        dataStore.edit { prefs ->
            if (epochDay == null) {
                prefs.remove(KEY_PLYO_PAUSED_UNTIL_EPOCH_DAY)
            } else {
                prefs[KEY_PLYO_PAUSED_UNTIL_EPOCH_DAY] = epochDay
            }
        }
    }

    suspend fun setAdvancedLoggingEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_ADVANCED_LOGGING_ENABLED] = enabled }
    }

    suspend fun setAdvancedModeEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_ADVANCED_MODE_ENABLED] = enabled }
    }

    suspend fun setConstraintRegions(regions: Set<PainRegion>) {
        dataStore.edit { prefs ->
            prefs[KEY_CONSTRAINT_REGIONS] = regions.joinToString(",") { it.name }
        }
    }

    suspend fun savePersona(persona: Persona) {
        dataStore.edit { prefs ->
            prefs[KEY_PERSONA] = persona.name
        }
    }

    suspend fun saveProfile(profile: UserProfile) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETE] = true
            prefs[KEY_DEFAULT_SESSION_MINUTES] = profile.sessionMinutes
            prefs[KEY_RISK_FLAG] = profile.caution
            prefs[KEY_EQUIPMENT] = profile.equipment.storageValue
        }
    }

    suspend fun savePersonalDetails(details: PersonalDetails) {
        dataStore.edit { prefs ->
            prefs[KEY_AGE] = details.age
            prefs[KEY_SEX] = details.sex.storageValue
            prefs[KEY_HEIGHT_CM] = details.heightCm
            prefs[KEY_WEIGHT_KG] = details.weightKg
        }
    }

    suspend fun saveEquipmentInventory(inventory: EquipmentInventory) {
        dataStore.edit { prefs ->
            prefs[KEY_EQUIPMENT_INVENTORY] = inventory.toStorageString()
        }
    }

    suspend fun saveDecathlonGoals(goals: UserDecathlonGoals) {
        dataStore.edit { prefs ->
            prefs[KEY_DECATHLON_GOALS] = goals.toStorageString()
        }
    }

    suspend fun saveBaselineAssessment(assessment: BaselineAssessment) {
        dataStore.edit { prefs ->
            prefs[KEY_BASELINE_ASSESSMENT] = assessment.toStorageString()
        }
    }

    suspend fun saveDefaultSessionMinutes(minutes: Int) {
        dataStore.edit { prefs ->
            prefs[KEY_DEFAULT_SESSION_MINUTES] = minutes
        }
    }

    suspend fun updateUnitSystem(system: UnitSystem) {
        dataStore.edit { prefs -> prefs[KEY_UNIT_SYSTEM] = system.storageValue }
    }

    suspend fun updateTheme(theme: ThemePreference) {
        dataStore.edit { prefs -> prefs[KEY_THEME] = theme.storageValue }
    }

    suspend fun updateTextScale(textScale: TextScalePreference) {
        dataStore.edit { prefs -> prefs[KEY_TEXT_SCALE] = textScale.storageValue }
    }

    suspend fun setReduceMotion(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_REDUCE_MOTION] = enabled }
    }

    suspend fun setHighContrast(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_HIGH_CONTRAST] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_HAPTICS_ENABLED] = enabled }
    }

    suspend fun updateRestPreset(preset: RestPreset) {
        dataStore.edit { prefs ->
            prefs[KEY_REST_MAIN_SECONDS] = preset.mainSeconds
            prefs[KEY_REST_ACCESSORY_SECONDS] = preset.accessorySeconds
        }
    }

    suspend fun setAutoStartRest(enabled: Boolean) {
        dataStore.edit { prefs -> prefs[KEY_AUTO_START_REST] = enabled }
    }

    override suspend fun setHealthIntegrationConnected(
        connected: Boolean,
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_HEALTH_CONNECTED] = connected
            if (connected) {
                prefs[KEY_HEALTH_SLEEP_SCOPE] = sleepScopeGranted
                prefs[KEY_HEALTH_RESTING_HEART_RATE_SCOPE] = restingHeartRateScopeGranted
                prefs[KEY_HEALTH_SYNC_STATUS] = HealthSyncStatusValue.Pending.storageValue
            } else {
                prefs[KEY_HEALTH_SLEEP_SCOPE] = false
                prefs[KEY_HEALTH_RESTING_HEART_RATE_SCOPE] = false
                prefs.remove(KEY_HEALTH_LAST_SYNC_AT)
                prefs[KEY_HEALTH_SYNC_STATUS] = HealthSyncStatusValue.Never.storageValue
                prefs.remove(KEY_HEALTH_LAST_ERROR)
            }
        }
    }

    override suspend fun updateHealthOptionalScopes(
        sleepScopeGranted: Boolean,
        restingHeartRateScopeGranted: Boolean,
    ) {
        dataStore.edit { prefs ->
            if (prefs[KEY_HEALTH_CONNECTED] == true) {
                prefs[KEY_HEALTH_SLEEP_SCOPE] = sleepScopeGranted
                prefs[KEY_HEALTH_RESTING_HEART_RATE_SCOPE] = restingHeartRateScopeGranted
            }
        }
    }

    override suspend fun markHealthSyncInProgress() {
        dataStore.edit { prefs ->
            prefs[KEY_HEALTH_SYNC_STATUS] = HealthSyncStatusValue.Pending.storageValue
            prefs.remove(KEY_HEALTH_LAST_ERROR)
        }
    }

    override suspend fun markHealthSyncSuccess(timestampEpochMillis: Long) {
        dataStore.edit { prefs ->
            prefs[KEY_HEALTH_LAST_SYNC_AT] = timestampEpochMillis
            prefs[KEY_HEALTH_SYNC_STATUS] = HealthSyncStatusValue.Success.storageValue
            prefs.remove(KEY_HEALTH_LAST_ERROR)
        }
    }

    override suspend fun markHealthSyncFailure(
        timestampEpochMillis: Long,
        errorMessage: String?,
    ) {
        dataStore.edit { prefs ->
            prefs[KEY_HEALTH_LAST_SYNC_AT] = timestampEpochMillis
            prefs[KEY_HEALTH_SYNC_STATUS] = HealthSyncStatusValue.Error.storageValue
            if (errorMessage.isNullOrBlank()) {
                prefs.remove(KEY_HEALTH_LAST_ERROR)
            } else {
                prefs[KEY_HEALTH_LAST_ERROR] = errorMessage
            }
        }
    }

    private fun parseConstraintRegions(raw: String?): Set<PainRegion> {
        if (raw.isNullOrBlank()) return emptySet()
        return raw
            .split(",")
            .mapNotNull { token -> runCatching { PainRegion.valueOf(token) }.getOrNull() }
            .filter { it != PainRegion.NONE }
            .toSet()
    }

    companion object {
        private val KEY_ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        private val KEY_RISK_FLAG = booleanPreferencesKey("risk_flag")
        private val KEY_EQUIPMENT = stringPreferencesKey("equipment")
        private val KEY_UNIT_SYSTEM = stringPreferencesKey("unit_system")
        private val KEY_THEME = stringPreferencesKey("theme_preference")
        private val KEY_TEXT_SCALE = stringPreferencesKey("text_scale")
        private val KEY_REDUCE_MOTION = booleanPreferencesKey("reduce_motion")
        private val KEY_HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        private val KEY_HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        private val KEY_REST_MAIN_SECONDS = intPreferencesKey("rest_main_seconds")
        private val KEY_REST_ACCESSORY_SECONDS = intPreferencesKey("rest_accessory_seconds")
        private val KEY_AUTO_START_REST = booleanPreferencesKey("auto_start_rest")
        private val KEY_HEALTH_CONNECTED = booleanPreferencesKey("health_connected")
        private val KEY_HEALTH_SLEEP_SCOPE = booleanPreferencesKey("health_sleep_scope")
        private val KEY_HEALTH_RESTING_HEART_RATE_SCOPE =
            booleanPreferencesKey("health_resting_hr_scope")
        private val KEY_HEALTH_LAST_SYNC_AT = longPreferencesKey("health_last_sync_at")
        private val KEY_HEALTH_SYNC_STATUS = stringPreferencesKey("health_sync_status")
        private val KEY_HEALTH_LAST_ERROR = stringPreferencesKey("health_last_error")

        private val KEY_SNACK_ENABLED = booleanPreferencesKey("snack_enabled")
        private val KEY_SNACK_DAYS_MASK = intPreferencesKey("snack_days_mask")
        private val KEY_SNACK_START_HOUR = intPreferencesKey("snack_start_hour")
        private val KEY_SNACK_END_HOUR = intPreferencesKey("snack_end_hour")
        private val KEY_SNACK_SOUND_URI = stringPreferencesKey("snack_sound_uri")
        private val KEY_SNACK_ALARM_MODE = stringPreferencesKey("snack_alarm_mode")
        private val KEY_SNACK_PAUSE_UNTIL = longPreferencesKey("snack_pause_until")
        private val KEY_MICRODOSE_TRAINING_AGE = stringPreferencesKey("microdose_training_age")
        private val KEY_SYMPTOM_CHEST_PAIN = booleanPreferencesKey("symptom_chest_pain")
        private val KEY_SYMPTOM_FAINTING = booleanPreferencesKey("symptom_fainting")
        private val KEY_SYMPTOM_NEW_SEVERE_BREATHLESSNESS =
            booleanPreferencesKey("symptom_new_severe_breathlessness")
        private val KEY_ZONE5_PAUSED_UNTIL_EPOCH_DAY = longPreferencesKey("zone5_paused_until_epoch_day")
        private val KEY_PLYO_PAUSED_UNTIL_EPOCH_DAY = longPreferencesKey("plyo_paused_until_epoch_day")
        private val KEY_ADVANCED_LOGGING_ENABLED = booleanPreferencesKey("advanced_logging_enabled")
        private val KEY_ADVANCED_MODE_ENABLED = booleanPreferencesKey("advanced_mode_enabled")
        private val KEY_CONSTRAINT_REGIONS = stringPreferencesKey("constraint_regions")

        private val KEY_PERSONA = stringPreferencesKey("persona")

        // Personal details keys
        private val KEY_AGE = intPreferencesKey("user_age")
        private val KEY_SEX = stringPreferencesKey("user_sex")
        private val KEY_HEIGHT_CM = floatPreferencesKey("user_height_cm")
        private val KEY_WEIGHT_KG = floatPreferencesKey("user_weight_kg")

        // Equipment inventory (expanded multi-select)
        private val KEY_EQUIPMENT_INVENTORY = stringPreferencesKey("equipment_inventory")

        // Decathlon goals
        private val KEY_DECATHLON_GOALS = stringPreferencesKey("decathlon_goals")

        // Baseline fitness assessment
        private val KEY_BASELINE_ASSESSMENT = stringPreferencesKey("baseline_assessment")

        // Default session length (user can override per-session)
        private val KEY_DEFAULT_SESSION_MINUTES = intPreferencesKey("default_session_minutes")

        // Legacy session length key retained for backward compatibility reads
        private val KEY_SESSION_MINUTES = intPreferencesKey("session_minutes")

        // Foundation progress keys
        private val KEY_FOUNDATION_STREAK = intPreferencesKey("foundation_streak")
        private val KEY_FOUNDATION_LAST_COMPLETED = longPreferencesKey("foundation_last_completed")
        private val KEY_CARRY_L1_BASELINE = intPreferencesKey("carry_l1_baseline")

        private fun foundationLevelKey(category: FoundationCategory) =
            intPreferencesKey("foundation_level_${category.name.lowercase()}")

        private fun foundationDaysAtLevelKey(category: FoundationCategory) =
            intPreferencesKey("foundation_days_at_level_${category.name.lowercase()}")

        private const val DEFAULT_SESSION_MINUTES = 30
        private const val DEFAULT_FOUNDATION_LEVEL = 1
        private val DEFAULT_UNIT_SYSTEM = UnitSystem.Metric
        private val DEFAULT_THEME = ThemePreference.System
        private val DEFAULT_TEXT_SCALE = TextScalePreference.Normal
        private const val DEFAULT_REDUCE_MOTION = false
        private const val DEFAULT_HIGH_CONTRAST = false
        private const val DEFAULT_HAPTICS_ENABLED = true
        private const val DEFAULT_REST_MAIN_SECONDS = 120
        private const val DEFAULT_REST_ACCESSORY_SECONDS = 60
        private const val DEFAULT_AUTO_START_REST = false

        private const val DEFAULT_SNACK_ENABLED = true

        // Mon..Sun bits 0..6 set
        private const val DEFAULT_SNACK_DAYS_MASK = 0b1111111
        private const val DEFAULT_SNACK_START_HOUR = 9
        private const val DEFAULT_SNACK_END_HOUR = 18
        private val DEFAULT_SNACK_ALARM_MODE = AlarmMode.SOUND_AND_VIBRATE
        private const val DEFAULT_MICRODOSE_TRAINING_AGE = "intermediate"
    }
}

enum class UnitSystem(val storageValue: String) {
    Metric("metric"),
    Imperial("imperial"),
}

enum class ThemePreference(val storageValue: String) {
    System("system"),
    Light("light"),
    Dark("dark"),
}

enum class TextScalePreference(val storageValue: String, val scaleMultiplier: Float) {
    Small("small", 0.9f),
    Normal("normal", 1.0f),
    Large("large", 1.15f),
    ExtraLarge("extra_large", 1.3f),
}

data class RestPreset(
    val mainSeconds: Int,
    val accessorySeconds: Int,
)

data class UserSettings(
    val unitSystem: UnitSystem,
    val theme: ThemePreference,
    val textScale: TextScalePreference,
    val reduceMotion: Boolean,
    val highContrast: Boolean,
    val hapticsEnabled: Boolean,
    val restPreset: RestPreset,
    val autoStartRest: Boolean,
)

enum class HealthSyncStatusValue(val storageValue: String) {
    Never("never"),
    Pending("pending"),
    Success("success"),
    Error("error"),
}

data class HealthIntegrationSettings(
    val connected: Boolean,
    val sleepScopeGranted: Boolean,
    val restingHeartRateScopeGranted: Boolean,
    val lastSyncEpochMillis: Long?,
    val syncStatus: HealthSyncStatusValue,
    val lastErrorMessage: String?,
)

enum class AlarmMode(val storageValue: String) {
    SOUND_AND_VIBRATE("sound_and_vibrate"),
    SOUND_ONLY("sound_only"),
    VIBRATE_ONLY("vibrate_only"),
}

data class MovementSnackConfig(
    val enabled: Boolean,
    val activeDaysBitmask: Int,
    val startHour: Int,
    val endHour: Int,
    val soundUri: String? = null,
    val alarmMode: AlarmMode = AlarmMode.SOUND_AND_VIBRATE,
)
