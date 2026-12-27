package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.DarkThemePreset
import com.example.ui.theme.LightThemePreset
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.ThemeSelectionMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "salat_theme_prefs")

class ThemePreferencesRepository(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val MODE = stringPreferencesKey("theme_mode")
        val LIGHT_PRESET = stringPreferencesKey("light_preset")
        val DARK_PRESET = stringPreferencesKey("dark_preset")
        val CUSTOM_DARK_BASE = booleanPreferencesKey("custom_dark_base")
        val CUSTOM_PRIMARY = longPreferencesKey("custom_primary")
        val CUSTOM_ACCENT = longPreferencesKey("custom_accent")
        val CUSTOM_BG = longPreferencesKey("custom_bg")
        val CUSTOM_CARD = longPreferencesKey("custom_card")
        val CUSTOM_TEXT = longPreferencesKey("custom_text")
    }

    val themePreferences: Flow<ThemePreferences> = dataStore.data
        .catch { ex ->
            if (ex is IOException) emit(emptyPreferences()) else throw ex
        }
        .map { prefs ->
            val mode = ThemeSelectionMode.fromName(prefs[Keys.MODE])
            val lightPreset = LightThemePreset.fromName(prefs[Keys.LIGHT_PRESET])
            val darkPreset = DarkThemePreset.fromName(prefs[Keys.DARK_PRESET])
            val isDarkBase = prefs[Keys.CUSTOM_DARK_BASE] ?: false
            val defaultCustom = if (isDarkBase) CustomThemeConfig.DEFAULT_DARK else CustomThemeConfig.DEFAULT_LIGHT
            val custom = CustomThemeConfig(
                isDarkBase = isDarkBase,
                primaryHex = prefs[Keys.CUSTOM_PRIMARY] ?: defaultCustom.primaryHex,
                accentHex = prefs[Keys.CUSTOM_ACCENT] ?: defaultCustom.accentHex,
                backgroundHex = prefs[Keys.CUSTOM_BG] ?: defaultCustom.backgroundHex,
                cardHex = prefs[Keys.CUSTOM_CARD] ?: defaultCustom.cardHex,
                textHex = prefs[Keys.CUSTOM_TEXT] ?: defaultCustom.textHex,
            )
            ThemePreferences(
                mode = mode,
                lightPreset = lightPreset,
                darkPreset = darkPreset,
                customTheme = custom,
            )
        }

    suspend fun saveMode(mode: ThemeSelectionMode) {
        dataStore.edit { it[Keys.MODE] = mode.name }
    }

    suspend fun saveLightPreset(preset: LightThemePreset) {
        dataStore.edit { it[Keys.LIGHT_PRESET] = preset.name }
    }

    suspend fun saveDarkPreset(preset: DarkThemePreset) {
        dataStore.edit { it[Keys.DARK_PRESET] = preset.name }
    }

    suspend fun saveCustomTheme(config: CustomThemeConfig) {
        dataStore.edit { prefs ->
            prefs[Keys.MODE] = ThemeSelectionMode.CUSTOM.name
            prefs[Keys.CUSTOM_DARK_BASE] = config.isDarkBase
            prefs[Keys.CUSTOM_PRIMARY] = config.primaryHex
            prefs[Keys.CUSTOM_ACCENT] = config.accentHex
            prefs[Keys.CUSTOM_BG] = config.backgroundHex
            prefs[Keys.CUSTOM_CARD] = config.cardHex
            prefs[Keys.CUSTOM_TEXT] = config.textHex
        }
    }

    suspend fun resetCustomTheme(isDarkBase: Boolean) {
        val defaults = if (isDarkBase) CustomThemeConfig.DEFAULT_DARK else CustomThemeConfig.DEFAULT_LIGHT
        dataStore.edit { prefs ->
            prefs[Keys.CUSTOM_DARK_BASE] = defaults.isDarkBase
            prefs[Keys.CUSTOM_PRIMARY] = defaults.primaryHex
            prefs[Keys.CUSTOM_ACCENT] = defaults.accentHex
            prefs[Keys.CUSTOM_BG] = defaults.backgroundHex
            prefs[Keys.CUSTOM_CARD] = defaults.cardHex
            prefs[Keys.CUSTOM_TEXT] = defaults.textHex
        }
    }
}
