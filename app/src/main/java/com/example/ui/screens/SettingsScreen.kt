package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.AppSettingsEntity
import com.example.ui.components.AppearanceSection
import com.example.ui.components.ArabicText
import com.example.ui.components.BanglaScaledText
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.DarkThemePreset
import com.example.ui.theme.LightThemePreset
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.ThemeSelectionMode
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    settings: AppSettingsEntity,
    themePrefs: ThemePreferences,
    onSelectThemeMode: (ThemeSelectionMode) -> Unit,
    onSelectLightPreset: (LightThemePreset) -> Unit,
    onSelectDarkPreset: (DarkThemePreset) -> Unit,
    onSaveCustomTheme: (CustomThemeConfig) -> Unit,
    onResetCustomTheme: (Boolean) -> Unit,
    onSaveSettings: (AppSettingsEntity) -> Unit,
    onResetProgress: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "সেটিংস",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "থিম, ফন্ট সাইজ এবং আয়ত্ত করার মানদণ্ড নিজের মতো সাজিয়ে নিন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Appearance & Themes (Live preview, 6 presets, follow system, custom theme editor)
        item {
            AppearanceSection(
                themePrefs = themePrefs,
                onSelectMode = onSelectThemeMode,
                onSelectLightPreset = onSelectLightPreset,
                onSelectDarkPreset = onSelectDarkPreset,
                onSaveCustomTheme = onSaveCustomTheme,
                onResetCustomTheme = onResetCustomTheme,
            )
        }

        // Adjustable Font Sizes with live preview
        item {
            SettingsCard(title = "ফন্টের আকার (Amiri ও Noto Sans Bengali)") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        ArabicText(
                            text = "ٱلْحَمْدُ لِلَّهِ رَبِّ ٱلْعَٰلَمِينَ",
                            baseSize = 24.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                        BanglaScaledText(
                            text = "সকল প্রশংসা আল্লাহর জন্য, যিনি সকল জগতের প্রতিপালক।",
                            baseSize = 14.sp,
                            textAlign = TextAlign.Center,
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Text(
                    text = "আরবি ফন্ট স্কেল: ${(settings.arabicFontScale * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                )
                Slider(
                    value = settings.arabicFontScale,
                    onValueChange = { onSaveSettings(settings.copy(arabicFontScale = it)) },
                    valueRange = 0.85f..1.50f,
                )
                Text(
                    text = "বাংলা ফন্ট স্কেল: ${(settings.banglaFontScale * 100).roundToInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                )
                Slider(
                    value = settings.banglaFontScale,
                    onValueChange = { onSaveSettings(settings.copy(banglaFontScale = it)) },
                    valueRange = 0.85f..1.35f,
                )
            }
        }

        // Editable Mastery Thresholds
        item {
            SettingsCard(title = "শব্দ ক্যাটাগরির মানদণ্ড (সম্পাদনাযোগ্য)") {
                Text(
                    text = "পরিবর্তন করলে সংরক্ষিত সব শব্দের ক্যাটাগরি তাৎক্ষণিক হালনাগাদ হবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(4.dp))

                Text(
                    text = "সর্বনিম্ন চেষ্টা (এর কম হলে ‘নতুন’): ${settings.minAttemptsForMastery} বার",
                    style = MaterialTheme.typography.labelMedium,
                )
                Slider(
                    value = settings.minAttemptsForMastery.toFloat(),
                    onValueChange = { onSaveSettings(settings.copy(minAttemptsForMastery = it.roundToInt())) },
                    valueRange = 1f..5f,
                    steps = 3,
                )

                Text(
                    text = "‘আয়ত্ত’ সঠিকতার সীমা: ${settings.masteredAccuracyPct}%+",
                    style = MaterialTheme.typography.labelMedium,
                )
                Slider(
                    value = settings.masteredAccuracyPct.toFloat(),
                    onValueChange = {
                        val v = (it.roundToInt() / 5) * 5
                        onSaveSettings(settings.copy(masteredAccuracyPct = v.coerceIn(60, 100)))
                    },
                    valueRange = 60f..100f,
                )

                val sec = settings.masteredMaxMedianMs / 1000.0
                Text(
                    text = "‘আয়ত্ত’ সর্বোচ্চ মধ্যমা সময়: ${String.format("%.1f", sec)} সেকেন্ড",
                    style = MaterialTheme.typography.labelMedium,
                )
                Slider(
                    value = (settings.masteredMaxMedianMs / 1000f),
                    onValueChange = {
                        val ms = (it * 2).roundToInt() * 500L
                        onSaveSettings(settings.copy(masteredMaxMedianMs = ms.coerceIn(1_500L, 10_000L)))
                    },
                    valueRange = 1.5f..10.0f,
                )

                Text(
                    text = "‘মধ্যম’ সঠিকতার সীমা (এর নিচে ‘কঠিন’): ${settings.mediumAccuracyPct}%+",
                    style = MaterialTheme.typography.labelMedium,
                )
                Slider(
                    value = settings.mediumAccuracyPct.toFloat(),
                    onValueChange = {
                        val v = ((it.roundToInt() / 5) * 5).coerceIn(20, settings.masteredAccuracyPct)
                        onSaveSettings(settings.copy(mediumAccuracyPct = v))
                    },
                    valueRange = 20f..90f,
                )
            }
        }

        // Optional audio setting
        item {
            SettingsCard(title = "অডিও ও অফলাইন তথ্য") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("ঐচ্ছিক লাইসেন্সপ্রাপ্ত অডিও বার দেখান", style = MaterialTheme.typography.bodyMedium)
                        Text(
                            "অফলাইন অডিও ফাইল যুক্ত থাকলে পাঠের সাথে প্রদর্শিত হবে",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(
                        checked = settings.audioEnabled,
                        onCheckedChange = { onSaveSettings(settings.copy(audioEnabled = it)) },
                    )
                }
            }
        }

        // Source accuracy policy
        item {
            SettingsCard(title = "উৎস ও নির্ভুলতা নীতি") {
                Text(
                    text = "ছোট ৬টি সূরার আরবি পাঠ তানজিল উসমানি উৎস অনুসারে সংরক্ষিত। প্রতিটি হাদিস ও দোয়ার সাথে সুনির্দিষ্ট গ্রন্থ-সূত্র রাখা হয়েছে। যেসব দীর্ঘ দোয়ার পূর্ণ আরবি পাঠ মূল গ্রন্থ থেকে সরাসরি আমদানি হয়নি, সেগুলোতে স্পষ্টভাবে ‘পূর্ণ পাঠ যাচাই প্রতীক্ষিত’ চিহ্ন দেওয়া আছে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Reset progress
        item {
            OutlinedButton(
                onClick = { showResetDialog = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("reset_progress_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
            ) {
                Text("সব অগ্রগতি রিসেট করুন")
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("অগ্রগতি রিসেট করবেন?") },
            text = { Text("সকল কুইজের ফলাফল, সময় ও ক্যাটাগরি মুছে নতুন অবস্থায় ফিরে যাবে। সংরক্ষিত বুকমার্ক থাকবে।") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("হ্যাঁ, রিসেট করুন", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("বাতিল")
                }
            },
        )
    }
}

@Composable
private fun SettingsCard(
    title: String,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            content()
        }
    }
}
