package com.example

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import com.example.data.preferences.ThemePreferencesRepository
import com.example.ui.theme.ContrastUtils
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.DarkThemePreset
import com.example.ui.theme.LightThemePreset
import com.example.ui.theme.ThemeSelectionMode
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ThemePreferencesTest {

    private fun withTempRepository(block: suspend (ThemePreferencesRepository) -> Unit) = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempFile = File.createTempFile("salat_theme_test_", ".preferences_pb", context.cacheDir)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        try {
            val dataStore = PreferenceDataStoreFactory.create(
                scope = scope,
                produceFile = { tempFile },
            )
            val repo = ThemePreferencesRepository(dataStore)
            block(repo)
        } finally {
            scope.cancel()
            tempFile.delete()
        }
    }

    @Test
    fun defaultPreferences_followSystemEmeraldAndNightGreen() = withTempRepository { repo ->
        val prefs = repo.themePreferences.first()
        assertEquals(ThemeSelectionMode.FOLLOW_SYSTEM, prefs.mode)
        assertEquals(LightThemePreset.EMERALD, prefs.lightPreset)
        assertEquals(DarkThemePreset.NIGHT_GREEN, prefs.darkPreset)
        assertEquals(CustomThemeConfig.DEFAULT_LIGHT, prefs.customTheme)
    }

    @Test
    fun saveModeAndPresets_persistAccurately() = withTempRepository { repo ->
        repo.saveMode(ThemeSelectionMode.DARK)
        repo.saveLightPreset(LightThemePreset.SAND)
        repo.saveDarkPreset(DarkThemePreset.AMOLED_BLACK)

        val prefs = repo.themePreferences.first()
        assertEquals(ThemeSelectionMode.DARK, prefs.mode)
        assertEquals(LightThemePreset.SAND, prefs.lightPreset)
        assertEquals(DarkThemePreset.AMOLED_BLACK, prefs.darkPreset)
    }

    @Test
    fun saveCustomTheme_switchesToCustomModeAndStoresAllHexValues() = withTempRepository { repo ->
        val custom = CustomThemeConfig(
            isDarkBase = true,
            primaryHex = 0xFF4CA986,
            accentHex = 0xFFE6BE65,
            backgroundHex = 0xFF101816,
            cardHex = 0xFF182421,
            textHex = 0xFFF2EFE6,
        )
        repo.saveCustomTheme(custom)

        val prefs = repo.themePreferences.first()
        assertEquals(ThemeSelectionMode.CUSTOM, prefs.mode)
        assertEquals(custom, prefs.customTheme)

        // Reset back to light base defaults
        repo.resetCustomTheme(isDarkBase = false)
        val afterReset = repo.themePreferences.first()
        assertEquals(CustomThemeConfig.DEFAULT_LIGHT, afterReset.customTheme)
    }

    @Test
    fun contrastUtils_detectsLowContrastAndSuggestsReadableInk() {
        val white = 0xFFFFFFFF.toInt()
        val paleGray = 0xFFE0E0E0.toInt()
        val black = 0xFF000000.toInt()

        assertTrue(ContrastUtils.isLowContrast(paleGray, white))
        assertFalse(ContrastUtils.isLowContrast(black, white))
        assertEquals(21.0, ContrastUtils.contrastRatio(black, white), 0.1)

        val suggestedOnWhite = ContrastUtils.suggestReadableTextHex(white)
        assertFalse(ContrastUtils.isLowContrast(suggestedOnWhite.toInt(), white))

        val suggestedOnBlack = ContrastUtils.suggestReadableTextHex(black)
        assertFalse(ContrastUtils.isLowContrast(suggestedOnBlack.toInt(), black))
    }

    @Test
    fun contrastUtils_parseAndFormatHex() {
        assertEquals(0xFF134E3A, ContrastUtils.parseHexColor("#134e3a"))
        assertEquals(0xFF134E3A, ContrastUtils.parseHexColor("134E3A"))
        assertNull(ContrastUtils.parseHexColor("#123"))
        assertNull(ContrastUtils.parseHexColor("ZZZZZZ"))
        assertNotNull(ContrastUtils.parseHexColor("000000"))
        assertEquals("#134E3A", ContrastUtils.formatHex(0xFF134E3A))
    }
}
