package com.englishquest.core.database

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.parentSettingsDataStore by preferencesDataStore(name = "english_quest_parent_settings")

/**
 * Parent-controlled configuration stored locally in DataStore.
 * STRICT SECURITY RULE: NEVER stores any Gemini API key or secret on the Android device.
 */
data class ParentSettings(
    val onboarded: Boolean = false,
    val parentPin: String = "1234",
    val cloudAiTutorEnabled: Boolean = false,
    val gatewayBaseUrl: String = "http://10.0.2.2:8080",
    val explicitMicEnabled: Boolean = true,
    val dailyGoalMinutes: Int = 10,
)

class ParentSettingsStore(private val context: Context) {

    private object Keys {
        val ONBOARDED = booleanPreferencesKey("onboarded")
        val PARENT_PIN = stringPreferencesKey("parent_pin")
        val CLOUD_AI_ENABLED = booleanPreferencesKey("cloud_ai_enabled")
        val GATEWAY_BASE_URL = stringPreferencesKey("gateway_base_url")
        val EXPLICIT_MIC_ENABLED = booleanPreferencesKey("explicit_mic_enabled")
        val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
    }

    val settings: Flow<ParentSettings> = context.parentSettingsDataStore.data.map { prefs ->
        ParentSettings(
            onboarded = prefs[Keys.ONBOARDED] ?: false,
            parentPin = prefs[Keys.PARENT_PIN] ?: "1234",
            cloudAiTutorEnabled = prefs[Keys.CLOUD_AI_ENABLED] ?: false,
            gatewayBaseUrl = prefs[Keys.GATEWAY_BASE_URL] ?: "http://10.0.2.2:8080",
            explicitMicEnabled = prefs[Keys.EXPLICIT_MIC_ENABLED] ?: true,
            dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 10,
        )
    }

    suspend fun markOnboarded() {
        context.parentSettingsDataStore.edit { it[Keys.ONBOARDED] = true }
    }

    suspend fun updateCloudAiEnabled(enabled: Boolean) {
        context.parentSettingsDataStore.edit { it[Keys.CLOUD_AI_ENABLED] = enabled }
    }

    suspend fun updateGatewayUrl(url: String) {
        val clean = url.trim().removeSuffix("/")
        if (clean.startsWith("https://") || clean.startsWith("http://10.0.2.2") || clean.startsWith("http://127.0.0.1")) {
            context.parentSettingsDataStore.edit { it[Keys.GATEWAY_BASE_URL] = clean }
        }
    }

    suspend fun updateExplicitMicEnabled(enabled: Boolean) {
        context.parentSettingsDataStore.edit { it[Keys.EXPLICIT_MIC_ENABLED] = enabled }
    }

    suspend fun updateDailyGoalMinutes(minutes: Int) {
        context.parentSettingsDataStore.edit { it[Keys.DAILY_GOAL_MINUTES] = minutes.coerceIn(3, 45) }
    }
}
