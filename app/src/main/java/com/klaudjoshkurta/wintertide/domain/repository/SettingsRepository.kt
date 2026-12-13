package com.klaudjoshkurta.wintertide.domain.repository

import com.klaudjoshkurta.wintertide.domain.model.ThemeMode
import com.klaudjoshkurta.wintertide.domain.model.UserSettings
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<UserSettings>

    suspend fun setReminderEnabled(enabled: Boolean)

    suspend fun setReminderTime(hour: Int, minute: Int)

    suspend fun setSnowfallEnabled(enabled: Boolean)

    suspend fun setPreviewAllDoors(enabled: Boolean)

    suspend fun setThemeMode(mode: ThemeMode)
}
