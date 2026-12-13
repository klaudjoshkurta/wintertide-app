package com.klaudjoshkurta.wintertide.domain.model

data class CountdownState(
    val days: Long = 0,
    val hours: Long = 0,
    val minutes: Long = 0,
    val seconds: Long = 0,
    val isChristmasDay: Boolean = false,
    val currentMonth: Int = 1,
    val currentDayOfMonth: Int = 1,
    val nextDoorDay: Int? = null,
    val nextDoorHours: Long = 0,
    val nextDoorMinutes: Long = 0,
) {
    /** The highest door that can be opened today without preview mode. */
    val maxNaturalUnlockedDay: Int
        get() = when {
            currentMonth == 12 && currentDayOfMonth >= AdventCalendar.TOTAL_DOORS -> AdventCalendar.TOTAL_DOORS
            currentMonth == 12 -> currentDayOfMonth.coerceIn(1, AdventCalendar.TOTAL_DOORS)
            currentMonth == 1 && currentDayOfMonth <= 6 -> AdventCalendar.TOTAL_DOORS // Twelfth Night grace window
            else -> 0
        }

    /** The December day that is "today", if it falls within the advent window. */
    val adventDayToday: Int?
        get() = currentDayOfMonth.takeIf { currentMonth == 12 && it in 1..AdventCalendar.TOTAL_DOORS }
}

/** Remaining time until a locked door opens. */
data class TimeRemaining(
    val days: Long,
    val hours: Long,
    val minutes: Long,
)
