package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.TopicEntity
import com.example.data.local.WordEntity
import com.example.domain.WordCategory
import com.example.ui.MainUiState
import com.example.ui.components.ArabicText
import com.example.ui.components.CategoryBadge
import com.example.ui.components.WordDetailBottomSheet
import com.example.ui.theme.SalatThemeExtras

@Composable
fun BookmarksAndSearchScreen(
    uiState: MainUiState,
    onOpenTopic: (TopicEntity) -> Unit,
    onOpenGrammarLesson: (GrammarLessonEntity) -> Unit,
    onToggleBookmark: (String, String, Boolean) -> Unit,
    onBack: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    if (onBack != null) {
        BackHandler(onBack = onBack)
    }

    var query by remember { mutableStateOf("") }
    var tab by remember { mutableStateOf("words") } // "words" | "topics" | "grammar"
    var selectedWord by remember { mutableStateOf<WordEntity?>(null) }

    val bookmarkedWordIds = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.itemType == "word" }.map { it.itemId }.toSet()
    }
    val bookmarkedTopicIds = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.itemType == "topic" }.map { it.itemId }.toSet()
    }
    val bookmarkedGrammarIds = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.itemType == "grammar" }.map { it.itemId }.toSet()
    }

    val wordSearchResults = remember(uiState.words, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else uiState.words.filter {
            it.arabic.contains(q) ||
                it.meaningBn.lowercase().contains(q) ||
                it.transliterationBn.lowercase().contains(q) ||
                it.root.contains(q)
        }
    }

    val grammarSearchResults = remember(uiState.grammarLessons, query) {
        val q = query.trim().lowercase()
        if (q.isEmpty()) emptyList()
        else uiState.grammarLessons.filter {
            it.titleBn.lowercase().contains(q) ||
                it.titleAr.contains(q) ||
                it.summaryBn.lowercase().contains(q) ||
                it.level.lowercase().contains(q)
        }
    }

    val savedWords = remember(uiState.words, bookmarkedWordIds) {
        uiState.words.filter { it.id in bookmarkedWordIds }
    }
    val savedTopics = remember(uiState.topics, bookmarkedTopicIds) {
        uiState.topics.filter { it.id in bookmarkedTopicIds }
    }
    val savedGrammar = remember(uiState.grammarLessons, bookmarkedGrammarIds) {
        uiState.grammarLessons.filter { it.id in bookmarkedGrammarIds }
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("saved_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান")
                    }
                }
                Column {
                    Text(
                        text = "সংরক্ষিত ও অনুসন্ধান",
                        style = MaterialTheme.typography.headlineLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "শব্দ, বিষয়, মূল অক্ষর ও ব্যাকরণ পাঠ অফলাইনে খুঁজুন",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("শব্দ, অর্থ, মূল বা ব্যাকরণ লিখুন…") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = "খুঁজুন") },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = "মুছে ফেলুন")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("global_word_search_input"),
            )
        }

        if (query.isNotBlank()) {
            if (grammarSearchResults.isNotEmpty()) {
                item {
                    Text(
                        text = "ব্যাকরণ পাঠ (${grammarSearchResults.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                items(grammarSearchResults, key = { "gs_${it.id}" }) { lesson ->
                    val cat = uiState.grammarProgressMap[lesson.id]?.let { WordCategory.fromName(it.category) } ?: WordCategory.NEW
                    GrammarLessonCard(
                        lesson = lesson,
                        category = cat,
                        isBookmarked = lesson.id in bookmarkedGrammarIds,
                        onClick = { onOpenGrammarLesson(lesson) },
                        onToggleBookmark = { onToggleBookmark("grammar", lesson.id, lesson.id in bookmarkedGrammarIds) },
                    )
                }
            }

            item {
                Text(
                    text = "খুঁজে পাওয়া শব্দ (${wordSearchResults.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            if (wordSearchResults.isEmpty() && grammarSearchResults.isEmpty()) {
                item {
                    EmptyHintCard(
                        title = "কোনো ফলাফল মেলেনি",
                        subtitle = "অন্য বাংলা অর্থ, আরবি বানান, মূল অক্ষর বা ব্যাকরণ নাম দিয়ে চেষ্টা করুন।",
                    )
                }
            } else {
                items(wordSearchResults, key = { it.id }) { word ->
                    WordListRow(
                        word = word,
                        category = uiState.progressMap[word.id]?.let { WordCategory.fromName(it.category) } ?: WordCategory.NEW,
                        isBookmarked = word.id in bookmarkedWordIds,
                        onClick = { selectedWord = word },
                        onToggleBookmark = { onToggleBookmark("word", word.id, word.id in bookmarkedWordIds) },
                    )
                }
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = tab == "words",
                        onClick = { tab = "words" },
                        label = { Text("শব্দ (${savedWords.size})") },
                    )
                    FilterChip(
                        selected = tab == "topics",
                        onClick = { tab = "topics" },
                        label = { Text("বিষয় (${savedTopics.size})") },
                    )
                    FilterChip(
                        selected = tab == "grammar",
                        onClick = { tab = "grammar" },
                        label = { Text("ব্যাকরণ (${savedGrammar.size})") },
                    )
                }
            }

            when (tab) {
                "words" -> {
                    if (savedWords.isEmpty()) {
                        item {
                            EmptyHintCard(
                                title = "এখনো কোনো শব্দ সংরক্ষিত হয়নি",
                                subtitle = "পাঠের ভেতর যেকোনো শব্দে ট্যাপ করে বুকমার্ক আইকনে চাপ দিন।",
                            )
                        }
                    } else {
                        items(savedWords, key = { it.id }) { word ->
                            WordListRow(
                                word = word,
                                category = uiState.progressMap[word.id]?.let { WordCategory.fromName(it.category) } ?: WordCategory.NEW,
                                isBookmarked = true,
                                onClick = { selectedWord = word },
                                onToggleBookmark = { onToggleBookmark("word", word.id, true) },
                            )
                        }
                    }
                }
                "topics" -> {
                    if (savedTopics.isEmpty()) {
                        item {
                            EmptyHintCard(
                                title = "এখনো কোনো বিষয় সংরক্ষিত হয়নি",
                                subtitle = "বিষয়ের তালিকায় বুকমার্ক আইকনে চাপ দিলে এখানে জমা থাকবে।",
                            )
                        }
                    } else {
                        items(savedTopics, key = { it.id }) { topic ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenTopic(topic) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        ArabicText(
                                            text = topic.titleAr,
                                            baseSize = 20.sp,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = topic.titleBn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        )
                                        Text(
                                            text = topic.sourceRef,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    IconButton(onClick = { onToggleBookmark("topic", topic.id, true) }) {
                                        Icon(
                                            imageVector = Icons.Rounded.Bookmark,
                                            contentDescription = "সংরক্ষণ সরান",
                                            tint = SalatThemeExtras.colors.goldAccent,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (savedGrammar.isEmpty()) {
                        item {
                            EmptyHintCard(
                                title = "এখনো কোনো ব্যাকরণ পাঠ সংরক্ষিত হয়নি",
                                subtitle = "ব্যাকরণ ট্যাবে যেকোনো পাঠে বুকমার্ক আইকনে চাপ দিন।",
                            )
                        }
                    } else {
                        items(savedGrammar, key = { it.id }) { lesson ->
                            val cat = uiState.grammarProgressMap[lesson.id]?.let { WordCategory.fromName(it.category) } ?: WordCategory.NEW
                            GrammarLessonCard(
                                lesson = lesson,
                                category = cat,
                                isBookmarked = true,
                                onClick = { onOpenGrammarLesson(lesson) },
                                onToggleBookmark = { onToggleBookmark("grammar", lesson.id, true) },
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    selectedWord?.let { w ->
        val linkedLessons = remember(w.id, uiState.wordGrammarLinks, uiState.grammarLessons) {
            val ids = uiState.wordGrammarLinks.filter { it.wordId == w.id }.map { it.lessonId }.toSet()
            uiState.grammarLessons.filter { it.id in ids }
        }
        WordDetailBottomSheet(
            word = w,
            progress = uiState.progressMap[w.id],
            isBookmarked = w.id in bookmarkedWordIds,
            linkedGrammarLessons = linkedLessons,
            onOpenGrammarLesson = { lesson ->
                selectedWord = null
                onOpenGrammarLesson(lesson)
            },
            onToggleBookmark = { onToggleBookmark("word", w.id, w.id in bookmarkedWordIds) },
            onDismiss = { selectedWord = null },
        )
    }
}

@Composable
private fun WordListRow(
    word: WordEntity,
    category: WordCategory,
    isBookmarked: Boolean,
    onClick: () -> Unit,
    onToggleBookmark: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                ArabicText(
                    text = word.arabic,
                    baseSize = 22.sp,
                    lineHeightMultiplier = 1.4f,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = word.meaningBn,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "মূল: ${word.root}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    CategoryBadge(category = category)
                }
            }
            IconButton(onClick = onToggleBookmark) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "সংরক্ষণ সরান" else "সংরক্ষণ করুন",
                    tint = if (isBookmarked) SalatThemeExtras.colors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyHintCard(
    title: String,
    subtitle: String,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.BookmarkBorder,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
