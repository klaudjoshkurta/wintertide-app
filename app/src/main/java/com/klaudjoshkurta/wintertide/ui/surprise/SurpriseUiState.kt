package com.klaudjoshkurta.wintertide.ui.surprise

import com.klaudjoshkurta.wintertide.domain.model.SurpriseDetail

sealed interface SurpriseUiState {
    data object Loading : SurpriseUiState

    data object NotFound : SurpriseUiState

    data class Success(val detail: SurpriseDetail) : SurpriseUiState
}
