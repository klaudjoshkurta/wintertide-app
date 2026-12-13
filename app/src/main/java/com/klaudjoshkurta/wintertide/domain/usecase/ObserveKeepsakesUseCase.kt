package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.Keepsake
import com.klaudjoshkurta.wintertide.domain.model.Keepsakes
import com.klaudjoshkurta.wintertide.domain.model.UserProgress
import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import com.klaudjoshkurta.wintertide.domain.repository.SurpriseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Emits the user's saved and opened surprises, ordered by day. */
class ObserveKeepsakesUseCase @Inject constructor(
    private val surpriseRepository: SurpriseRepository,
    private val progressRepository: ProgressRepository,
) {
    operator fun invoke(): Flow<Keepsakes> = progressRepository.progress.map { progress ->
        Keepsakes(
            saved = progress.favoriteDays.toKeepsakes(progress),
            opened = progress.openedDays.toKeepsakes(progress),
        )
    }

    private fun Set<Int>.toKeepsakes(progress: UserProgress): List<Keepsake> =
        sorted().mapNotNull { day ->
            surpriseRepository.getSurprise(day)?.let { surprise ->
                Keepsake(
                    surprise = surprise,
                    isFavorite = progress.isFavorite(day),
                    completedSteps = progress.checkedIndices(day).count { it < surprise.checklistRes.size },
                )
            }
        }
}
