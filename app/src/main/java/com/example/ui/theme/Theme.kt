package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.unit.dp
import com.example.domain.WordCategory

private val EmeraldLightScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = WhitePure,
    primaryContainer = SageContainer,
    onPrimaryContainer = OnSageContainer,
    secondary = MutedSage,
    onSecondary = WhitePure,
    secondaryContainer = MistSageContainer,
    onSecondaryContainer = OnMistSage,
    tertiary = AntiqueGold,
    onTertiary = WhitePure,
    tertiaryContainer = GoldSoftContainer,
    onTertiaryContainer = OnGoldSoftContainer,
    background = IvoryBackground,
    onBackground = InkCharcoal,
    surface = ParchmentSurface,
    onSurface = InkCharcoal,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = InkMuted,
    surfaceContainer = ParchmentSurface,
    surfaceContainerLow = IvoryBackground,
    surfaceContainerHigh = SurfaceContainerHighLight,
    outline = HairlineLight,
    outlineVariant = HairlineLight,
    error = HardLight,
    onError = WhitePure,
    errorContainer = HardContainerLight,
    onErrorContainer = ErrorContainerOnLight,
)

private val SkyLightScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = WhitePure,
    primaryContainer = SkyPrimaryContainer,
    onPrimaryContainer = SkyOnPrimaryContainer,
    secondary = SkySecondary,
    onSecondary = WhitePure,
    secondaryContainer = SkySecondaryContainer,
    onSecondaryContainer = SkyOnPrimaryContainer,
    tertiary = SkyAccent,
    onTertiary = WhitePure,
    tertiaryContainer = SkyAccentContainer,
    onTertiaryContainer = SkyOnPrimaryContainer,
    background = SkyBackground,
    onBackground = SkyInk,
    surface = SkySurface,
    onSurface = SkyInk,
    surfaceVariant = SkySurfaceVariant,
    onSurfaceVariant = SkyInkMuted,
    surfaceContainer = SkySurface,
    surfaceContainerLow = SkyBackground,
    surfaceContainerHigh = SkySurfaceVariant,
    outline = SkyOutline,
    outlineVariant = SkyOutline,
    error = HardLight,
    onError = WhitePure,
    errorContainer = HardContainerLight,
    onErrorContainer = ErrorContainerOnLight,
)

private val SandLightScheme = lightColorScheme(
    primary = SandPrimary,
    onPrimary = WhitePure,
    primaryContainer = SandPrimaryContainer,
    onPrimaryContainer = SandOnPrimaryContainer,
    secondary = SandSecondary,
    onSecondary = WhitePure,
    secondaryContainer = SandSecondaryContainer,
    onSecondaryContainer = SandOnPrimaryContainer,
    tertiary = SandAccent,
    onTertiary = WhitePure,
    tertiaryContainer = SandAccentContainer,
    onTertiaryContainer = SandOnPrimaryContainer,
    background = SandBackground,
    onBackground = SandInk,
    surface = SandSurface,
    onSurface = SandInk,
    surfaceVariant = SandSurfaceVariant,
    onSurfaceVariant = SandInkMuted,
    surfaceContainer = SandSurface,
    surfaceContainerLow = SandBackground,
    surfaceContainerHigh = SandSurfaceVariant,
    outline = SandOutline,
    outlineVariant = SandOutline,
    error = HardLight,
    onError = WhitePure,
    errorContainer = HardContainerLight,
    onErrorContainer = ErrorContainerOnLight,
)

