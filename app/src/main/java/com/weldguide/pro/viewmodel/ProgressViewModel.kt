package com.weldguide.pro.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.weldguide.pro.data.ProgressRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProgressViewModel(private val repo: ProgressRepository) : ViewModel() {
    val completedIds: StateFlow<Set<String>> = repo.allCompletedIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val allSteps: StateFlow<Map<String, Int>> = repo.allSteps
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val lastOpenedId: StateFlow<String?> = repo.lastOpenedId
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val bookmarks: StateFlow<Set<String>> = repo.bookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val lastQuizScore: StateFlow<Int> = repo.lastQuizScore
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val lastQuizTotal: StateFlow<Int> = repo.lastQuizTotal
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val weakCategories: StateFlow<Set<String>> = repo.weakCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    val streakDays: StateFlow<Int> = repo.streakDays
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val lastReviewed: StateFlow<Map<String, Long>> = repo.lastReviewed
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val easeFactors: StateFlow<Map<String, Double>> = repo.easeFactors
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    val quizHistory: StateFlow<List<Pair<Int, Int>>> = repo.quizHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun progressFlow(procedureId: String) = repo.progressFlow(procedureId)

    fun saveStep(procedureId: String, step: Int) = viewModelScope.launch {
        repo.saveStep(procedureId, step)
        repo.setLastOpened(procedureId)
    }

    fun markOpened(procedureId: String) = viewModelScope.launch {
        repo.setLastOpened(procedureId)
    }

    fun recordReview(procedureId: String) = viewModelScope.launch {
        repo.recordReview(procedureId)
    }

    fun toggleBookmark(procedureId: String) = viewModelScope.launch {
        repo.toggleBookmark(procedureId)
    }

    fun toggleCheck(procedureId: String, checkKey: String, checked: Boolean) =
        viewModelScope.launch { repo.toggleCheck(procedureId, checkKey, checked) }

    fun setCompleted(procedureId: String, completed: Boolean) =
        viewModelScope.launch { repo.setCompleted(procedureId, completed) }

    fun saveQuizResult(score: Int, total: Int, weakCats: Set<String>) = viewModelScope.launch {
        repo.saveQuizResult(score, total, weakCats)
    }

    fun updateEase(procedureId: String, quality: Int) = viewModelScope.launch {
        repo.updateEase(procedureId, quality)
    }

    fun resetAll() = viewModelScope.launch { repo.resetAll() }

    fun resetProcedure(procedureId: String) = viewModelScope.launch {
        repo.resetProcedure(procedureId)
    }
}

class ProgressViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProgressViewModel(ProgressRepository(context)) as T
    }
}
