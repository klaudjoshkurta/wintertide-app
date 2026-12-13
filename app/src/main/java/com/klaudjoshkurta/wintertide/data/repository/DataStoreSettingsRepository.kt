package com.klaudjoshkurta.wintertide.data.repository

import com.klaudjoshkurta.wintertide.data.local.datastore.UserSettingsDataSource
import com.klaudjoshkurta.wintertide.domain.model.ThemeMode
import com.klaudjoshkurta.wintertide.domain.model.UserSettings
import com.klaudjoshkurta.wintertide.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataSource: UserSettingsDataSource,
) : SettingsRepository {

    override val settings: Flow<UserSettings> = dataSource.settings

    override suspend fun setReminderEnabled(enabled: Boolean) = dataSource.setReminderEnabled(enabled)

    override suspend fun setReminderTime(hour: Int, minute: Int) = dataSource.setReminderTime(hour, minute)

    override suspend fun setSnowfallEnabled(enabled: Boolean) = dataSource.setSnowfallEnabled(enabled)

    override suspend fun setPreviewAllDoors(enabled: Boolean) = dataSource.setPreviewAllDoors(enabled)

    override suspend fun setThemeMode(mode: ThemeMode) = dataSource.setThemeMode(mode)
}