private val NightGreenDarkScheme = darkColorScheme(
    primary = SagePrimaryDark,
    onPrimary = OnSagePrimaryDark,
    primaryContainer = SageContainerDark,
    onPrimaryContainer = OnSageContainerDark,
    secondary = SagePrimaryDark,
    onSecondary = OnSagePrimaryDark,
    secondaryContainer = PineSurfaceElevated,
    onSecondaryContainer = ParchmentInkDark,
    tertiary = GoldAccentDark,
    onTertiary = OnGoldAccentDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = OnGoldContainerDark,
    background = PineBackground,
    onBackground = ParchmentInkDark,
    surface = PineSurface,
    onSurface = ParchmentInkDark,
    surfaceVariant = PineSurfaceVariant,
    onSurfaceVariant = ParchmentMutedDark,
    surfaceContainer = PineSurface,
    surfaceContainerLow = PineBackground,
    surfaceContainerHigh = PineSurfaceElevated,
    outline = HairlineDark,
    outlineVariant = HairlineDark,
    error = HardDark,
    onError = OnErrorDark,
    errorContainer = HardContainerDark,
    onErrorContainer = ErrorContainerOnDark,
)

private val MidnightBlueDarkScheme = darkColorScheme(
    primary = MidnightPrimary,
    onPrimary = MidnightOnPrimary,
    primaryContainer = MidnightPrimaryContainer,
    onPrimaryContainer = MidnightOnPrimaryContainer,
    secondary = MidnightPrimary,
    onSecondary = MidnightOnPrimary,
    secondaryContainer = MidnightSurfaceElevated,
    onSecondaryContainer = MidnightInk,
    tertiary = MidnightAccent,
    onTertiary = OnGoldAccentDark,
    tertiaryContainer = MidnightAccentContainer,
    onTertiaryContainer = OnGoldContainerDark,
    background = MidnightBg,
    onBackground = MidnightInk,
    surface = MidnightSurface,
    onSurface = MidnightInk,
    surfaceVariant = MidnightVariant,
    onSurfaceVariant = MidnightInkMuted,
    surfaceContainer = MidnightSurface,
    surfaceContainerLow = MidnightBg,
    surfaceContainerHigh = MidnightSurfaceElevated,
    outline = MidnightOutline,
    outlineVariant = MidnightOutline,
    error = HardDark,
    onError = OnErrorDark,
    errorContainer = HardContainerDark,
    onErrorContainer = ErrorContainerOnDark,
)

private val AmoledDarkScheme = darkColorScheme(
    primary = AmoledPrimary,
    onPrimary = OnSagePrimaryDark,
    primaryContainer = SageContainerDark,
    onPrimaryContainer = OnSageContainerDark,
    secondary = AmoledPrimary,
    onSecondary = OnSagePrimaryDark,
    secondaryContainer = AmoledElevated,
    onSecondaryContainer = AmoledInk,
    tertiary = AmoledAccent,
    onTertiary = OnGoldAccentDark,
    tertiaryContainer = GoldContainerDark,
    onTertiaryContainer = OnGoldContainerDark,
    background = AmoledBg,
    onBackground = AmoledInk,
    surface = AmoledSurface,
    onSurface = AmoledInk,
    surfaceVariant = AmoledVariant,
    onSurfaceVariant = AmoledInkMuted,
    surfaceContainer = AmoledSurface,
    surfaceContainerLow = AmoledBg,
    surfaceContainerHigh = AmoledElevated,
    outline = AmoledOutline,
    outlineVariant = AmoledOutline,
    error = HardDark,
    onError = OnErrorDark,
    errorContainer = HardContainerDark,
    onErrorContainer = ErrorContainerOnDark,
)

