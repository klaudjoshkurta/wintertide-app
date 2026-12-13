package com.klaudjoshkurta.wintertide.data.local

import androidx.room.withTransaction
import com.klaudjoshkurta.wintertide.data.local.dao.ChecklistProgressDao
import com.klaudjoshkurta.wintertide.data.local.dao.DoorProgressDao
import com.klaudjoshkurta.wintertide.data.local.database.WintertideDatabase
import com.klaudjoshkurta.wintertide.data.local.datastore.LegacyProgressDataSource
import com.klaudjoshkurta.wintertide.data.local.entity.ChecklistProgressEntity
import com.klaudjoshkurta.wintertide.data.local.entity.DoorProgressEntity
import com.klaudjoshkurta.wintertide.domain.model.AdventCalendar
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Moves progress saved by older app versions (opened doors, favorites and checked steps in
 * DataStore) into Room, once. Legacy values are merged into whatever Room already holds, and
 * the DataStore keys are removed only after the Room transaction commits, so an interrupted
 * run is simply repeated on the next launch.
 */
@Singleton
class LegacyProgressMigrator @Inject constructor(
    private val database: WintertideDatabase,
    private val doorProgressDao: DoorProgressDao,
    private val checklistProgressDao: ChecklistProgressDao,
    private val legacyProgress: LegacyProgressDataSource,
) {
    private val mutex = Mutex()

    @Volatile
    private var done = false

    suspend fun migrateIfNeeded() {
        if (done) return
        mutex.withLock {
            if (done) return
            val legacy = legacyProgress.read()
            if (legacy != null) {
                if (!legacy.isEmpty) {
                    database.withTransaction { merge(legacy.openedDays, legacy.favoriteDays, legacy.checkedItems) }
                }
                legacyProgress.clear()
            }
            done = true
        }
    }

    private suspend fun merge(opened: Set<Int>, favorites: Set<Int>, checked: Set<Pair<Int, Int>>) {
        val validDays = 1..AdventCalendar.TOTAL_DOORS
        (opened + favorites).filter { it in validDays }.forEach { day ->
            val current = doorProgressDao.get(day) ?: DoorProgressEntity(day = day)
            doorProgressDao.upsert(
                current.copy(
                    isOpened = current.isOpened || day in opened,
                    isFavorite = current.isFavorite || day in favorites,
                ),
            )
        }
        checked
            .filter { (day, index) -> day in validDays && index >= 0 }
            .forEach { (day, index) -> checklistProgressDao.insert(ChecklistProgressEntity(day, index)) }
    }
}
