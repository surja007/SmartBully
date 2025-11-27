package com.cyberguardian.app.domain.repository

import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val isServiceEnabled: Flow<Boolean>
    val sensitivityLevel: Flow<Float>
    val isGuardianModeEnabled: Flow<Boolean>
    val guardianEmail: Flow<String>
    val isCloudEnhancementEnabled: Flow<Boolean>
    val isOfflineModeOnly: Flow<Boolean>

    suspend fun setServiceEnabled(enabled: Boolean)
    suspend fun setSensitivityLevel(level: Float)
    suspend fun setGuardianMode(enabled: Boolean)
    suspend fun setGuardianEmail(email: String)
    suspend fun setCloudEnhancement(enabled: Boolean)
    suspend fun setOfflineModeOnly(enabled: Boolean)
}
