package com.klaudjoshkurta.wintertide.domain.model

/** Identifies one step of a surprise's checklist. */
data class ChecklistItemId(val day: Int, val index: Int)

data class UserProgress(
    val openedDays: Set<Int> = emptySet(),
    val favoriteDays: Set<Int> = emptySet(),
    val checkedItems: Set<ChecklistItemId> = emptySet(),
) {
    fun isOpened(day: Int): Boolean = day in openedDays

    fun isFavorite(day: Int): Boolean = day in favoriteDays

    fun checkedIndices(day: Int): Set<Int> =
        checkedItems.asSequence().filter { it.day == day }.map { it.index }.toSet()
}
