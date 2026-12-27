package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.WordCategory
import com.example.ui.theme.ContrastUtils
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.DarkThemePreset
import com.example.ui.theme.LightThemePreset
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.ThemeSelectionMode
import com.example.ui.theme.resolveColorSchemeAndSemantic

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AppearanceSection(
    themePrefs: ThemePreferences,
    onSelectMode: (ThemeSelectionMode) -> Unit,
    onSelectLightPreset: (LightThemePreset) -> Unit,
    onSelectDarkPreset: (DarkThemePreset) -> Unit,
    onSaveCustomTheme: (CustomThemeConfig) -> Unit,
    onResetCustomTheme: (Boolean) -> Unit,
) {
    var draftCustom by remember(themePrefs.customTheme) { mutableStateOf(themePrefs.customTheme) }
    var editingRole by remember { mutableStateOf<CustomColorRole?>(null) }

    val bgContrast = remember(draftCustom.textHex, draftCustom.backgroundHex) {
        ContrastUtils.contrastRatio(draftCustom.textHex.toInt(), draftCustom.backgroundHex.toInt())
    }
    val cardContrast = remember(draftCustom.textHex, draftCustom.cardHex) {
        ContrastUtils.contrastRatio(draftCustom.textHex.toInt(), draftCustom.cardHex.toInt())
    }
    val hasLowContrast = bgContrast < ContrastUtils.MIN_NORMAL_TEXT_RATIO ||
        cardContrast < ContrastUtils.MIN_NORMAL_TEXT_RATIO

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = "চেহারা ও থিম (Appearance)",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
            }

            // Live Mini Preview Card
            ThemeLivePreview(
                themePrefs = if (themePrefs.mode == ThemeSelectionMode.CUSTOM) {
                    themePrefs.copy(customTheme = draftCustom)
                } else {
                    themePrefs
                }
            )

            // Mode Selection
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ThemeSelectionMode.entries.forEach { mode ->
                    FilterChip(
                        selected = themePrefs.mode == mode,
                        onClick = { onSelectMode(mode) },
                        label = { Text(mode.labelBn, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("theme_mode_${mode.name.lowercase()}"),
                    )
                }
            }

            // Light Preset Selector (shown for Follow System or Light)
            if (themePrefs.mode == ThemeSelectionMode.FOLLOW_SYSTEM || themePrefs.mode == ThemeSelectionMode.LIGHT) {
                Text(
                    text = if (themePrefs.mode == ThemeSelectionMode.FOLLOW_SYSTEM) "সিস্টেম হালকা হলে:" else "হালকা থিম বাছাই করুন:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LightThemePreset.entries.forEach { preset ->
                        PresetOptionCard(
                            label = preset.labelBn,
                            primary = Color(preset.primaryHex),
                            accent = Color(preset.accentHex),
                            bg = Color(preset.backgroundHex),
                            card = Color(preset.cardHex),
                            selected = themePrefs.lightPreset == preset,
                            onClick = { onSelectLightPreset(preset) },
                            tag = "preset_light_${preset.name.lowercase()}",
                        )
                    }
                }
            }

            // Dark Preset Selector (shown for Follow System or Dark)
            if (themePrefs.mode == ThemeSelectionMode.FOLLOW_SYSTEM || themePrefs.mode == ThemeSelectionMode.DARK) {
                Text(
                    text = if (themePrefs.mode == ThemeSelectionMode.FOLLOW_SYSTEM) "সিস্টেম অন্ধকার হলে:" else "অন্ধকার থিম বাছাই করুন:",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DarkThemePreset.entries.forEach { preset ->
                        PresetOptionCard(
                            label = preset.labelBn,
                            primary = Color(preset.primaryHex),
                            accent = Color(preset.accentHex),
                            bg = Color(preset.backgroundHex),
                            card = Color(preset.cardHex),
                            selected = themePrefs.darkPreset == preset,
                            onClick = { onSelectDarkPreset(preset) },
                            tag = "preset_dark_${preset.name.lowercase()}",
                        )
                    }
                }
            }

            // Custom Theme Editor
            if (themePrefs.mode == ThemeSelectionMode.CUSTOM) {
                Text(
                    text = "কাস্টম থিম সম্পাদনা",
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = !draftCustom.isDarkBase,
                        onClick = {
                            draftCustom = CustomThemeConfig.DEFAULT_LIGHT
                        },
                        label = { Text("হালকা বেস") },
                        modifier = Modifier.testTag("custom_base_light"),
                    )
                    FilterChip(
                        selected = draftCustom.isDarkBase,
                        onClick = {
                            draftCustom = CustomThemeConfig.DEFAULT_DARK
                        },
                        label = { Text("অন্ধকার বেস") },
                        modifier = Modifier.testTag("custom_base_dark"),
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    CustomColorRow("মূল রঙ (Primary)", draftCustom.primaryHex) { editingRole = CustomColorRole.PRIMARY }
                    CustomColorRow("হাইলাইট রঙ (Accent)", draftCustom.accentHex) { editingRole = CustomColorRole.ACCENT }
                    CustomColorRow("পটভূমি (Background)", draftCustom.backgroundHex) { editingRole = CustomColorRole.BACKGROUND }
                    CustomColorRow("কার্ড (Card)", draftCustom.cardHex) { editingRole = CustomColorRole.CARD }
                    CustomColorRow("লেখার রঙ (Text)", draftCustom.textHex) { editingRole = CustomColorRole.TEXT }
                }

                // Contrast Warning Banner with readable suggestion
                if (hasLowContrast) {
                    val suggestedBg = ContrastUtils.suggestReadableTextHex(draftCustom.backgroundHex.toInt())
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.WarningAmber,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "লেখার কনট্রাস্ট কম (পটভূমি ${String.format("%.1f", bgContrast)}:1, কার্ড ${String.format("%.1f", cardContrast)}:1)",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                            Text(
                                text = "পড়তে সুবিধার জন্য ন্যূনতম 4.5:1 কনট্রাস্ট পরামর্শ দেওয়া হয়।",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                            )
                            TextButton(
                                onClick = { draftCustom = draftCustom.copy(textHex = suggestedBg) },
                                modifier = Modifier.testTag("apply_suggested_text_color"),
                            ) {
                                Text("সুপাঠ্য রঙ ব্যবহার করুন (${ContrastUtils.formatHex(suggestedBg)})")
                            }
                        }
                    }
                } else {
                    Text(
                        text = "কনট্রাস্ট ভালো: পটভূমি ${String.format("%.1f", bgContrast)}:1 • কার্ড ${String.format("%.1f", cardContrast)}:1",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = {
                            val resetCfg = if (draftCustom.isDarkBase) CustomThemeConfig.DEFAULT_DARK else CustomThemeConfig.DEFAULT_LIGHT
                            draftCustom = resetCfg
                            onResetCustomTheme(draftCustom.isDarkBase)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_theme_reset"),
                        shape = RoundedCornerShape(12.dp),
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("রিসেট")
                    }
                    Button(
                        onClick = { onSaveCustomTheme(draftCustom) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("custom_theme_save"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("সংরক্ষণ")
                    }
                }
            }
        }
    }

    editingRole?.let { role ->
        val currentHex = when (role) {
            CustomColorRole.PRIMARY -> draftCustom.primaryHex
            CustomColorRole.ACCENT -> draftCustom.accentHex
            CustomColorRole.BACKGROUND -> draftCustom.backgroundHex
            CustomColorRole.CARD -> draftCustom.cardHex
            CustomColorRole.TEXT -> draftCustom.textHex
        }
        ColorPickerHexDialog(
            title = role.labelBn,
            initialHex = currentHex,
            onDismiss = { editingRole = null },
            onPick = { picked ->
                draftCustom = when (role) {
                    CustomColorRole.PRIMARY -> draftCustom.copy(primaryHex = picked)
                    CustomColorRole.ACCENT -> draftCustom.copy(accentHex = picked)
                    CustomColorRole.BACKGROUND -> draftCustom.copy(backgroundHex = picked)
                    CustomColorRole.CARD -> draftCustom.copy(cardHex = picked)
                    CustomColorRole.TEXT -> draftCustom.copy(textHex = picked)
                }
                editingRole = null
            },
        )
    }
}

