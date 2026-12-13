package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import javax.inject.Inject

class ToggleFavoriteUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
) {
    suspend operator fun invoke(day: Int) = progressRepository.toggleFavorite(day)
}

class ToggleChecklistItemUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
) {
    suspend operator fun invoke(day: Int, index: Int) = progressRepository.toggleChecklistItem(day, index)
}

/** Closes every door and clears favorites and checklist progress. */
class ResetProgressUseCase @Inject constructor(
    private val progressRepository: ProgressRepository,
) {
    suspend operator fun invoke() = progressRepository.resetProgress()
}
