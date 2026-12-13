package com.klaudjoshkurta.wintertide.domain.usecase

import com.klaudjoshkurta.wintertide.domain.model.SurpriseDetail
import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import com.klaudjoshkurta.wintertide.domain.repository.SurpriseRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import javax.inject.Inject

/** Emits a surprise with its favorite and checklist state, or `null` if the day does not exist. */
class ObserveSurpriseDetailUseCase @Inject constructor(
    private val surpriseRepository: SurpriseRepository,
    private val progressRepository: ProgressRepository,
) {
    operator fun invoke(day: Int): Flow<SurpriseDetail?> {
        val surprise = surpriseRepository.getSurprise(day) ?: return flowOf(null)
        return progressRepository.progress.map { progress ->
            SurpriseDetail(
                surprise = surprise,
                isFavorite = progress.isFavorite(day),
                checkedIndices = progress.checkedIndices(day),
            )
        }
    }
}
