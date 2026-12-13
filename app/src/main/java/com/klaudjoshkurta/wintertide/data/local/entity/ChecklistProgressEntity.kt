package com.klaudjoshkurta.wintertide.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity

/** A completed checklist step. A row exists only while the step is checked. */
@Entity(
    tableName = "checklist_progress",
    primaryKeys = ["day", "item_index"],
)
data class ChecklistProgressEntity(
    val day: Int,
    @ColumnInfo(name = "item_index") val itemIndex: Int,
)
