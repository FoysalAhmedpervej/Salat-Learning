package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.WordEntity
import com.example.data.local.WordProgressEntity
import com.example.domain.CategoryEngine
import com.example.domain.WordCategory
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SalatThemeExtras

@Composable
fun ArabicText(
    text: String,
    modifier: Modifier = Modifier,
    baseSize: TextUnit = 26.sp,
    lineHeightMultiplier: Float = 1.65f,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
    fontWeight: FontWeight = FontWeight.Normal,
) {
    val scale = SalatThemeExtras.fontScale.arabicScale
    val scaledSize = (baseSize.value * scale).sp
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier,
            fontFamily = AmiriFontFamily,
            fontSize = scaledSize,
            lineHeight = (scaledSize.value * lineHeightMultiplier).sp,
            fontWeight = fontWeight,
            color = color,
            textAlign = textAlign,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun BanglaScaledText(
    text: String,
    modifier: Modifier = Modifier,
    baseSize: TextUnit = 15.sp,
    color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Normal,
    maxLines: Int = Int.MAX_VALUE,
    textAlign: TextAlign = TextAlign.Start,
) {
    val scale = SalatThemeExtras.fontScale.banglaScale
    val scaledSize = (baseSize.value * scale).sp
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = scaledSize,
            lineHeight = (scaledSize.value * 1.48f).sp,
            fontWeight = fontWeight,
        ),
        color = color,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        textAlign = textAlign,
    )
}

@Composable
fun VerificationBadge(
    status: String,
    modifier: Modifier = Modifier,
) {
    val isVerified = status == "verified_tanzil" || status == "verified_hadith"
    val label = when (status) {
        "verified_tanzil" -> "তানজিল উসমানি যাচাইকৃত"
        "verified_hadith" -> "হাদিস সূত্র যুক্ত"
        else -> "পূর্ণ পাঠ যাচাই প্রতীক্ষিত"
    }
    val fg = if (isVerified) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.mediumFg
    val bg = if (isVerified) SalatThemeExtras.colors.masteredBg else SalatThemeExtras.colors.mediumBg
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = if (isVerified) Icons.Outlined.Verified else Icons.Outlined.Info,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
            )
        }
    }
}

@Composable
fun CategoryBadge(
    category: WordCategory,
    modifier: Modifier = Modifier,
) {
    val fg = SalatThemeExtras.colors.fgFor(category)
    val bg = SalatThemeExtras.colors.bgFor(category)
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(999.dp),
    ) {
        Text(
            text = category.labelBn,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
        )
    }
}

@DrawableRes
fun postureDrawableFor(postureKey: String): Int = when (postureKey) {
    "ruku" -> R.drawable.img_posture_ruku
    "sujud" -> R.drawable.img_posture_sujud
    "jalsa" -> R.drawable.img_posture_jalsa
    else -> R.drawable.img_posture_qiyam
}

fun postureLabelBn(postureKey: String): String = when (postureKey) {
    "ruku" -> "রুকুর ভঙ্গি"
    "sujud" -> "সিজদার ভঙ্গি"
    "jalsa" -> "বৈঠকের ভঙ্গি"
    else -> "দাঁড়ানোর ভঙ্গি (কিয়াম)"
}

@Composable
fun PostureIllustration(
    postureKey: String,
    modifier: Modifier = Modifier,
    aspectRatio: Float = 4f / 3f,
) {
    val resId = postureDrawableFor(postureKey)
    val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
    AsyncImage(
        model = resId,
        contentDescription = postureLabelBn(postureKey),
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .aspectRatio(aspectRatio)
            .clip(RoundedCornerShape(16.dp)),
    )
}

