package com.klaudjoshkurta.wintertide.ui.keepsakes

import com.klaudjoshkurta.wintertide.domain.model.Keepsake

enum class KeepsakesTab { SAVED, OPENED }

data class KeepsakesUiState(
    val selectedTab: KeepsakesTab = KeepsakesTab.SAVED,
    val saved: List<Keepsake> = emptyList(),
    val opened: List<Keepsake> = emptyList(),
) {
    val displayed: List<Keepsake>
        get() = when (selectedTab) {
            KeepsakesTab.SAVED -> saved
            KeepsakesTab.OPENED -> opened
        }
}
