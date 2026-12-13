package com.klaudjoshkurta.wintertide.ui.main

import com.klaudjoshkurta.wintertide.domain.model.ThemeMode

/** App-wide state that sits above any single screen. */
data class MainUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val snowfallEnabled: Boolean = true,
    /** A door to reveal because the app was opened from the daily reminder. */
    val pendingSurpriseDay: Int? = null,
)
