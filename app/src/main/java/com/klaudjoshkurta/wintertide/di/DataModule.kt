package com.klaudjoshkurta.wintertide.di

import com.klaudjoshkurta.wintertide.data.repository.DataStoreSettingsRepository
import com.klaudjoshkurta.wintertide.data.repository.OfflineProgressRepository
import com.klaudjoshkurta.wintertide.data.repository.OfflineSurpriseRepository
import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import com.klaudjoshkurta.wintertide.domain.repository.ReminderScheduler
import com.klaudjoshkurta.wintertide.domain.repository.SettingsRepository
import com.klaudjoshkurta.wintertide.domain.repository.SurpriseRepository
import com.klaudjoshkurta.wintertide.domain.time.TimeProvider
import com.klaudjoshkurta.wintertide.notifications.AlarmReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.util.Calendar

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {

    @Binds
    abstract fun bindSurpriseRepository(impl: OfflineSurpriseRepository): SurpriseRepository

    @Binds
    abstract fun bindProgressRepository(impl: OfflineProgressRepository): ProgressRepository

    @Binds
    abstract fun bindSettingsRepository(impl: DataStoreSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindReminderScheduler(impl: AlarmReminderScheduler): ReminderScheduler

    companion object {
        @Provides
        fun provideTimeProvider(): TimeProvider = TimeProvider { Calendar.getInstance() }
    }
}
