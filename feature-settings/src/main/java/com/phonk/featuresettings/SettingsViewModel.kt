package com.phonk.featuresettings

import android.app.Application
import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

private val Context.dataStore by preferencesDataStore(name = "settings")

data class SettingsState(
    val highQualityPreview: Boolean = true
)

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state.asStateFlow()

    private val dataStore = getApplication<Application>().dataStore
    private val highQualityKey = booleanPreferencesKey("high_quality_preview")

    init {
        viewModelScope.launch {
            val prefs = dataStore.data.first()
            _state.value = _state.value.copy(
                highQualityPreview = prefs[highQualityKey] ?: true
            )
        }
    }

    fun setHighQualityPreview(enabled: Boolean) {
        viewModelScope.launch {
            dataStore.edit { it[highQualityKey] = enabled }
            _state.value = _state.value.copy(highQualityPreview = enabled)
        }
    }
}
