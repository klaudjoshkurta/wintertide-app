package com.klaudjoshkurta.wintertide.ui.keepsakes

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.wintertide.domain.usecase.ObserveKeepsakesUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.ToggleFavoriteUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class KeepsakesViewModel @Inject constructor(
    observeKeepsakes: ObserveKeepsakesUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val selectedTab = savedStateHandle.getStateFlow(KEY_TAB, KeepsakesTab.SAVED)

    val uiState: StateFlow<KeepsakesUiState> = combine(
        observeKeepsakes(),
        selectedTab,
    ) { keepsakes, tab ->
        KeepsakesUiState(
            selectedTab = tab,
            saved = keepsakes.saved,
            opened = keepsakes.opened,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = KeepsakesUiState(),
    )

    fun onTabSelected(tab: KeepsakesTab) {
        savedStateHandle[KEY_TAB] = tab
    }

    fun onToggleFavorite(day: Int) {
        viewModelScope.launch { toggleFavorite(day) }
    }

    private companion object {
        const val KEY_TAB = "keepsakes_tab"
    }
}
