package com.weldguide.pro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore("progress")

data class ProcedureProgress(
    val lastStep: Int = 0,
    val checkedItems: Set<String> = emptySet(),
    val completed: Boolean = false
)

class ProgressRepository(private val context: Context) {

    fun progressFlow(procedureId: String): Flow<ProcedureProgress> {
        val stepKey = intPreferencesKey("step_$procedureId")
        val checksKey = stringSetPreferencesKey("checks_$procedureId")
        val doneKey = intPreferencesKey("done_$procedureId")
        return context.progressDataStore.data.map { prefs ->
            ProcedureProgress(
                lastStep = prefs[stepKey] ?: 0,
                checkedItems = prefs[checksKey] ?: emptySet(),
                completed = (prefs[doneKey] ?: 0) == 1
            )
        }
    }

    val allCompletedIds: Flow<Set<String>> = context.progressDataStore.data.map { prefs ->
        prefs.asMap().keys
            .filter { it.name.startsWith("done_") && prefs[it] == 1 }
            .map { it.name.removePrefix("done_") }
            .toSet()
    }

    private val favoriteIdsKey = stringSetPreferencesKey("favorite_procedure_ids")

    /** Favorites are kept on this device and are available offline. */
    val favoriteIds: Flow<Set<String>> = context.progressDataStore.data.map { prefs ->
        prefs[favoriteIdsKey] ?: emptySet()
    }

    suspend fun toggleFavorite(procedureId: String) {
        context.progressDataStore.edit { prefs ->
            val favorites = prefs[favoriteIdsKey]?.toMutableSet() ?: mutableSetOf()
            if (!favorites.add(procedureId)) favorites.remove(procedureId)
            prefs[favoriteIdsKey] = favorites
        }
    }

    suspend fun saveStep(procedureId: String, step: Int) {
        context.progressDataStore.edit {
            it[intPreferencesKey("step_$procedureId")] = step
        }
    }

    suspend fun toggleCheck(procedureId: String, checkKey: String, checked: Boolean) {
        val key = stringSetPreferencesKey("checks_$procedureId")
        context.progressDataStore.edit { prefs ->
            val current = prefs[key]?.toMutableSet() ?: mutableSetOf()
            if (checked) current.add(checkKey) else current.remove(checkKey)
            prefs[key] = current
        }
    }

    suspend fun setCompleted(procedureId: String, completed: Boolean) {
        context.progressDataStore.edit {
            it[intPreferencesKey("done_$procedureId")] = if (completed) 1 else 0
        }
    }

    suspend fun resetAll() {
        context.progressDataStore.edit { prefs ->
            val favorites = prefs[favoriteIdsKey]
            prefs.clear()
            if (!favorites.isNullOrEmpty()) prefs[favoriteIdsKey] = favorites
        }
    }

    suspend fun resetProcedure(procedureId: String) {
        context.progressDataStore.edit {
            it.remove(intPreferencesKey("step_$procedureId"))
            it.remove(stringSetPreferencesKey("checks_$procedureId"))
            it.remove(intPreferencesKey("done_$procedureId"))
        }
    }
}
