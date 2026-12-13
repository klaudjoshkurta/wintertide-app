package com.klaudjoshkurta.wintertide.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "door_progress")
data class DoorProgressEntity(
    @PrimaryKey val day: Int,
    @ColumnInfo(name = "is_opened") val isOpened: Boolean = false,
    @ColumnInfo(name = "is_favorite") val isFavorite: Boolean = false,
    @ColumnInfo(name = "opened_at") val openedAt: Long? = null,
)
