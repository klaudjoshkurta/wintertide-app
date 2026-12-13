package com.klaudjoshkurta.wintertide.ui.lockeddoor

import com.klaudjoshkurta.wintertide.domain.model.TimeRemaining

data class LockedDoorUiState(
    val day: Int,
    val timeRemaining: TimeRemaining? = null,
)
