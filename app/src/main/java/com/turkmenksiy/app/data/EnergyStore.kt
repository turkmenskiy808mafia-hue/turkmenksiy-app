package com.turkmenksiy.app.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val Context.energyDataStore by preferencesDataStore(name = "turkmenksiy_energy")

class EnergyStore(private val context: Context) {

    private val keyFill = intPreferencesKey("fill_count")
    private val keyHint = intPreferencesKey("hint_count")
    private val keyLastDate = stringPreferencesKey("last_date")

    private fun today(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    suspend fun loadOrRefresh(): Pair<Int, Int> {
        val prefs = context.energyDataStore.data.first()
        val fill = prefs[keyFill] ?: 100
        val hint = prefs[keyHint] ?: 100
        val last = prefs[keyLastDate] ?: ""
        val now = today()

        if (last != now) {
            val newFill = fill + 25
            val newHint = hint + 25
            context.energyDataStore.edit { p ->
                p[keyFill] = newFill
                p[keyHint] = newHint
                p[keyLastDate] = now
            }
            return newFill to newHint
        }
        return fill to hint
    }

    suspend fun spendFill(): Boolean {
        val prefs = context.energyDataStore.data.first()
        val fill = prefs[keyFill] ?: 0
        if (fill <= 0) return false
        context.energyDataStore.edit { it[keyFill] = fill - 1 }
        return true
    }

    suspend fun spendHint(): Boolean {
        val prefs = context.energyDataStore.data.first()
        val hint = prefs[keyHint] ?: 0
        if (hint <= 0) return false
        context.energyDataStore.edit { it[keyHint] = hint - 1 }
        return true
    }
}
