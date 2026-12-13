package com.klaudjoshkurta.wintertide.ui.surprise

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.wintertide.domain.usecase.ObserveSurpriseDetailUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.ToggleChecklistItemUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.ToggleFavoriteUseCase
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel(assistedFactory = SurpriseViewModel.Factory::class)
class SurpriseViewModel @AssistedInject constructor(
    @Assisted private val day: Int,
    observeSurpriseDetail: ObserveSurpriseDetailUseCase,
    private val toggleFavorite: ToggleFavoriteUseCase,
    private val toggleChecklistItem: ToggleChecklistItemUseCase,
) : ViewModel() {

    val uiState: StateFlow<SurpriseUiState> = observeSurpriseDetail(day)
        .map { detail -> detail?.let(SurpriseUiState::Success) ?: SurpriseUiState.NotFound }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = SurpriseUiState.Loading,
        )

    fun onToggleFavorite() {
        viewModelScope.launch { toggleFavorite(day) }
    }

    fun onToggleChecklistItem(index: Int) {
        viewModelScope.launch { toggleChecklistItem(day, index) }
    }

    @AssistedFactory
    interface Factory {
        fun create(day: Int): SurpriseViewModel
    }
}