private fun buildCustomColorScheme(config: CustomThemeConfig): ColorScheme {
    val primary = Color(config.primaryHex)
    val accent = Color(config.accentHex)
    val bg = Color(config.backgroundHex)
    val card = Color(config.cardHex)
    val text = Color(config.textHex)
    val onPrimary = ContrastUtils.suggestReadableOnColor(primary)
    val onAccent = ContrastUtils.suggestReadableOnColor(accent)
    val mutedText = lerp(text, card, 0.30f)
    val surfaceVar = lerp(card, primary, if (config.isDarkBase) 0.14f else 0.08f)
    val primaryCont = lerp(card, primary, if (config.isDarkBase) 0.32f else 0.16f)
    val accentCont = lerp(card, accent, if (config.isDarkBase) 0.32f else 0.16f)
    val outline = lerp(card, text, 0.22f)

    return if (config.isDarkBase) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryCont,
            onPrimaryContainer = ContrastUtils.suggestReadableOnColor(primaryCont),
            secondary = primary,
            onSecondary = onPrimary,
            secondaryContainer = surfaceVar,
            onSecondaryContainer = text,
            tertiary = accent,
            onTertiary = onAccent,
            tertiaryContainer = accentCont,
            onTertiaryContainer = ContrastUtils.suggestReadableOnColor(accentCont),
            background = bg,
            onBackground = text,
            surface = card,
            onSurface = text,
            surfaceVariant = surfaceVar,
            onSurfaceVariant = mutedText,
            surfaceContainer = card,
            surfaceContainerLow = bg,
            surfaceContainerHigh = surfaceVar,
            outline = outline,
            outlineVariant = outline,
            error = HardDark,
            onError = OnErrorDark,
            errorContainer = HardContainerDark,
            onErrorContainer = ErrorContainerOnDark,
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryCont,
            onPrimaryContainer = ContrastUtils.suggestReadableOnColor(primaryCont),
            secondary = primary,
            onSecondary = onPrimary,
            secondaryContainer = surfaceVar,
            onSecondaryContainer = text,
            tertiary = accent,
            onTertiary = onAccent,
            tertiaryContainer = accentCont,
            onTertiaryContainer = ContrastUtils.suggestReadableOnColor(accentCont),
            background = bg,
            onBackground = text,
            surface = card,
            onSurface = text,
            surfaceVariant = surfaceVar,
            onSurfaceVariant = mutedText,
            surfaceContainer = card,
            surfaceContainerLow = bg,
            surfaceContainerHigh = surfaceVar,
            outline = outline,
            outlineVariant = outline,
            error = HardLight,
            onError = WhitePure,
            errorContainer = HardContainerLight,
            onErrorContainer = ErrorContainerOnLight,
        )
    }
}

val SalatShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

data class FontScaleConfig(
    val arabicScale: Float = 1.0f,
    val banglaScale: Float = 1.0f,
)

data class SalatSemanticColors(
    val isDark: Boolean,
    val goldAccent: Color,
    val hardFg: Color,
    val hardBg: Color,
    val newFg: Color,
    val newBg: Color,
    val mediumFg: Color,
    val mediumBg: Color,
    val masteredFg: Color,
    val masteredBg: Color,
    val easyLevelFg: Color,
    val easyLevelBg: Color,
    val midLevelFg: Color,
    val midLevelBg: Color,
    val advLevelFg: Color,
    val advLevelBg: Color,
) {
    fun fgFor(category: WordCategory): Color = when (category) {
        WordCategory.HARD -> hardFg
        WordCategory.NEW -> newFg
        WordCategory.MEDIUM -> mediumFg
        WordCategory.MASTERED -> masteredFg
    }

    fun bgFor(category: WordCategory): Color = when (category) {
        WordCategory.HARD -> hardBg
        WordCategory.NEW -> newBg
        WordCategory.MEDIUM -> mediumBg
        WordCategory.MASTERED -> masteredBg
    }

    fun levelFg(level: String): Color = when (level) {
        "easy", "basic" -> easyLevelFg
        "medium", "intermediate" -> midLevelFg
        else -> advLevelFg
    }

    fun levelBg(level: String): Color = when (level) {
        "easy", "basic" -> easyLevelBg
        "medium", "intermediate" -> midLevelBg
        else -> advLevelBg
    }
}

