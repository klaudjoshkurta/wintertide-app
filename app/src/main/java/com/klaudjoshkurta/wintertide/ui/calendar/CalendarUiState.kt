package com.klaudjoshkurta.wintertide.ui.calendar

import androidx.annotation.StringRes
import com.klaudjoshkurta.wintertide.R
import com.klaudjoshkurta.wintertide.domain.model.CalendarFilter
import com.klaudjoshkurta.wintertide.domain.model.CountdownState
import com.klaudjoshkurta.wintertide.domain.model.DailySurprise

data class CalendarUiState(
    val isLoading: Boolean = true,
    val countdown: CountdownState = CountdownState(),
    val doors: List<DoorUiModel> = emptyList(),
    val activeFilter: CalendarFilter = CalendarFilter.ALL,
    val openedCount: Int = 0,
    val todayDay: Int? = null,
    val todayAlreadyOpened: Boolean = false,
    val previewModeEnabled: Boolean = false,
    /** Door currently playing its unlock animation. */
    val unlockingDay: Int? = null,
    /** Incremented to trigger the confetti burst. */
    val celebrationToken: Int = 0,
    /** One-off navigation request for the UI to act on, then acknowledge. */
    val navigationEvent: CalendarNavigationEvent? = null,
)

data class DoorUiModel(
    val surprise: DailySurprise,
    val isUnlocked: Boolean,
    val isOpened: Boolean,
    val isFavorite: Boolean,
    val isToday: Boolean,
)

sealed interface CalendarNavigationEvent {
    data class OpenSurprise(val day: Int) : CalendarNavigationEvent
    data class DoorLocked(val day: Int) : CalendarNavigationEvent
}

@get:StringRes
val CalendarFilter.labelRes: Int
    get() = when (this) {
        CalendarFilter.ALL -> R.string.filter_all
        CalendarFilter.READY -> R.string.filter_ready
        CalendarFilter.OPENED -> R.string.filter_opened
        CalendarFilter.FAVORITES -> R.string.filter_favorites
    }
