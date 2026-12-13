package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.CountdownState
import com.klaudjoshkurta.wintertide.domain.model.TimeRemaining
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** Pure date arithmetic for the Christmas countdown and door unlock times. */
internal object CountdownCalculator {

    fun countdownAt(now: Calendar): CountdownState {
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1
        val dayOfMonth = now.get(Calendar.DAY_OF_MONTH)

        if (month == 12 && dayOfMonth == 25) {
            return CountdownState(
                isChristmasDay = true,
                currentMonth = month,
                currentDayOfMonth = dayOfMonth,
                nextDoorDay = null,
            )
        }

        val christmasYear = if (month == 12 && dayOfMonth > 25) year + 1 else year
        val diffMillis = (decemberMidnight(now, christmasYear, 25) - now.timeInMillis).coerceAtLeast(0L)

        val nextDoorDay = if (month == 12 && dayOfMonth in 1..24) dayOfMonth + 1 else 1
        val doorYear = if (month == 12 && dayOfMonth > 24) year + 1 else year
        val doorDiff = (decemberMidnight(now, doorYear, nextDoorDay) - now.timeInMillis).coerceAtLeast(0L)

        return CountdownState(
            days = TimeUnit.MILLISECONDS.toDays(diffMillis),
            hours = TimeUnit.MILLISECONDS.toHours(diffMillis) % 24,
            minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis) % 60,
            seconds = TimeUnit.MILLISECONDS.toSeconds(diffMillis) % 60,
            isChristmasDay = false,
            currentMonth = month,
            currentDayOfMonth = dayOfMonth,
            nextDoorDay = nextDoorDay,
            nextDoorHours = TimeUnit.MILLISECONDS.toHours(doorDiff),
            nextDoorMinutes = TimeUnit.MILLISECONDS.toMinutes(doorDiff) % 60,
        )
    }

    fun timeUntilDoor(day: Int, now: Calendar): TimeRemaining {
        val year = now.get(Calendar.YEAR)
        val month = now.get(Calendar.MONTH) + 1
        val targetYear = when {
            month < 12 -> year
            day >= now.get(Calendar.DAY_OF_MONTH) -> year
            else -> year + 1
        }
        val diffMillis = (decemberMidnight(now, targetYear, day) - now.timeInMillis).coerceAtLeast(0L)
        return TimeRemaining(
            days = TimeUnit.MILLISECONDS.toDays(diffMillis),
            hours = TimeUnit.MILLISECONDS.toHours(diffMillis) % 24,
            minutes = TimeUnit.MILLISECONDS.toMinutes(diffMillis) % 60,
        )
    }

    private fun decemberMidnight(reference: Calendar, year: Int, day: Int): Long =
        (reference.clone() as Calendar).apply {
            set(year, Calendar.DECEMBER, day, 0, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
}
