package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

enum class ThemeSelectionMode(val labelBn: String) {
    FOLLOW_SYSTEM("সিস্টেম অনুসরণ"),
    LIGHT("হালকা থিম"),
    DARK("অন্ধকার থিম"),
    CUSTOM("নিজের থিম");

    companion object {
        fun fromName(raw: String?): ThemeSelectionMode =
            entries.firstOrNull { it.name == raw } ?: FOLLOW_SYSTEM
    }
}

enum class LightThemePreset(
    val labelBn: String,
    val primaryHex: Long,
    val accentHex: Long,
    val backgroundHex: Long,
    val cardHex: Long,
) {
    EMERALD("পান্না (সবুজ ও সোনালি)", 0xFF134E3A, 0xFF9E7423, 0xFFF6F4EC, 0xFFFCFBF7),
    SKY("আকাশ (নীল ও সাদা)", 0xFF155E8A, 0xFF2B7FA8, 0xFFF3F8FC, 0xFFFFFFFF),
    SAND("বালু (উষ্ণ বেজ)", 0xFF7B562B, 0xFF9A6B2F, 0xFFF7F1E6, 0xFFFDFAF4);

    companion object {
        fun fromName(raw: String?): LightThemePreset =
            entries.firstOrNull { it.name == raw } ?: EMERALD
    }
}

enum class DarkThemePreset(
    val labelBn: String,
    val primaryHex: Long,
    val accentHex: Long,
    val backgroundHex: Long,
    val cardHex: Long,
) {
    NIGHT_GREEN("রাতের সবুজ", 0xFF88C9AF, 0xFFDFBC6F, 0xFF0E1714, 0xFF15221E),
    MIDNIGHT_BLUE("মধ্যরাতের নীল", 0xFF88BCE8, 0xFFDFBE78, 0xFF0B1220, 0xFF121C30),
    AMOLED_BLACK("AMOLED কালো", 0xFF7FD1AE, 0xFFE5C170, 0xFF000000, 0xFF0E1110);

    companion object {
        fun fromName(raw: String?): DarkThemePreset =
            entries.firstOrNull { it.name == raw } ?: NIGHT_GREEN
    }
}

data class CustomThemeConfig(
    val isDarkBase: Boolean = false,
    val primaryHex: Long = 0xFF134E3A,
    val accentHex: Long = 0xFF9E7423,
    val backgroundHex: Long = 0xFFF6F4EC,
    val cardHex: Long = 0xFFFCFBF7,
    val textHex: Long = 0xFF1A2622,
) {
    companion object {
        val DEFAULT_LIGHT = CustomThemeConfig(
            isDarkBase = false,
            primaryHex = 0xFF134E3A,
            accentHex = 0xFF9E7423,
            backgroundHex = 0xFFF6F4EC,
            cardHex = 0xFFFCFBF7,
            textHex = 0xFF1A2622,
        )
        val DEFAULT_DARK = CustomThemeConfig(
            isDarkBase = true,
            primaryHex = 0xFF88C9AF,
            accentHex = 0xFFDFBC6F,
            backgroundHex = 0xFF0E1714,
            cardHex = 0xFF15221E,
            textHex = 0xFFECEAE1,
        )
    }
}

data class ThemePreferences(
    val mode: ThemeSelectionMode = ThemeSelectionMode.FOLLOW_SYSTEM,
    val lightPreset: LightThemePreset = LightThemePreset.EMERALD,
    val darkPreset: DarkThemePreset = DarkThemePreset.NIGHT_GREEN,
    val customTheme: CustomThemeConfig = CustomThemeConfig.DEFAULT_LIGHT,
)

object ContrastUtils {
    const val MIN_NORMAL_TEXT_RATIO = 4.5
    const val MIN_LARGE_TEXT_RATIO = 3.0

    fun relativeLuminance(argb: Int): Double {
        fun channel(c: Int): Double {
            val s = (c and 0xFF) / 255.0
            return if (s <= 0.03928) s / 12.92 else ((s + 0.055) / 1.055).pow(2.4)
        }
        val r = channel(argb shr 16)
        val g = channel(argb shr 8)
        val b = channel(argb)
        return 0.2126 * r + 0.7152 * g + 0.0722 * b
    }

    fun contrastRatio(fgArgb: Int, bgArgb: Int): Double {
        val l1 = relativeLuminance(fgArgb)
        val l2 = relativeLuminance(bgArgb)
        val light = max(l1, l2)
        val dark = min(l1, l2)
        return (light + 0.05) / (dark + 0.05)
    }

    fun contrastRatio(fg: Color, bg: Color): Double =
        contrastRatio(fg.toArgb(), bg.toArgb())

    fun isLowContrast(fgArgb: Int, bgArgb: Int, minRatio: Double = MIN_NORMAL_TEXT_RATIO): Boolean =
        contrastRatio(fgArgb, bgArgb) < minRatio

    /**
     * Suggests a high-contrast readable text color for the given background color.
     */
    fun suggestReadableTextHex(bgArgb: Int): Long {
        val lum = relativeLuminance(bgArgb)
        val darkInk = 0xFF141D1A.toInt()
        val lightInk = 0xFFF7F5EE.toInt()
        val darkRatio = contrastRatio(darkInk, bgArgb)
        val lightRatio = contrastRatio(lightInk, bgArgb)
        return if (darkRatio >= lightRatio && lum > 0.18) {
            0xFF141D1A
        } else {
            0xFFF7F5EE
        }
    }

    fun suggestReadableOnColor(bg: Color): Color {
        val darkRatio = contrastRatio(Color(0xFF121A17), bg)
        val lightRatio = contrastRatio(Color(0xFFFFFFFF), bg)
        return if (darkRatio >= lightRatio) Color(0xFF121A17) else Color(0xFFFFFFFF)
    }

    fun parseHexColor(input: String): Long? {
        val cleaned = input.trim().removePrefix("#").uppercase()
        if (cleaned.length != 6) return null
        val rgb = cleaned.toLongOrNull(16) ?: return null
        return 0xFF000000L or rgb
    }

    fun formatHex(argb: Long): String =
        String.format("#%06X", argb and 0xFFFFFFL)
}
