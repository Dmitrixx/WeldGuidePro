package com.weldguide.pro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

private val Context.calcHistoryDataStore: DataStore<Preferences> by preferencesDataStore("calc_history")

class CalcHistoryRepository(private val context: Context) {

    private val HISTORY_KEY = stringPreferencesKey("history_entries")

    val historyFlow: Flow<List<SmartGuide.CalcEntry>> = context.calcHistoryDataStore.data.map { prefs ->
        val raw = prefs[HISTORY_KEY] ?: ""
        if (raw.isBlank()) emptyList()
        else raw.split("||").mapNotNull { line ->
            val parts = line.split("|")
            if (parts.size >= 6) {
                try {
                    SmartGuide.CalcEntry(
                        timestamp = LocalDateTime.parse(parts[0]),
                        materialId = parts[1],
                        thickness = parts[2].toDouble(),
                        process = parts[3],
                        hi = parts[4].toDouble(),
                        risk = parts[5].toInt(),
                        note = parts.getOrElse(6) { "" }
                    )
                } catch (_: Exception) { null }
            } else null
        }.take(30)
    }

    suspend fun addEntry(entry: SmartGuide.CalcEntry) {
        context.calcHistoryDataStore.edit { prefs ->
            val current = prefs[HISTORY_KEY] ?: ""
            val line = "${entry.timestamp}|${entry.materialId}|${entry.thickness}|${entry.process}|${entry.hi}|${entry.risk}|${entry.note}"
            val updated = if (current.isBlank()) line else "$line||$current"
            prefs[HISTORY_KEY] = updated.split("||").take(30).joinToString("||")
        }
    }

    suspend fun clear() {
        context.calcHistoryDataStore.edit { it.remove(HISTORY_KEY) }
    }
}
