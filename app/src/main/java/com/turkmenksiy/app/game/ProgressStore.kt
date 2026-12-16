package com.turkmenksiy.app.game

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "turkmenksiy_progress")

class ProgressStore(private val context: Context) {

    private fun keyFor(paintingId: String) = stringPreferencesKey("progress_$paintingId")

    suspend fun load(paintingId: String): Set<Int> {
        val raw = context.dataStore.data.map { it[keyFor(paintingId)] }.first() ?: return emptySet()
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toIntOrNull() }.toSet()
    }

    suspend fun save(paintingId: String, coloredRegions: Set<Int>) {
        context.dataStore.edit { prefs ->
            prefs[keyFor(paintingId)] = coloredRegions.joinToString(",")
        }
    }

    suspend fun clear(paintingId: String) {
        context.dataStore.edit { it.remove(keyFor(paintingId)) }
    }
}
