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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForwardIos
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.WifiOff
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.TopicEntity
import com.example.domain.WordCategory
import com.example.ui.MainUiState
import com.example.ui.TopicMasterySummary
import com.example.ui.components.ArabicText
import com.example.ui.components.PostureIllustration
import com.example.ui.components.VerificationBadge
import com.example.ui.theme.SalatThemeExtras

@Composable
fun TopicsScreen(
    uiState: MainUiState,
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onOpenTopic: (TopicEntity) -> Unit,
    onToggleTopicBookmark: (TopicEntity, Boolean) -> Unit,
    onStartQuickReview: () -> Unit,
    onOpenSearchBookmarks: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var sectionFilter by remember { mutableStateOf("all") } // "all" | "salat" | "surah"
    val bookmarkedTopicIds = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.itemType == "topic" }.map { it.itemId }.toSet()
    }

    val filteredMasteries = remember(uiState.topicMasteries, sectionFilter, searchQuery) {
        val q = searchQuery.trim().lowercase()
        uiState.topicMasteries.filter { summary ->
            val matchesSection = sectionFilter == "all" || summary.topic.section == sectionFilter
            val matchesSearch = q.isEmpty() ||
                summary.topic.titleBn.lowercase().contains(q) ||
                summary.topic.titleAr.contains(q) ||
                summary.topic.subtitleBn.lowercase().contains(q) ||
                summary.topic.sourceRef.lowercase().contains(q)
            matchesSection && matchesSearch
        }
    }

    val salatItems = remember(filteredMasteries) {
        filteredMasteries.filter { it.topic.section == "salat" }
    }
    val surahItems = remember(filteredMasteries) {
        filteredMasteries.filter { it.topic.section == "surah" }
    }

    val masteredCount = uiState.categoryCounts[WordCategory.MASTERED] ?: 0
    val totalWords = uiState.words.size.coerceAtLeast(1)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Editorial modest header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "সালাত আরবি",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "নিজের গতিতে সালাতের অর্থ বুঝুন",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    IconButton(
                        onClick = onOpenSearchBookmarks,
                        modifier = Modifier.testTag("topics_open_saved_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = "সংরক্ষিত ও অনুসন্ধান",
                            tint = SalatThemeExtras.colors.goldAccent,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.WifiOff,
                                contentDescription = "সম্পূর্ণ অফলাইন",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "অফলাইন",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }

        // Calm summary hero card with posture sequence infographic
        item {
            val primaryColor = MaterialTheme.colorScheme.primary
            val deepTint = primaryColor.copy(alpha = 0.88f)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = primaryColor,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(primaryColor, deepTint)
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "সালাতের যাত্রা",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f),
                                )
                                Spacer(Modifier.height(2.dp))
                                Text(
                                    text = "মোট ${uiState.words.size}টি শব্দের মধ্যে ${masteredCount}টি আয়ত্ত",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                )
                            }
                            Surface(
                                modifier = Modifier
                                    .clickable(onClick = onStartQuickReview)
                                    .testTag("hero_review_button"),
                                shape = RoundedCornerShape(999.dp),
                                color = SalatThemeExtras.colors.goldAccent,
                            ) {
                                Text(
                                    text = "রিভিউ (${uiState.dueReviewCount})",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = MaterialTheme.colorScheme.surface,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                )
                            }
                        }

                        LinearProgressIndicator(
                            progress = { masteredCount.toFloat() / totalWords.toFloat() },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = SalatThemeExtras.colors.goldAccent,
                            trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f),
                        )

                        // Calm 4-posture sequence mini infographic
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PostureMiniTile("qiyam", "কিয়াম", Modifier.weight(1f))
                            PostureMiniTile("ruku", "রুকু", Modifier.weight(1f))
                            PostureMiniTile("sujud", "সিজদা", Modifier.weight(1f))
                            PostureMiniTile("jalsa", "বৈঠক", Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        // Search bar
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = {
                    Text(
                        text = "বিষয় বা সূরা খুঁজুন…",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = "খুঁজুন",
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "মুছে ফেলুন")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.7f),
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("topics_search_input"),
            )
        }

        // Filter chips (no day locks, open access!)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                listOf(
                    "all" to "সব বিষয় (${uiState.topics.size})",
                    "salat" to "সালাতের দোয়া",
                    "surah" to "ছোট সূরা",
                ).forEach { (key, label) ->
                    FilterChip(
                        selected = sectionFilter == key,
                        onClick = { sectionFilter = key },
                        label = {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        ),
                        modifier = Modifier.testTag("filter_chip_$key"),
                    )
                }
            }
        }

        if (salatItems.isNotEmpty()) {
            item {
                SectionHeaderRow(
                    title = "সালাতের দোয়া ও তাসবিহ",
                    subtitle = "যেকোনো বিষয় সরাসরি খুলে পড়া শুরু করুন",
                )
            }
            items(salatItems, key = { it.topic.id }) { summary ->
                TopicCard(
                    summary = summary,
                    isBookmarked = summary.topic.id in bookmarkedTopicIds,
                    onClick = { onOpenTopic(summary.topic) },
                    onToggleBookmark = {
                        onToggleTopicBookmark(summary.topic, summary.topic.id in bookmarkedTopicIds)
                    },
                )
            }
        }

        if (surahItems.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                SectionHeaderRow(
                    title = "ছোট সূরাসমূহ",
                    subtitle = "তানজিল উসমানি পাঠ অনুসারে সাজানো",
                )
            }
            items(surahItems, key = { it.topic.id }) { summary ->
                TopicCard(
                    summary = summary,
                    isBookmarked = summary.topic.id in bookmarkedTopicIds,
                    onClick = { onOpenTopic(summary.topic) },
                    onToggleBookmark = {
                        onToggleTopicBookmark(summary.topic, summary.topic.id in bookmarkedTopicIds)
                    },
                )
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }
}

@Composable
private fun PostureMiniTile(
    postureKey: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
        ) {
            PostureIllustration(
                postureKey = postureKey,
                aspectRatio = 1f,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(3.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
            maxLines = 1,
        )
    }
}

@Composable
private fun SectionHeaderRow(
    title: String,
    subtitle: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 2.dp),
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun TopicCard(
    summary: TopicMasterySummary,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val topic = summary.topic
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("topic_card_${topic.id}"),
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
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                ) {
                    PostureIllustration(
                        postureKey = topic.postureKey,
                        aspectRatio = 1f,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    ArabicText(
                        text = topic.titleAr,
                        baseSize = 20.sp,
                        lineHeightMultiplier = 1.35f,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )
                    Text(
                        text = topic.titleBn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = topic.subtitleBn,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                VerificationBadge(status = topic.verificationStatus)
                Text(
                    text = "${summary.masteredWords}/${summary.totalWords} আয়ত্ত",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            LinearProgressIndicator(
                progress = { summary.masteryFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )
        }
    }
}
