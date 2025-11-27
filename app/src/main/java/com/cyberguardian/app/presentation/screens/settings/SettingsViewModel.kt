package com.cyberguardian.app.presentation.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.cyberguardian.app.domain.repository.PreferencesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    val sensitivityLevel = preferencesRepository.sensitivityLevel
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.5f)

    val isGuardianModeEnabled = preferencesRepository.isGuardianModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val guardianEmail = preferencesRepository.guardianEmail
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val isCloudEnhancementEnabled = preferencesRepository.isCloudEnhancementEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isOfflineModeOnly = preferencesRepository.isOfflineModeOnly
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    fun updateSensitivity(level: Float) {
        viewModelScope.launch {
            preferencesRepository.setSensitivityLevel(level)
        }
    }

    fun toggleGuardianMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setGuardianMode(enabled)
        }
    }

    fun updateGuardianEmail(email: String) {
        viewModelScope.launch {
            preferencesRepository.setGuardianEmail(email)
        }
    }

    fun toggleCloudEnhancement(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setCloudEnhancement(enabled)
        }
    }

    fun toggleOfflineMode(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setOfflineModeOnly(enabled)
        }
    }
}
