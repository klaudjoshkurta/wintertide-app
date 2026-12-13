package com.klaudjoshkurta.wintertide.domain.model

/**
 * A snapshot of everything needed to render the advent calendar, along with the rules
 * that decide which doors are available.
 */
data class AdventCalendar(
    val surprises: List<DailySurprise>,
    val countdown: CountdownState,
    val progress: UserProgress,
    val settings: UserSettings,
) {
    val openedCount: Int get() = progress.openedDays.size

    fun isDayUnlocked(day: Int): Boolean =
        settings.previewAllDoors || day <= countdown.maxNaturalUnlockedDay

    /** The door to highlight as "today": the current December day, or the next unopened door in preview mode. */
    val todayHighlightDay: Int?
        get() = countdown.adventDayToday
            ?: if (settings.previewAllDoors) {
                (1..TOTAL_DOORS).firstOrNull { it !in progress.openedDays } ?: TOTAL_DOORS
            } else {
                null
            }

    fun filter(filter: CalendarFilter): List<DailySurprise> = when (filter) {
        CalendarFilter.ALL -> surprises
        CalendarFilter.READY -> surprises.filter { isDayUnlocked(it.day) && !progress.isOpened(it.day) }
        CalendarFilter.OPENED -> surprises.filter { progress.isOpened(it.day) }
        CalendarFilter.FAVORITES -> surprises.filter { progress.isFavorite(it.day) }
    }

    companion object {
        const val TOTAL_DOORS = 25
    }
}

enum class CalendarFilter {
    ALL,
    READY,
    OPENED,
    FAVORITES,
}

/** Outcome of trying to open a door. */
enum class DoorOpenResult {
    LOCKED,
    ALREADY_OPENED,
    NEWLY_OPENED,
}
