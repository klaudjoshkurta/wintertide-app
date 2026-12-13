package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.AdventCalendar
import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import com.klaudjoshkurta.wintertide.domain.repository.SettingsRepository
import com.klaudjoshkurta.wintertide.domain.repository.SurpriseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

/** Combines content, countdown, progress and settings into a live [AdventCalendar]. */
class ObserveAdventCalendarUseCase @Inject constructor(
    private val surpriseRepository: SurpriseRepository,
    private val progressRepository: ProgressRepository,
    private val settingsRepository: SettingsRepository,
    private val observeCountdown: ObserveCountdownUseCase,
) {
    operator fun invoke(): Flow<AdventCalendar> = combine(
        observeCountdown(),
        progressRepository.progress,
        settingsRepository.settings,
    ) { countdown, progress, settings ->
        AdventCalendar(
            surprises = surpriseRepository.getSurprises(),
            countdown = countdown,
            progress = progress,
            settings = settings,
        )
    }
}
