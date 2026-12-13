package com.klaudjoshkurta.wintertide.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.wintertide.domain.usecase.MarkDoorOpenedUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.ObserveSettingsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    observeSettings: ObserveSettingsUseCase,
    private val markDoorOpened: MarkDoorOpenedUseCase,
) : ViewModel() {

    private val pendingSurpriseDay = MutableStateFlow<Int?>(null)

    val uiState: StateFlow<MainUiState> = combine(
        observeSettings(),
        pendingSurpriseDay,
    ) { settings, pendingDay ->
        MainUiState(
            themeMode = settings.themeMode,
            snowfallEnabled = settings.snowfallEnabled,
            pendingSurpriseDay = pendingDay,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = MainUiState(),
    )

    fun onNotificationOpened(day: Int) {
        viewModelScope.launch {
            markDoorOpened(day)
            pendingSurpriseDay.value = day
        }
    }

    fun onPendingSurpriseHandled() {
        pendingSurpriseDay.value = null
    }
}
