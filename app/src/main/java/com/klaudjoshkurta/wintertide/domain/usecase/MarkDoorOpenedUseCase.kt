package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.AdventCalendar
import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import javax.inject.Inject

/** Marks a door as opened without date checks, e.g. when launched from the daily reminder. */
class MarkDoorOpenedUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
) {
    suspend operator fun invoke(day: Int) {
        if (day in 1..AdventCalendar.TOTAL_DOORS) {
            progressRepository.markDayOpened(day)
        }
    }
}
