package com.klaudjoshkurta.wintertide.ui.settings

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.ThemeMode
import com.klaudjoshkurta.wintertide.domain.usecase.ObserveSettingsUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.ResetProgressUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.SendTestNotificationUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.SetPreviewAllDoorsUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.SetReminderEnabledUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.SetReminderTimeUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.SetSnowfallEnabledUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.SetThemeModeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    observeSettings: ObserveSettingsUseCase,
    private val setReminderEnabled: SetReminderEnabledUseCase,
    private val setReminderTime: SetReminderTimeUseCase,
    private val setSnowfallEnabled: SetSnowfallEnabledUseCase,
    private val setPreviewAllDoors: SetPreviewAllDoorsUseCase,
    private val setThemeMode: SetThemeModeUseCase,
    private val resetProgress: ResetProgressUseCase,
    private val sendTestNotification: SendTestNotificationUseCase,
) : ViewModel() {

    private val userMessage = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<SettingsUiState> = combine(
        observeSettings(),
        userMessage,
    ) { settings, message ->
        SettingsUiState(settings = settings, userMessage = message)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(),
    )

    fun onReminderEnabledChange(enabled: Boolean) {
        viewModelScope.launch { setReminderEnabled(enabled) }
    }

    fun onReminderTimeChange(hour: Int, minute: Int) {
        viewModelScope.launch { setReminderTime(hour, minute) }
    }

    fun onSnowfallEnabledChange(enabled: Boolean) {
        viewModelScope.launch { setSnowfallEnabled(enabled) }
    }

    fun onPreviewAllDoorsChange(enabled: Boolean) {
        viewModelScope.launch { setPreviewAllDoors(enabled) }
    }

    fun onThemeModeChange(mode: ThemeMode) {
        viewModelScope.launch { setThemeMode(mode) }
    }

    fun onResetProgress() {
        viewModelScope.launch {
            resetProgress()
            showMessage(R.string.settings_reset_done)
        }
    }

    fun onSendTestNotification() {
        val sent = sendTestNotification()
        showMessage(if (sent) R.string.settings_test_sent else R.string.settings_test_unavailable)
    }

    fun onNotificationPermissionDenied() {
        showMessage(R.string.settings_permission_declined)
    }

    fun onMessageShown() {
        userMessage.value = null
    }

    private fun showMessage(@StringRes message: Int) {
        userMessage.value = message
    }
}
