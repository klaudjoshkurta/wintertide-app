package com.klaudjoshkurta.wintertide.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.klaudjoshkurta.wintertide.data.local.entity.ChecklistProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class ChecklistProgressDao {

    @Query("SELECT * FROM checklist_progress")
    abstract fun observeAll(): Flow<List<ChecklistProgressEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    abstract suspend fun insert(entity: ChecklistProgressEntity)

    @Delete
    abstract suspend fun delete(entity: ChecklistProgressEntity): Int

    @Query("DELETE FROM checklist_progress")
    abstract suspend fun deleteAll()

    @Transaction
    open suspend fun toggle(day: Int, index: Int) {
        val entity = ChecklistProgressEntity(day = day, itemIndex = index)
        if (delete(entity) == 0) insert(entity)
    }
}
