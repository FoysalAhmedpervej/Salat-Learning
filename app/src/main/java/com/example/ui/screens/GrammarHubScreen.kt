package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GrammarLessonEntity
import com.example.domain.WordCategory
import com.example.ui.GrammarLevelSummary
import com.example.ui.MainUiState
import com.example.ui.components.ArabicText
import com.example.ui.components.CategoryBadge
import com.example.ui.theme.SalatThemeExtras

@Composable
fun GrammarHubScreen(
    uiState: MainUiState,
    onOpenLesson: (GrammarLessonEntity) -> Unit,
    onToggleBookmark: (GrammarLessonEntity, Boolean) -> Unit,
    onOpenSearchBookmarks: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var levelFilter by remember { mutableStateOf("all") } // all | basic | intermediate | advanced
    val bookmarkedGrammarIds = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.itemType == "grammar" }.map { it.itemId }.toSet()
    }

    val filtered = remember(uiState.grammarLessons, levelFilter) {
        uiState.grammarLessons.filter { levelFilter == "all" || it.level == levelFilter }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "সহজ আরবি ব্যাকরণ",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "বাংলায় ব্যাখ্যা — প্রস্তাবিত ক্রম আছে, কোনো পাঠ লক করা নয়",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                IconButton(
                    onClick = onOpenSearchBookmarks,
                    modifier = Modifier.testTag("grammar_open_search_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = "খুঁজুন ও সংরক্ষিত",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }

        // Level Progress Summary Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                uiState.grammarLevelSummaries.forEach { sum ->
                    LevelProgressCard(
                        summary = sum,
                        selected = levelFilter == sum.level,
                        onClick = {
                            levelFilter = if (levelFilter == sum.level) "all" else sum.level
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Level Filter Chips
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    "all" to "সব (${uiState.grammarLessons.size})",
                    "basic" to "মৌলিক",
                    "intermediate" to "মধ্যম",
                    "advanced" to "উন্নত",
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = levelFilter == key,
                        onClick = { levelFilter = key },
                        label = { Text(label, style = MaterialTheme.typography.labelMedium) },
                        modifier = Modifier.testTag("grammar_filter_$key"),
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { lesson ->
            val prog = uiState.grammarProgressMap[lesson.id]
            val cat = if (prog != null) WordCategory.fromName(prog.category) else WordCategory.NEW
            GrammarLessonCard(
                lesson = lesson,
                category = cat,
                isBookmarked = lesson.id in bookmarkedGrammarIds,
                onClick = { onOpenLesson(lesson) },
                onToggleBookmark = { onToggleBookmark(lesson, lesson.id in bookmarkedGrammarIds) },
            )
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun LevelProgressCard(
    summary: GrammarLevelSummary,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fg = SalatThemeExtras.colors.levelFg(summary.level)
    val bg = SalatThemeExtras.colors.levelBg(summary.level)
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) bg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) fg else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Text(
                text = when (summary.level) {
                    "basic" -> "মৌলিক"
                    "intermediate" -> "মধ্যম"
                    else -> "উন্নত"
                },
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = fg,
                maxLines = 1,
            )
            Text(
                text = "${summary.masteredCount}/${summary.totalLessons}",
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            LinearProgressIndicator(
                progress = { summary.masteredFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = fg,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }
    }
}

@Composable
fun GrammarLessonCard(
    lesson: GrammarLessonEntity,
    category: WordCategory,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val levelFg = SalatThemeExtras.colors.levelFg(lesson.level)
    val levelBg = SalatThemeExtras.colors.levelBg(lesson.level)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("grammar_card_${lesson.id}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                // Suggested order circle (non-locking!)
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "${lesson.orderIndex}",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    ArabicText(
                        text = lesson.titleAr,
                        baseSize = 18.sp,
                        lineHeightMultiplier = 1.3f,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                    Text(
                        text = lesson.titleBn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = lesson.summaryBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onToggleBookmark) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "সংরক্ষণ সরান" else "সংরক্ষণ করুন",
                            tint = if (isBookmarked) SalatThemeExtras.colors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForwardIos,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                        modifier = Modifier.size(14.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = levelBg) {
                    Text(
                        text = when (lesson.level) {
                            "basic" -> "মৌলিক"
                            "intermediate" -> "মধ্যম"
                            else -> "উন্নত"
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = levelFg,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
                CategoryBadge(category = category)
                Spacer(Modifier.weight(1f))
                val isVerified = lesson.verificationStatus == "verified"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Icon(
                        imageVector = if (isVerified) Icons.Outlined.Verified else Icons.Outlined.Info,
                        contentDescription = null,
                        tint = if (isVerified) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.mediumFg,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (isVerified) "যাচাইকৃত" else "পর্যালোচনা",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (isVerified) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.mediumFg,
                    )
                }
            }
        }
    }
}
