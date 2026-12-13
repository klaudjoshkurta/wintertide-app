package com.klaudjoshkurta.wintertide.ui.lockeddoor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.wintertide.domain.usecase.GetTimeUntilDoorUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.ObserveCountdownUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@HiltViewModel(assistedFactory = LockedDoorViewModel.Factory::class)
class LockedDoorViewModel @AssistedInject constructor(
    @Assisted private val day: Int,
    observeCountdown: ObserveCountdownUseCase,
    private val getTimeUntilDoor: GetTimeUntilDoorUseCase,
) : ViewModel() {

    // Ticks with the countdown so the remaining time stays current while the dialog is open.
    val uiState: StateFlow<LockedDoorUiState> = observeCountdown()
        .map { getTimeUntilDoor(day) }
        .distinctUntilChanged()
        .map { remaining -> LockedDoorUiState(day = day, timeRemaining = remaining) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LockedDoorUiState(day = day, timeRemaining = getTimeUntilDoor(day)),
        )

    @AssistedFactory
    interface Factory {
        fun create(day: Int): LockedDoorViewModel
    }
}
