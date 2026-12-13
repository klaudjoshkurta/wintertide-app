package com.klaudjoshkurta.wintertide.ui.calendar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.wintertide.domain.model.CalendarFilter
import com.klaudjoshkurta.wintertide.domain.model.DoorOpenResult
import com.klaudjoshkurta.wintertide.domain.usecase.ObserveAdventCalendarUseCase
import com.klaudjoshkurta.wintertide.domain.usecase.OpenDoorUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CalendarViewModel @Inject constructor(
    observeAdventCalendar: ObserveAdventCalendarUseCase,
    private val openDoor: OpenDoorUseCase,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val activeFilter = savedStateHandle.getStateFlow(KEY_FILTER, CalendarFilter.ALL)
    private val transientState = MutableStateFlow(TransientState())

    val uiState: StateFlow<CalendarUiState> = combine(
        observeAdventCalendar(),
        activeFilter,
        transientState,
    ) { calendar, filter, transient ->
        val todayDay = calendar.todayHighlightDay
        CalendarUiState(
            isLoading = false,
            countdown = calendar.countdown,
            doors = calendar.filter(filter).map { surprise ->
                DoorUiModel(
                    surprise = surprise,
                    isUnlocked = calendar.isDayUnlocked(surprise.day),
                    isOpened = calendar.progress.isOpened(surprise.day),
                    isFavorite = calendar.progress.isFavorite(surprise.day),
                    isToday = surprise.day == todayDay,
                )
            },
            activeFilter = filter,
            openedCount = calendar.openedCount,
            todayDay = todayDay,
            todayAlreadyOpened = todayDay != null && calendar.progress.isOpened(todayDay),
            previewModeEnabled = calendar.settings.previewAllDoors,
            unlockingDay = transient.unlockingDay,
            celebrationToken = transient.celebrationToken,
            navigationEvent = transient.navigationEvent,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CalendarUiState(),
    )

    fun onFilterSelected(filter: CalendarFilter) {
        savedStateHandle[KEY_FILTER] = filter
    }

    fun onDoorClick(day: Int) {
        if (transientState.value.unlockingDay != null) return
        viewModelScope.launch {
            when (openDoor(day)) {
                DoorOpenResult.LOCKED -> emitNavigation(CalendarNavigationEvent.DoorLocked(day))
                DoorOpenResult.ALREADY_OPENED -> emitNavigation(CalendarNavigationEvent.OpenSurprise(day))
                DoorOpenResult.NEWLY_OPENED -> {
                    // Play the door flip and confetti before revealing the surprise.
                    transientState.update {
                        it.copy(unlockingDay = day, celebrationToken = it.celebrationToken + 1)
                    }
                    delay(UNLOCK_ANIMATION_MILLIS)
                    transientState.update {
                        it.copy(unlockingDay = null, navigationEvent = CalendarNavigationEvent.OpenSurprise(day))
                    }
                }
            }
        }
    }

    fun onNavigationHandled() {
        transientState.update { it.copy(navigationEvent = null) }
    }

    private fun emitNavigation(event: CalendarNavigationEvent) {
        transientState.update { it.copy(navigationEvent = event) }
    }

    private data class TransientState(
        val unlockingDay: Int? = null,
        val celebrationToken: Int = 0,
        val navigationEvent: CalendarNavigationEvent? = null,
    )

    private companion object {
        const val KEY_FILTER = "calendar_filter"
        const val UNLOCK_ANIMATION_MILLIS = 480L
    }
}
