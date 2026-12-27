package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.unit.dp
import com.example.domain.WordCategory
import com.example.ui.MainUiState
import com.example.ui.theme.SalatThemeExtras

@Composable
fun ReviewHubScreen(
    uiState: MainUiState,
    onStartReview: (topicId: String?, category: WordCategory?, count: Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedCategory by remember { mutableStateOf<WordCategory?>(null) }
    var selectedTopicId by remember { mutableStateOf<String?>(null) }

    val matchingCount = remember(uiState.words, uiState.progressMap, selectedCategory, selectedTopicId) {
        uiState.words.count { w ->
            val p = uiState.progressMap[w.id]
            val cat = if (p != null) WordCategory.fromName(p.category) else WordCategory.NEW
            (selectedTopicId == null || w.topicId == selectedTopicId) &&
                (selectedCategory == null || cat == selectedCategory)
        }
    }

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
                    text = "স্মার্ট রিভিউ",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "স্পেসড রিপিটিশন ও ভারসাম্যপূর্ণ মিশ্রণ (৫০% কঠিন, ৩০% মধ্যম/নতুন, ২০% আয়ত্ত)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // 50/30/20 Review Mix Infographic Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = "রিভিউ মিশ্রণের অনুপাত",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "প্রস্তুত: ${uiState.dueReviewCount} শব্দ",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            )
                        }
                    }

                    // Segmented visual bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(14.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(0.50f)
                                .fillMaxHeight()
                                .background(SalatThemeExtras.colors.hardFg)
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.30f)
                                .fillMaxHeight()
                                .background(SalatThemeExtras.colors.mediumFg)
                        )
                        Box(
                            modifier = Modifier
                                .weight(0.20f)
                                .fillMaxHeight()
                                .background(SalatThemeExtras.colors.masteredFg)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        MixLegendItem("কঠিন ~৫০%", SalatThemeExtras.colors.hardFg)
                        MixLegendItem("মধ্যম/নতুন ~৩০%", SalatThemeExtras.colors.mediumFg)
                        MixLegendItem("আয়ত্ত ~২০%", SalatThemeExtras.colors.masteredFg)
                    }

                    Text(
                        text = "কোনো শ্রেণিতে শব্দ কম থাকলে বাকি জায়গা অন্য শ্রেণি থেকে স্বয়ংক্রিয়ভাবে পূরণ হয়।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        // Category Counts Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ক্যাটাগরি অনুযায়ী বেছে নিন",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CategoryStatCard(
                        label = "কঠিন",
                        count = uiState.categoryCounts[WordCategory.HARD] ?: 0,
                        category = WordCategory.HARD,
                        selected = selectedCategory == WordCategory.HARD,
                        onClick = {
                            selectedCategory = if (selectedCategory == WordCategory.HARD) null else WordCategory.HARD
                        },
                        modifier = Modifier.weight(1f),
                    )
                    CategoryStatCard(
                        label = "নতুন",
                        count = uiState.categoryCounts[WordCategory.NEW] ?: 0,
                        category = WordCategory.NEW,
                        selected = selectedCategory == WordCategory.NEW,
                        onClick = {
                            selectedCategory = if (selectedCategory == WordCategory.NEW) null else WordCategory.NEW
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    CategoryStatCard(
                        label = "মধ্যম",
                        count = uiState.categoryCounts[WordCategory.MEDIUM] ?: 0,
                        category = WordCategory.MEDIUM,
                        selected = selectedCategory == WordCategory.MEDIUM,
                        onClick = {
                            selectedCategory = if (selectedCategory == WordCategory.MEDIUM) null else WordCategory.MEDIUM
                        },
                        modifier = Modifier.weight(1f),
                    )
                    CategoryStatCard(
                        label = "আয়ত্ত",
                        count = uiState.categoryCounts[WordCategory.MASTERED] ?: 0,
                        category = WordCategory.MASTERED,
                        selected = selectedCategory == WordCategory.MASTERED,
                        onClick = {
                            selectedCategory = if (selectedCategory == WordCategory.MASTERED) null else WordCategory.MASTERED
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // Topic Filter Row
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "বিষয় অনুযায়ী ফিল্টার",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FilterChip(
                        selected = selectedTopicId == null,
                        onClick = { selectedTopicId = null },
                        label = { Text("সব বিষয়") },
                    )
                    uiState.topics.forEach { t ->
                        FilterChip(
                            selected = selectedTopicId == t.id,
                            onClick = {
                                selectedTopicId = if (selectedTopicId == t.id) null else t.id
                            },
                            label = { Text(t.titleBn) },
                        )
                    }
                }
            }
        }

        // Primary Start CTA
        item {
            Button(
                onClick = { onStartReview(selectedTopicId, selectedCategory, 12) },
                enabled = matchingCount > 0,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("start_review_session_button"),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            ) {
                Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (matchingCount > 0) "রিভিউ শুরু করুন (${matchingCount}টি শব্দ)" else "এই ফিল্টারে কোনো শব্দ নেই",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun MixLegendItem(
    label: String,
    color: androidx.compose.ui.graphics.Color,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(color, CircleShape)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun CategoryStatCard(
    label: String,
    count: Int,
    category: WordCategory,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val fg = SalatThemeExtras.colors.fgFor(category)
    val bg = SalatThemeExtras.colors.bgFor(category)
    Surface(
        onClick = onClick,
        modifier = modifier.testTag("review_cat_${category.name.lowercase()}"),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) bg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) fg else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
            )
            Text(
                text = "$count",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
