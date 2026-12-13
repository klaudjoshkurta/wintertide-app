package com.klaudjoshkurta.wintertide.data.local.datastore

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/** Progress as the app stored it in DataStore before it moved to Room. */
data class LegacyProgress(
    val openedDays: Set<Int>,
    val favoriteDays: Set<Int>,
    /** Checked steps as (day, item index) pairs. */
    val checkedItems: Set<Pair<Int, Int>>,
) {
    val isEmpty: Boolean get() = openedDays.isEmpty() && favoriteDays.isEmpty() && checkedItems.isEmpty()
}

/**
 * Reads and clears the progress keys older app versions wrote to the shared
 * `wintertide_preferences` DataStore. Only used by the one-time move into Room.
 */
@Singleton
class LegacyProgressDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    private object Keys {
        val OPENED_DAYS = stringSetPreferencesKey("opened_days")
        val FAVORITE_DAYS = stringSetPreferencesKey("favorite_days")
        /** Entries look like "<day>_<itemIndex>". */
        val CHECKED_ITEMS = stringSetPreferencesKey("checked_items")
    }

    /** Returns the stored legacy progress, or null when there is none left to move. */
    suspend fun read(): LegacyProgress? {
        val prefs = dataStore.data.first()
        if (Keys.OPENED_DAYS !in prefs && Keys.FAVORITE_DAYS !in prefs && Keys.CHECKED_ITEMS !in prefs) {
            return null
        }
        return LegacyProgress(
            openedDays = prefs[Keys.OPENED_DAYS].orEmpty().mapNotNullTo(mutableSetOf()) { it.toIntOrNull() },
            favoriteDays = prefs[Keys.FAVORITE_DAYS].orEmpty().mapNotNullTo(mutableSetOf()) { it.toIntOrNull() },
            checkedItems = prefs[Keys.CHECKED_ITEMS].orEmpty().mapNotNullTo(mutableSetOf(), ::parseChecklistKey),
        )
    }

    suspend fun clear() {
        dataStore.edit { prefs ->
            prefs.remove(Keys.OPENED_DAYS)
            prefs.remove(Keys.FAVORITE_DAYS)
            prefs.remove(Keys.CHECKED_ITEMS)
        }
    }

    private fun parseChecklistKey(key: String): Pair<Int, Int>? {
        val day = key.substringBefore('_', "").toIntOrNull() ?: return null
        val index = key.substringAfter('_', "").toIntOrNull() ?: return null
        return day to index
    }
}
