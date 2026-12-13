package com.klaudjoshkurta.wintertide.data.local.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.klaudjoshkurta.wintertide.data.local.dao.ChecklistProgressDao
import com.klaudjoshkurta.wintertide.data.local.dao.DoorProgressDao
import com.klaudjoshkurta.wintertide.data.local.entity.ChecklistProgressEntity
import com.klaudjoshkurta.wintertide.data.local.entity.DoorProgressEntity

@Database(
    entities = [
        DoorProgressEntity::class,
        ChecklistProgressEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class WintertideDatabase : RoomDatabase() {
    abstract fun doorProgressDao(): DoorProgressDao

    abstract fun checklistProgressDao(): ChecklistProgressDao

    companion object {
        const val NAME = "wintertide.db"
    }
}
