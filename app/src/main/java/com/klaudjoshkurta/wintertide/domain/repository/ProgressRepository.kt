package com.klaudjoshkurta.wintertide.domain.repository

import com.klaudjoshkurta.wintertide.domain.model.UserProgress
import kotlinx.coroutines.flow.Flow

interface ProgressRepository {
    val progress: Flow<UserProgress>

    suspend fun markDayOpened(day: Int)

    suspend fun toggleFavorite(day: Int)

    suspend fun toggleChecklistItem(day: Int, index: Int)

    suspend fun resetProgress()
}
