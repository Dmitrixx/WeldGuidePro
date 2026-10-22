package com.weldguide.pro.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore("settings")

data class AppSettings(
    val largeText: Boolean = false,
    val highContrast: Boolean = false,
    val showCaptions: Boolean = true,
    val gloveMode: Boolean = false,
    val confirmSteps: Boolean = true,
    val disclaimerAccepted: Boolean = false
)

class SettingsRepository(private val context: Context) {
    private object Keys {
        val LARGE_TEXT = booleanPreferencesKey("large_text")
        val HIGH_CONTRAST = booleanPreferencesKey("high_contrast")
        val SHOW_CAPTIONS = booleanPreferencesKey("show_captions")
        val GLOVE_MODE = booleanPreferencesKey("glove_mode")
        val CONFIRM_STEPS = booleanPreferencesKey("confirm_steps")
        val DISCLAIMER = booleanPreferencesKey("disclaimer_accepted")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            largeText = prefs[Keys.LARGE_TEXT] ?: false,
            highContrast = prefs[Keys.HIGH_CONTRAST] ?: false,
            showCaptions = prefs[Keys.SHOW_CAPTIONS] ?: true,
            gloveMode = prefs[Keys.GLOVE_MODE] ?: false,
            confirmSteps = prefs[Keys.CONFIRM_STEPS] ?: true,
            disclaimerAccepted = prefs[Keys.DISCLAIMER] ?: false
        )
    }

    suspend fun setLargeText(v: Boolean) = context.settingsDataStore.edit { it[Keys.LARGE_TEXT] = v }
    suspend fun setHighContrast(v: Boolean) = context.settingsDataStore.edit { it[Keys.HIGH_CONTRAST] = v }
    suspend fun setShowCaptions(v: Boolean) = context.settingsDataStore.edit { it[Keys.SHOW_CAPTIONS] = v }
    suspend fun setGloveMode(v: Boolean) = context.settingsDataStore.edit { it[Keys.GLOVE_MODE] = v }
    suspend fun setConfirmSteps(v: Boolean) = context.settingsDataStore.edit { it[Keys.CONFIRM_STEPS] = v }
    suspend fun setDisclaimerAccepted(v: Boolean) = context.settingsDataStore.edit { it[Keys.DISCLAIMER] = v }
}
