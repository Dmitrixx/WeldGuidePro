package com.weldguide.pro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId

private val Context.progressDataStore: DataStore<Preferences> by preferencesDataStore("progress")

data class ProcedureProgress(
    val lastStep: Int = 0,
    val checkedItems: Set<String> = emptySet(),
    val completed: Boolean = false
)

class ProgressRepository(private val context: Context) {

    private object Keys {
        val LAST_OPENED = stringPreferencesKey("last_opened_id")
        val BOOKMARKS = stringSetPreferencesKey("bookmarks")
        val LAST_QUIZ_SCORE = intPreferencesKey("last_quiz_score")
        val LAST_QUIZ_TOTAL = intPreferencesKey("last_quiz_total")
        val WEAK_CATEGORIES = stringSetPreferencesKey("weak_categories")
        val STREAK = intPreferencesKey("streak_days")
        val LAST_ACTIVITY_DATE = longPreferencesKey("last_activity_epoch_day")
        val QUIZ_HISTORY = stringPreferencesKey("quiz_history") // serialized "score/total;score/total"
        val EASE_FACTORS = stringPreferencesKey("ease_factors") // "id:2.5;id:2.3"
    }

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

    val allSteps: Flow<Map<String, Int>> = context.progressDataStore.data.map { prefs ->
        prefs.asMap().entries
            .filter { it.key.name.startsWith("step_") && (it.value as? Int ?: 0) > 0 }
            .associate { it.key.name.removePrefix("step_") to (it.value as Int) }
    }

    val lastOpenedId: Flow<String?> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.LAST_OPENED]
    }

    val bookmarks: Flow<Set<String>> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.BOOKMARKS] ?: emptySet()
    }

    val lastQuizScore: Flow<Int> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.LAST_QUIZ_SCORE] ?: 0
    }

    val lastQuizTotal: Flow<Int> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.LAST_QUIZ_TOTAL] ?: 0
    }

    val weakCategories: Flow<Set<String>> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.WEAK_CATEGORIES] ?: emptySet()
    }

    val streakDays: Flow<Int> = context.progressDataStore.data.map { prefs ->
        prefs[Keys.STREAK] ?: 0
    }

    val lastReviewed: Flow<Map<String, Long>> = context.progressDataStore.data.map { prefs ->
        prefs.asMap().entries
            .filter { it.key.name.startsWith("reviewed_") }
            .associate { it.key.name.removePrefix("reviewed_") to (it.value as? Long ?: 0L) }
    }

    val easeFactors: Flow<Map<String, Double>> = context.progressDataStore.data.map { prefs ->
        val raw = prefs[Keys.EASE_FACTORS] ?: ""
        if (raw.isBlank()) emptyMap()
        else raw.split(";").mapNotNull {
            val parts = it.split(":")
            if (parts.size == 2) parts[0] to (parts[1].toDoubleOrNull() ?: 2.5) else null
        }.toMap()
    }

    val quizHistory: Flow<List<Pair<Int, Int>>> = context.progressDataStore.data.map { prefs ->
        val raw = prefs[Keys.QUIZ_HISTORY] ?: ""
        if (raw.isBlank()) emptyList()
        else raw.split(";").mapNotNull {
            val parts = it.split("/")
            if (parts.size == 2) {
                val s = parts[0].toIntOrNull()
                val t = parts[1].toIntOrNull()
                if (s != null && t != null) s to t else null
            } else null
        }.takeLast(10)
    }

    suspend fun saveStep(procedureId: String, step: Int) {
        context.progressDataStore.edit {
            it[intPreferencesKey("step_$procedureId")] = step
        }
        recordActivity()
    }

    suspend fun setLastOpened(procedureId: String) {
        context.progressDataStore.edit {
            it[Keys.LAST_OPENED] = procedureId
        }
        recordReview(procedureId)
        recordActivity()
    }

    suspend fun recordReview(procedureId: String) {
        val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
        context.progressDataStore.edit {
            it[longPreferencesKey("reviewed_$procedureId")] = today
        }
    }

    private suspend fun recordActivity() {
        context.progressDataStore.edit { prefs ->
            val today = LocalDate.now(ZoneId.systemDefault()).toEpochDay()
            val last = prefs[Keys.LAST_ACTIVITY_DATE] ?: 0L
            val currentStreak = prefs[Keys.STREAK] ?: 0
            when {
                last == today -> {}
                last == today - 1 -> prefs[Keys.STREAK] = currentStreak + 1
                else -> prefs[Keys.STREAK] = 1
            }
            prefs[Keys.LAST_ACTIVITY_DATE] = today
        }
    }

    suspend fun toggleBookmark(procedureId: String) {
        context.progressDataStore.edit { prefs ->
            val current = prefs[Keys.BOOKMARKS]?.toMutableSet() ?: mutableSetOf()
            if (procedureId in current) current.remove(procedureId) else current.add(procedureId)
            prefs[Keys.BOOKMARKS] = current
        }
    }

    suspend fun toggleCheck(procedureId: String, checkKey: String, checked: Boolean) {
        val key = stringSetPreferencesKey("checks_$procedureId")
        context.progressDataStore.edit { prefs ->
            val current = prefs[key]?.toMutableSet() ?: mutableSetOf()
            if (checked) current.add(checkKey) else current.remove(checkKey)
            prefs[key] = current
        }
        recordActivity()
    }

    suspend fun setCompleted(procedureId: String, completed: Boolean) {
        context.progressDataStore.edit {
            it[intPreferencesKey("done_$procedureId")] = if (completed) 1 else 0
        }
        if (completed) recordReview(procedureId)
        recordActivity()
    }

    suspend fun saveQuizResult(score: Int, total: Int, weakCats: Set<String>) {
        context.progressDataStore.edit { prefs ->
            prefs[Keys.LAST_QUIZ_SCORE] = score
            prefs[Keys.LAST_QUIZ_TOTAL] = total
            prefs[Keys.WEAK_CATEGORIES] = weakCats
            val hist = prefs[Keys.QUIZ_HISTORY] ?: ""
            val newHist = if (hist.isBlank()) "$score/$total" else "$hist;$score/$total"
            prefs[Keys.QUIZ_HISTORY] = newHist.split(";").takeLast(15).joinToString(";")
        }
        recordActivity()
    }

    suspend fun updateEase(procedureId: String, quality: Int) {
        context.progressDataStore.edit { prefs ->
            val raw = prefs[Keys.EASE_FACTORS] ?: ""
            val map = if (raw.isBlank()) mutableMapOf() else raw.split(";").mapNotNull {
                val p = it.split(":")
                if (p.size == 2) p[0] to (p[1].toDoubleOrNull() ?: 2.5) else null
            }.toMap().toMutableMap()
            val current = map[procedureId] ?: 2.5
            val (newEase, _) = SmartGuide.updateSm2(quality, current, 1)
            map[procedureId] = newEase
            prefs[Keys.EASE_FACTORS] = map.entries.joinToString(";") { "${it.key}:${"%.2f".format(it.value)}" }
        }
    }

    suspend fun resetAll() {
        context.progressDataStore.edit { it.clear() }
    }

    suspend fun resetProcedure(procedureId: String) {
        context.progressDataStore.edit {
            it.remove(intPreferencesKey("step_$procedureId"))
            it.remove(stringSetPreferencesKey("checks_$procedureId"))
            it.remove(intPreferencesKey("done_$procedureId"))
            it.remove(longPreferencesKey("reviewed_$procedureId"))
        }
    }
}
