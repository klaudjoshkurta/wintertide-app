package com.klaudjoshkurta.wintertide.domain.model

data class Keepsake(
    val surprise: DailySurprise,
    val isFavorite: Boolean,
    val completedSteps: Int,
) {
    val totalSteps: Int get() = surprise.checklistRes.size
}

data class Keepsakes(
    val saved: List<Keepsake> = emptyList(),
    val opened: List<Keepsake> = emptyList(),
)

data class SurpriseDetail(
    val surprise: DailySurprise,
    val isFavorite: Boolean,
    val checkedIndices: Set<Int>,
)