private enum class CustomColorRole(val labelBn: String) {
    PRIMARY("মূল রঙ (Primary)"),
    ACCENT("হাইলাইট রঙ (Accent)"),
    BACKGROUND("পটভূমি (Background)"),
    CARD("কার্ড (Card)"),
    TEXT("লেখার রঙ (Text)"),
}

@Composable
private fun ThemeLivePreview(themePrefs: ThemePreferences) {
    val isDark = androidx.compose.foundation.isSystemInDarkTheme()
    val (scheme, semantic) = remember(themePrefs, isDark) {
        resolveColorSchemeAndSemantic(themePrefs, isDark)
    }
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = scheme.background,
        border = BorderStroke(1.dp, scheme.outline),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = "লাইভ প্রিভিউ",
                style = MaterialTheme.typography.labelSmall,
                color = scheme.onSurfaceVariant,
            )
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = scheme.surface,
                border = BorderStroke(1.dp, scheme.outline.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ArabicText(
                        text = "ٱلْحَمْدُ لِلَّهِ",
                        baseSize = 20.sp,
                        lineHeightMultiplier = 1.3f,
                        color = scheme.primary,
                    )
                    Text(
                        text = "সকল প্রশংসা আল্লাহর জন্য",
                        style = MaterialTheme.typography.bodySmall,
                        color = scheme.onSurface,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = semantic.easyLevelBg,
                        ) {
                            Text(
                                text = "সহজ",
                                style = MaterialTheme.typography.labelSmall,
                                color = semantic.easyLevelFg,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = semantic.bgFor(WordCategory.MASTERED),
                        ) {
                            Text(
                                text = "আয়ত্ত",
                                style = MaterialTheme.typography.labelSmall,
                                color = semantic.fgFor(WordCategory.MASTERED),
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = scheme.tertiary,
                        ) {
                            Text(
                                text = "হাইলাইট",
                                style = MaterialTheme.typography.labelSmall,
                                color = scheme.onTertiary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PresetOptionCard(
    label: String,
    primary: Color,
    accent: Color,
    bg: Color,
    card: Color,
    selected: Boolean,
    onClick: () -> Unit,
    tag: String,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy((-6).dp)) {
                    SwatchDot(primary)
                    SwatchDot(accent)
                    SwatchDot(bg)
                    SwatchDot(card)
                }
                Spacer(Modifier.width(4.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = "নির্বাচিত",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
private fun SwatchDot(color: Color) {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(color)
            .border(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f), CircleShape)
    )
}

@Composable
private fun CustomColorRow(
    label: String,
    hex: Long,
    onEdit: () -> Unit,
) {
    Surface(
        onClick = onEdit,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = ContrastUtils.formatHex(hex),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color(hex))
                        .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColorPickerHexDialog(
    title: String,
    initialHex: Long,
    onDismiss: () -> Unit,
    onPick: (Long) -> Unit,
) {
    val initHsv = remember(initialHex) {
        FloatArray(3).also { android.graphics.Color.colorToHSV(initialHex.toInt(), it) }
    }
    var hue by remember { mutableFloatStateOf(initHsv[0]) }
    var sat by remember { mutableFloatStateOf(initHsv[1]) }
    var value by remember { mutableFloatStateOf(initHsv[2]) }
    var hexInput by remember { mutableStateOf(ContrastUtils.formatHex(initialHex)) }
    var hexError by remember { mutableStateOf(false) }

    val activeColor = remember(hue, sat, value) {
        android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)).toLong() and 0xFFFFFFFFL
    }

    val quickSwatches = listOf(
        0xFF134E3AL, 0xFF155E8AL, 0xFF7B562BL, 0xFF9E7423L,
        0xFF88C9AFL, 0xFF88BCE8L, 0xFFDFBC6FL, 0xFFB5483AL,
        0xFFF6F4ECL, 0xFFFFFFFFL, 0xFFF7F1E6L, 0xFF1A2622L,
        0xFF0E1714L, 0xFF0B1220L, 0xFF000000L, 0xFFECEAE1L,
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(activeColor))
                        .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(10.dp))
                )

                Text("রঙের ধারা (Hue)", style = MaterialTheme.typography.labelSmall)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(99.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    Color.Red, Color.Yellow, Color.Green,
                                    Color.Cyan, Color.Blue, Color.Magenta, Color.Red,
                                )
                            )
                        )
                )
                Slider(
                    value = hue,
                    onValueChange = {
                        hue = it
                        val c = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)).toLong() and 0xFFFFFFFFL
                        hexInput = ContrastUtils.formatHex(c)
                        hexError = false
                    },
                    valueRange = 0f..360f,
                )

                Text("গাঢ়ত্ব (Saturation)", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = sat,
                    onValueChange = {
                        sat = it
                        val c = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)).toLong() and 0xFFFFFFFFL
                        hexInput = ContrastUtils.formatHex(c)
                        hexError = false
                    },
                    valueRange = 0f..1f,
                )

                Text("উজ্জ্বলতা (Brightness)", style = MaterialTheme.typography.labelSmall)
                Slider(
                    value = value,
                    onValueChange = {
                        value = it
                        val c = android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)).toLong() and 0xFFFFFFFFL
                        hexInput = ContrastUtils.formatHex(c)
                        hexError = false
                    },
                    valueRange = 0f..1f,
                )

                OutlinedTextField(
                    value = hexInput,
                    onValueChange = { raw ->
                        hexInput = raw
                        val parsed = ContrastUtils.parseHexColor(raw)
                        if (parsed != null) {
                            val hsv = FloatArray(3)
                            android.graphics.Color.colorToHSV(parsed.toInt(), hsv)
                            hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                            hexError = false
                        } else {
                            hexError = true
                        }
                    },
                    label = { Text("হেক্স কোড (#RRGGBB)") },
                    isError = hexError,
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    quickSwatches.forEach { sw ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(sw))
                                .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                                .clickable {
                                    val hsv = FloatArray(3)
                                    android.graphics.Color.colorToHSV(sw.toInt(), hsv)
                                    hue = hsv[0]; sat = hsv[1]; value = hsv[2]
                                    hexInput = ContrastUtils.formatHex(sw)
                                    hexError = false
                                }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onPick(ContrastUtils.parseHexColor(hexInput) ?: activeColor) },
                enabled = !hexError,
            ) {
                Text("নির্বাচন করুন")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("বাতিল") }
        },
    )
}
