package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.ThemeMode
import com.klaudjoshkurta.wintertide.domain.model.UserSettings
import com.klaudjoshkurta.wintertide.domain.repository.ReminderScheduler
import com.klaudjoshkurta.wintertide.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject

class ObserveSettingsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<UserSettings> = settingsRepository.settings
}

/** Persists the reminder toggle and schedules or cancels the daily alarm to match. */
class SetReminderEnabledUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend operator fun invoke(enabled: Boolean) {
        settingsRepository.setReminderEnabled(enabled)
        if (enabled) {
            val settings = settingsRepository.settings.first()
            reminderScheduler.scheduleDailyReminder(settings.reminderHour, settings.reminderMinute)
        } else {
            reminderScheduler.cancelDailyReminder()
        }
    }
}

/** Persists the reminder time and reschedules the alarm when reminders are on. */
class SetReminderTimeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend operator fun invoke(hour: Int, minute: Int) {
        settingsRepository.setReminderTime(hour, minute)
        if (settingsRepository.settings.first().reminderEnabled) {
            reminderScheduler.scheduleDailyReminder(hour, minute)
        }
    }
}

/** Re-arms the daily alarm from stored settings, e.g. after a reboot or app update. */
class RestoreReminderUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
    private val reminderScheduler: ReminderScheduler,
) {
    suspend operator fun invoke() {
        val settings = settingsRepository.settings.first()
        if (settings.reminderEnabled) {
            reminderScheduler.scheduleDailyReminder(settings.reminderHour, settings.reminderMinute)
        }
    }
}

class SendTestNotificationUseCase @Inject constructor(
    private val reminderScheduler: ReminderScheduler,
) {
    operator fun invoke(): Boolean = reminderScheduler.showTestNotification()
}

class SetSnowfallEnabledUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = settingsRepository.setSnowfallEnabled(enabled)
}

class SetPreviewAllDoorsUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(enabled: Boolean) = settingsRepository.setPreviewAllDoors(enabled)
}

class SetThemeModeUseCase @Inject constructor(
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(mode: ThemeMode) = settingsRepository.setThemeMode(mode)
}
