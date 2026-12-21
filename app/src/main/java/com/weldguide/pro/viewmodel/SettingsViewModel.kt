package com.weldguide.pro.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.weldguide.pro.data.AppSettings
import com.weldguide.pro.data.SettingsRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(private val repo: SettingsRepository) : ViewModel() {
    val settings: StateFlow<AppSettings> = repo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    fun setLargeText(v: Boolean) = viewModelScope.launch { repo.setLargeText(v) }
    fun setHighContrast(v: Boolean) = viewModelScope.launch { repo.setHighContrast(v) }
    fun setShowCaptions(v: Boolean) = viewModelScope.launch { repo.setShowCaptions(v) }
    fun setGloveMode(v: Boolean) = viewModelScope.launch { repo.setGloveMode(v) }
    fun setOrientationMode(v: String) = viewModelScope.launch { repo.setOrientationMode(v) }
    fun acceptDisclaimer() = viewModelScope.launch { repo.setDisclaimerAccepted(true) }
}

class SettingsViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return SettingsViewModel(SettingsRepository(context)) as T
    }
}
