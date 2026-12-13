package com.klaudjoshkurta.wintertide.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.klaudjoshkurta.wintertide.domain.model.ThemeMode
import com.klaudjoshkurta.wintertide.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/** Key-value app settings, stored in Preferences DataStore. */
@Singleton
class UserSettingsDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
        val REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val SNOWFALL_ENABLED = booleanPreferencesKey("snowfall_enabled")
        val PREVIEW_ALL_DOORS = booleanPreferencesKey("preview_all_doors")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    val settings: Flow<UserSettings> = dataStore.data.map { prefs ->
        val defaults = UserSettings()
        UserSettings(
            reminderEnabled = prefs[Keys.REMINDER_ENABLED] ?: defaults.reminderEnabled,
            reminderHour = prefs[Keys.REMINDER_HOUR] ?: defaults.reminderHour,
            reminderMinute = prefs[Keys.REMINDER_MINUTE] ?: defaults.reminderMinute,
            snowfallEnabled = prefs[Keys.SNOWFALL_ENABLED] ?: defaults.snowfallEnabled,
            previewAllDoors = prefs[Keys.PREVIEW_ALL_DOORS] ?: defaults.previewAllDoors,
            themeMode = ThemeMode.fromKey(prefs[Keys.THEME_MODE]),
        )
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.REMINDER_ENABLED] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        dataStore.edit {
            it[Keys.REMINDER_HOUR] = hour
            it[Keys.REMINDER_MINUTE] = minute
        }
    }

    suspend fun setSnowfallEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.SNOWFALL_ENABLED] = enabled }
    }

    suspend fun setPreviewAllDoors(enabled: Boolean) {
        dataStore.edit { it[Keys.PREVIEW_ALL_DOORS] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { it[Keys.THEME_MODE] = mode.key }
    }
}
