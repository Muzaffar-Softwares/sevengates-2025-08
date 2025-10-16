package com.sevengates.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.sevengates.ui.EquipmentOption
import com.sevengates.ui.UserProfile
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appPreferencesDataStore: DataStore<Preferences> by preferencesDataStore(name = "sevengates_prefs")

class PreferencesRepository(private val context: Context) {
    private val dataStore = context.appPreferencesDataStore

    // TODO(satria): persist notification/program settings for Profile tab (docs/PROGRESS_PROFILE_DATA_CONTRACT.md).
    val profileFlow: Flow<UserProfile?> =
        dataStore.data.map { prefs ->
            if (prefs[KEY_ONBOARDING_COMPLETE] != true) return@map null
            val minutes = prefs[KEY_SESSION_MINUTES] ?: DEFAULT_SESSION_MINUTES
            val caution = prefs[KEY_RISK_FLAG] ?: false
            val equipment =
                prefs[KEY_EQUIPMENT]?.let { stored ->
                    EquipmentOption.values().firstOrNull { it.storageValue == stored }
                } ?: EquipmentOption.BODYWEIGHT
            UserProfile(sessionMinutes = minutes, caution = caution, equipment = equipment)
        }

    suspend fun saveProfile(profile: UserProfile) {
        dataStore.edit { prefs ->
            prefs[KEY_ONBOARDING_COMPLETE] = true
            prefs[KEY_SESSION_MINUTES] = profile.sessionMinutes
            prefs[KEY_RISK_FLAG] = profile.caution
            prefs[KEY_EQUIPMENT] = profile.equipment.storageValue
        }
    }

    companion object {
        private val KEY_ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        private val KEY_SESSION_MINUTES = intPreferencesKey("session_minutes")
        private val KEY_RISK_FLAG = booleanPreferencesKey("risk_flag")
        private val KEY_EQUIPMENT = stringPreferencesKey("equipment")

        private const val DEFAULT_SESSION_MINUTES = 30
    }
}