private fun semanticColorsFor(isDark: Boolean, accent: Color): SalatSemanticColors =
    if (isDark) {
        SalatSemanticColors(
            isDark = true,
            goldAccent = accent,
            hardFg = HardDark,
            hardBg = HardContainerDark,
            newFg = NewDark,
            newBg = NewContainerDark,
            mediumFg = MediumDark,
            mediumBg = MediumContainerDark,
            masteredFg = MasteredDark,
            masteredBg = MasteredContainerDark,
            easyLevelFg = MasteredDark,
            easyLevelBg = MasteredContainerDark,
            midLevelFg = MediumDark,
            midLevelBg = MediumContainerDark,
            advLevelFg = HardDark,
            advLevelBg = HardContainerDark,
        )
    } else {
        SalatSemanticColors(
            isDark = false,
            goldAccent = accent,
            hardFg = HardLight,
            hardBg = HardContainerLight,
            newFg = NewLight,
            newBg = NewContainerLight,
            mediumFg = MediumLight,
            mediumBg = MediumContainerLight,
            masteredFg = MasteredLight,
            masteredBg = MasteredContainerLight,
            easyLevelFg = MasteredLight,
            easyLevelBg = MasteredContainerLight,
            midLevelFg = MediumLight,
            midLevelBg = MediumContainerLight,
            advLevelFg = HardLight,
            advLevelBg = HardContainerLight,
        )
    }

val LocalFontScale = staticCompositionLocalOf { FontScaleConfig() }
val LocalSalatColors = staticCompositionLocalOf {
    semanticColorsFor(isDark = false, accent = GoldAccentLight)
}

object SalatThemeExtras {
    val colors: SalatSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalSalatColors.current

    val fontScale: FontScaleConfig
        @Composable
        @ReadOnlyComposable
        get() = LocalFontScale.current
}

fun resolveColorSchemeAndSemantic(
    themePrefs: ThemePreferences,
    systemDark: Boolean,
): Pair<ColorScheme, SalatSemanticColors> {
    return when (themePrefs.mode) {
        ThemeSelectionMode.CUSTOM -> {
            val scheme = buildCustomColorScheme(themePrefs.customTheme)
            scheme to semanticColorsFor(
                isDark = themePrefs.customTheme.isDarkBase,
                accent = Color(themePrefs.customTheme.accentHex),
            )
        }
        ThemeSelectionMode.LIGHT -> lightPresetPair(themePrefs.lightPreset)
        ThemeSelectionMode.DARK -> darkPresetPair(themePrefs.darkPreset)
        ThemeSelectionMode.FOLLOW_SYSTEM -> {
            if (systemDark) darkPresetPair(themePrefs.darkPreset)
            else lightPresetPair(themePrefs.lightPreset)
        }
    }
}

private fun lightPresetPair(preset: LightThemePreset): Pair<ColorScheme, SalatSemanticColors> =
    when (preset) {
        LightThemePreset.EMERALD -> EmeraldLightScheme to semanticColorsFor(false, GoldAccentLight)
        LightThemePreset.SKY -> SkyLightScheme to semanticColorsFor(false, SkyAccent)
        LightThemePreset.SAND -> SandLightScheme to semanticColorsFor(false, SandAccent)
    }

private fun darkPresetPair(preset: DarkThemePreset): Pair<ColorScheme, SalatSemanticColors> =
    when (preset) {
        DarkThemePreset.NIGHT_GREEN -> NightGreenDarkScheme to semanticColorsFor(true, GoldAccentDark)
        DarkThemePreset.MIDNIGHT_BLUE -> MidnightBlueDarkScheme to semanticColorsFor(true, MidnightAccent)
        DarkThemePreset.AMOLED_BLACK -> AmoledDarkScheme to semanticColorsFor(true, AmoledAccent)
    }

@Composable
fun SalatArabicTheme(
    themePrefs: ThemePreferences = ThemePreferences(),
    arabicFontScale: Float = 1.0f,
    banglaFontScale: Float = 1.0f,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val (colorScheme, semanticColors) = resolveColorSchemeAndSemantic(themePrefs, systemDark)

    CompositionLocalProvider(
        LocalFontScale provides FontScaleConfig(arabicFontScale, banglaFontScale),
        LocalSalatColors provides semanticColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SalatTypography,
            shapes = SalatShapes,
            content = content,
        )
    }
}
