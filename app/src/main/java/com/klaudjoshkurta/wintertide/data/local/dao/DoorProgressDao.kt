package com.klaudjoshkurta.wintertide.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import com.klaudjoshkurta.wintertide.data.local.entity.DoorProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class DoorProgressDao {

    @Query("SELECT * FROM door_progress")
    abstract fun observeAll(): Flow<List<DoorProgressEntity>>

    @Query("SELECT * FROM door_progress WHERE day = :day")
    abstract suspend fun get(day: Int): DoorProgressEntity?

    @Upsert
    abstract suspend fun upsert(entity: DoorProgressEntity)

    @Query("DELETE FROM door_progress")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun markOpened(day: Int, openedAt: Long) {
        val current = get(day) ?: DoorProgressEntity(day = day)
        if (!current.isOpened) {
            upsert(current.copy(isOpened = true, openedAt = openedAt))
        }
    }

    @Transaction
    open suspend fun toggleFavorite(day: Int) {
        val current = get(day) ?: DoorProgressEntity(day = day)
        upsert(current.copy(isFavorite = !current.isFavorite))
    }
}
