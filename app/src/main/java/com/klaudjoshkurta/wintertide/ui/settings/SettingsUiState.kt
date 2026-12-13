package com.klaudjoshkurta.wintertide.ui.settings

import androidx.annotation.StringRes
import com.klaudjoshkurta.wintertide.domain.model.UserSettings

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    /** A message to show once in a snackbar, then acknowledge via `onMessageShown`. */
    @StringRes val userMessage: Int? = null,
)
