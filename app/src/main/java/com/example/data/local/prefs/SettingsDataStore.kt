package com.example.data.local.prefs

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Singleton

private val Context.lichVietDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "lich_viet_settings"
)

@Singleton
class SettingsDataStore @Inject constructor(
    @ApplicationContext private val context: Context,
    private val json: Json
) {
    private val settingsKey = stringPreferencesKey("app_settings_json")

    val settingsFlow: Flow<ThemeAndAppSettings> = context.lichVietDataStore.data
        .map { prefs ->
            val raw = prefs[settingsKey]
            if (raw.isNullOrBlank()) {
                ThemeAndAppSettings()
            } else {
                runCatching { json.decodeFromString<ThemeAndAppSettings>(raw) }
                    .getOrDefault(ThemeAndAppSettings())
            }
        }
        .catch { emit(ThemeAndAppSettings()) }

    suspend fun update(transform: (ThemeAndAppSettings) -> ThemeAndAppSettings) {
        context.lichVietDataStore.edit { prefs ->
            val current = prefs[settingsKey]?.let {
                runCatching { json.decodeFromString<ThemeAndAppSettings>(it) }.getOrNull()
            } ?: ThemeAndAppSettings()
            val updated = transform(current)
            prefs[settingsKey] = json.encodeToString(updated)
        }
    }

    suspend fun applyPreset(preset: ThemePresetId) {
        update { current ->
            current.copy(
                presetId = preset,
                themeMode = preset.themeMode,
                accentColorHex = preset.accentHex,
                secondaryAccentHex = preset.secondaryAccentHex,
                glassBlurPercent = preset.glassBlurPercent,
                glassOpacityPercent = preset.glassOpacityPercent,
                useSeasonalBackground = false,
                useDynamicColor = false
            )
        }
    }

    fun exportSettingsJson(settings: ThemeAndAppSettings): String =
        json.encodeToString(settings)

    suspend fun importSettingsJson(rawJson: String): Boolean {
        val decoded = runCatching { json.decodeFromString<ThemeAndAppSettings>(rawJson) }.getOrNull()
            ?: return false
        update { decoded }
        return true
    }
}
