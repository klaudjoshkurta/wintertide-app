package com.klaudjoshkurta.wintertide.data.repository

import androidx.room.withTransaction
import com.klaudjoshkurta.wintertide.data.local.LegacyProgressMigrator
import com.klaudjoshkurta.wintertide.data.local.dao.ChecklistProgressDao
import com.klaudjoshkurta.wintertide.data.local.dao.DoorProgressDao
import com.klaudjoshkurta.wintertide.data.local.database.WintertideDatabase
import com.klaudjoshkurta.wintertide.domain.model.ChecklistItemId
import com.klaudjoshkurta.wintertide.domain.model.UserProgress
import com.klaudjoshkurta.wintertide.domain.repository.ProgressRepository
import com.klaudjoshkurta.wintertide.domain.time.TimeProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class OfflineProgressRepository @Inject constructor(
    private val database: WintertideDatabase,
    private val doorProgressDao: DoorProgressDao,
    private val checklistProgressDao: ChecklistProgressDao,
    private val legacyMigrator: LegacyProgressMigrator,
    private val timeProvider: TimeProvider,
) : ProgressRepository {

    // Every read and write first brings over progress saved by older versions, so nothing
    // observes or changes Room before that progress is in it.
    override val progress: Flow<UserProgress> = flow {
        legacyMigrator.migrateIfNeeded()
        emitAll(
            combine(
                doorProgressDao.observeAll(),
                checklistProgressDao.observeAll(),
            ) { doors, checklist ->
                UserProgress(
                    openedDays = doors.filter { it.isOpened }.mapTo(mutableSetOf()) { it.day },
                    favoriteDays = doors.filter { it.isFavorite }.mapTo(mutableSetOf()) { it.day },
                    checkedItems = checklist.mapTo(mutableSetOf()) { ChecklistItemId(it.day, it.itemIndex) },
                )
            },
        )
    }

    override suspend fun markDayOpened(day: Int) {
        legacyMigrator.migrateIfNeeded()
        doorProgressDao.markOpened(day, openedAt = timeProvider.now().timeInMillis)
    }

    override suspend fun toggleFavorite(day: Int) {
        legacyMigrator.migrateIfNeeded()
        doorProgressDao.toggleFavorite(day)
    }

    override suspend fun toggleChecklistItem(day: Int, index: Int) {
        legacyMigrator.migrateIfNeeded()
        checklistProgressDao.toggle(day, index)
    }

    override suspend fun resetProgress() {
        legacyMigrator.migrateIfNeeded()
        database.withTransaction {
            doorProgressDao.deleteAll()
            checklistProgressDao.deleteAll()
        }
    }
}
