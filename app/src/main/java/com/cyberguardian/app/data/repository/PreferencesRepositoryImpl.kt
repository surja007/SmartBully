package com.cyberguardian.app.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.cyberguardian.app.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {

    private object Keys {
        val SERVICE_ENABLED = booleanPreferencesKey("service_enabled")
        val SENSITIVITY_LEVEL = floatPreferencesKey("sensitivity_level")
        val GUARDIAN_MODE = booleanPreferencesKey("guardian_mode")
        val GUARDIAN_EMAIL = stringPreferencesKey("guardian_email")
        val CLOUD_ENHANCEMENT = booleanPreferencesKey("cloud_enhancement")
        val OFFLINE_MODE_ONLY = booleanPreferencesKey("offline_mode_only")
    }

    override val isServiceEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.SERVICE_ENABLED] ?: false }

    override val sensitivityLevel: Flow<Float> = context.dataStore.data
        .map { it[Keys.SENSITIVITY_LEVEL] ?: 0.5f }

    override val isGuardianModeEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.GUARDIAN_MODE] ?: false }

    override val guardianEmail: Flow<String> = context.dataStore.data
        .map { it[Keys.GUARDIAN_EMAIL] ?: "" }

    override val isCloudEnhancementEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.CLOUD_ENHANCEMENT] ?: false }

    override val isOfflineModeOnly: Flow<Boolean> = context.dataStore.data
        .map { it[Keys.OFFLINE_MODE_ONLY] ?: true }

    override suspend fun setServiceEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SERVICE_ENABLED] = enabled }
    }

    override suspend fun setSensitivityLevel(level: Float) {
        context.dataStore.edit { it[Keys.SENSITIVITY_LEVEL] = level }
    }

    override suspend fun setGuardianMode(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GUARDIAN_MODE] = enabled }
    }

    override suspend fun setGuardianEmail(email: String) {
        context.dataStore.edit { it[Keys.GUARDIAN_EMAIL] = email }
    }

    override suspend fun setCloudEnhancement(enabled: Boolean) {
        context.dataStore.edit { it[Keys.CLOUD_ENHANCEMENT] = enabled }
    }

    override suspend fun setOfflineModeOnly(enabled: Boolean) {
        context.dataStore.edit { it[Keys.OFFLINE_MODE_ONLY] = enabled }
    }
}