@Composable
fun AudioReadyCard(
    attribution: String?,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    if (!enabled) return
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.14f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.GraphicEq,
                    contentDescription = "অডিও তথ্য",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp),
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ঐচ্ছিক লাইসেন্সপ্রাপ্ত অডিও (অফলাইন প্রস্তুত)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = attribution ?: "লাইসেন্সপ্রাপ্ত তিলাওয়াত ফাইল যুক্ত হলে এখানেই শোনা যাবে।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WordDetailBottomSheet(
    word: WordEntity,
    progress: WordProgressEntity?,
    isBookmarked: Boolean,
    linkedGrammarLessons: List<GrammarLessonEntity> = emptyList(),
    onOpenGrammarLesson: (GrammarLessonEntity) -> Unit = {},
    onToggleBookmark: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val category = if (progress != null) WordCategory.fromName(progress.category) else WordCategory.NEW
    val last5 = if (progress != null) CategoryEngine.parseBoolCsv(progress.last5ResultsCsv) else emptyList()
    val last5Times = if (progress != null) CategoryEngine.parseLongCsv(progress.last5TimesMsCsv) else emptyList()

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CategoryBadge(category = category)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                    ) {
                        Text(
                            text = when (word.level) {
                                "easy" -> "সহজ"
                                "medium" -> "মধ্যম"
                                else -> "উন্নত"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                        )
                    }
                }
                Row {
                    IconButton(
                        onClick = onToggleBookmark,
                        modifier = Modifier.testTag("sheet_bookmark_word_button"),
                    ) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "সংরক্ষণ সরান" else "শব্দ সংরক্ষণ করুন",
                            tint = if (isBookmarked) SalatThemeExtras.colors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "বন্ধ করুন",
                        )
                    }
                }
            }

            // Hero Arabic word + transliteration + Bangla meaning
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 18.dp, horizontal = 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    ArabicText(
                        text = word.arabic,
                        baseSize = 36.sp,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = word.transliterationBn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    BanglaScaledText(
                        text = word.meaningBn,
                        baseSize = 19.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            // Root & Part of Speech
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                DetailInfoChip(
                    label = "মূল অক্ষর (Root)",
                    value = word.root,
                    isArabicValue = word.root != "—",
                    modifier = Modifier.weight(1f),
                )
                DetailInfoChip(
                    label = "পদ / রূপ",
                    value = word.partOfSpeechBn,
                    isArabicValue = false,
                    modifier = Modifier.weight(1.3f),
                )
            }

            // Grammar note
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "ব্যাকরণগত ব্যাখ্যা",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                BanglaScaledText(
                    text = word.grammarBn,
                    baseSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))

            // Another Quran / Hadith usage
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.45f),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "অন্য কুরআন/হাদিসে ব্যবহার",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onTertiaryContainer,
                        )
                        Text(
                            text = word.otherQuranExampleRef,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.85f),
                        )
                    }
                    ArabicText(
                        text = word.otherQuranExampleAr,
                        baseSize = 21.sp,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = word.otherQuranExampleMeaningBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            // Linked Grammar Lessons (bidirectional link back to Grammar section)
            if (linkedGrammarLessons.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "সম্পর্কিত ব্যাকরণ পাঠ",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        linkedGrammarLessons.forEach { lesson ->
                            Surface(
                                onClick = { onOpenGrammarLesson(lesson) },
                                shape = RoundedCornerShape(999.dp),
                                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                            ) {
                                Text(
                                    text = "${lesson.titleBn} →",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Mini practice stats if attempted
            if (progress != null && progress.totalAttempts > 0) {
                val acc = CategoryEngine.accuracyPct(last5).toInt()
                val medSec = CategoryEngine.medianMs(last5Times) / 1000.0
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = "মোট চেষ্টা: ${progress.totalAttempts} বার",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = "শেষ ৫টিতে সঠিক: $acc% • মধ্যমা সময়: ${String.format("%.1f", medSec)} সে.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoChip(
    label: String,
    value: String,
    isArabicValue: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(2.dp))
            if (isArabicValue) {
                ArabicText(
                    text = value,
                    baseSize = 18.sp,
                    lineHeightMultiplier = 1.3f,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            } else {
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun WordCard(
    word: WordEntity,
    progress: WordProgressEntity?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val category = if (progress != null) WordCategory.fromName(progress.category) else WordCategory.NEW
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("word_card_${word.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            horizontalAlignment = Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top,
            ) {
                // Left-aligned Arabic column per spec
                ArabicText(
                    text = word.arabic,
                    baseSize = 23.sp,
                    lineHeightMultiplier = 1.45f,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Start,
                )
                Box(
                    modifier = Modifier
                        .padding(top = 6.dp, start = 4.dp)
                        .size(8.dp)
                        .background(SalatThemeExtras.colors.fgFor(category), CircleShape)
                )
            }
            Text(
                text = word.meaningBn,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = SalatThemeExtras.colors.levelBg(word.level),
                ) {
                    Text(
                        text = when (word.level) {
                            "easy" -> "সহজ"
                            "medium" -> "মধ্যম"
                            else -> "উন্নত"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = SalatThemeExtras.colors.levelFg(word.level),
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
                Text(
                    text = if (word.root != "—") "মূল: ${word.root}" else word.partOfSpeechBn,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
            }
            CategoryBadge(category = category)
        }
    }
}
