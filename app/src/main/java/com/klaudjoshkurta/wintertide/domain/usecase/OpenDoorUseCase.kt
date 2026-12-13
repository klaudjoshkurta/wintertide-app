package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.AdventCalendar
import com.klaudjoshkurta.wintertide.domain.model.DoorOpenResult
import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import com.klaudjoshkurta.wintertide.domain.repository.SettingsRepository
import com.klaudjoshkurta.wintertide.domain.repository.SurpriseRepository
import com.klaudjoshkurta.wintertide.domain.time.TimeProvider
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/** Opens a door if today's date (or preview mode) allows it, recording it as opened. */
class OpenDoorUseCase @Inject constructor(
    private val surpriseRepository: SurpriseRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val timeProvider: TimeProvider,
) {
    suspend operator fun invoke(day: Int): DoorOpenResult {
        val calendar = AdventCalendar(
            surprises = surpriseRepository.getSurprises(),
            countdown = CountdownCalculator.countdownAt(timeProvider.now()),
            progress = progressRepository.progress.first(),
            settings = settingsRepository.settings.first(),
        )
        return when {
            !calendar.isDayUnlocked(day) -> DoorOpenResult.LOCKED
            calendar.progress.isOpened(day) -> DoorOpenResult.ALREADY_OPENED
            else -> {
                progressRepository.markDayOpened(day)
                DoorOpenResult.NEWLY_OPENED
            }
        }
    }
}
