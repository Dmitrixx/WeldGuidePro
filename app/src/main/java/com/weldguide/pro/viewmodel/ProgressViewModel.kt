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

    val favoriteIds: StateFlow<Set<String>> = repo.favoriteIds
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    fun toggleFavorite(id: String) = viewModelScope.launch { repo.toggleFavorite(id) }

    fun progressFlow(id: String) = repo.progressFlow(id)
    fun saveStep(id: String, step: Int) = viewModelScope.launch { repo.saveStep(id, step) }
    fun toggleCheck(id: String, key: String, checked: Boolean) =
        viewModelScope.launch { repo.toggleCheck(id, key, checked) }
    fun setCompleted(id: String, completed: Boolean) =
        viewModelScope.launch { repo.setCompleted(id, completed) }
    fun resetAll() = viewModelScope.launch { repo.resetAll() }
}

class ProgressViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return ProgressViewModel(ProgressRepository(context)) as T
    }
}
