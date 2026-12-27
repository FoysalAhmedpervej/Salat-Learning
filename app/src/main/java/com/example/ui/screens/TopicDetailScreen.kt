package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.TopicEntity
import com.example.data.local.WordEntity
import com.example.data.local.WordGrammarLinkEntity
import com.example.data.local.WordProgressEntity
import com.example.data.model.TopicDetailJson
import com.example.data.model.VerseJson
import com.example.ui.components.ArabicText
import com.example.ui.components.AudioReadyCard
import com.example.ui.components.BanglaScaledText
import com.example.ui.components.PostureIllustration
import com.example.ui.components.VerificationBadge
import com.example.ui.components.WordCard
import com.example.ui.components.WordDetailBottomSheet
import com.example.ui.components.postureLabelBn
import com.example.ui.theme.SalatThemeExtras

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun TopicDetailScreen(
    topic: TopicEntity,
    detail: TopicDetailJson?,
    words: List<WordEntity>,
    progressMap: Map<String, WordProgressEntity>,
    bookmarkedWordIds: Set<String>,
    isTopicBookmarked: Boolean,
    audioEnabled: Boolean,
    allGrammarLessons: List<GrammarLessonEntity> = emptyList(),
    wordGrammarLinks: List<WordGrammarLinkEntity> = emptyList(),
    onOpenGrammarLesson: (GrammarLessonEntity) -> Unit = {},
    onBack: () -> Unit,
    onToggleTopicBookmark: () -> Unit,
    onToggleWordBookmark: (WordEntity) -> Unit,
    onStartQuiz: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedWord by remember { mutableStateOf<WordEntity?>(null) }
    val expandedRevision = remember { mutableStateMapOf<Int, Boolean>() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = topic.titleBn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                        )
                        Text(
                            text = topic.sourceRef,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("topic_back_button"),
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "ফিরে যান",
                        )
                    }
                },
                actions = {
                    IconButton(
                        onClick = onToggleTopicBookmark,
                        modifier = Modifier.testTag("topic_bookmark_button"),
                    ) {
                        Icon(
                            imageVector = if (isTopicBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isTopicBookmarked) "সংরক্ষণ সরান" else "বিষয় সংরক্ষণ করুন",
                            tint = if (isTopicBookmarked) SalatThemeExtras.colors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        val wordsById = remember(words) { words.associateBy { it.id } }
        val easyWords = remember(words) { words.filter { it.level == "easy" } }
        val mediumWords = remember(words) { words.filter { it.level == "medium" } }
        val advancedWords = remember(words) { words.filter { it.level == "advanced" } }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Section 1: Simple Bangla explanation + source + posture illustration
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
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
                            VerificationBadge(status = detail.verificationStatus)
                            Text(
                                text = postureLabelBn(detail.postureKey),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        ArabicText(
                            text = detail.titleAr,
                            baseSize = 28.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        PostureIllustration(
                            postureKey = detail.postureKey,
                            aspectRatio = 16f / 9f,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        BanglaScaledText(
                            text = detail.introBn,
                            baseSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )

                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                        ) {
                            Text(
                                text = "সূত্র: ${detail.introSource}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }

            // Optional audio player bar
            item {
                AudioReadyCard(
                    attribution = detail.audioAttribution,
                    enabled = audioEnabled,
                )
            }

            // Sections 2, 3, 4: Words in two left-aligned columns (1 col on very narrow screens)
            // grouped Easy / Medium / Advanced, each followed by a short grammar card
            item {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "শব্দার্থ ও মূল অক্ষর",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = "যেকোনো শব্দে ট্যাপ করলে মূল, ব্যাকরণ ও কুরআনের অন্য উদাহরণ দেখবেন",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            if (easyWords.isNotEmpty()) {
                item {
                    WordGroupSection(
                        title = "সহজ শব্দসমূহ",
                        words = easyWords,
                        progressMap = progressMap,
                        grammarNote = detail.grammarNotes.easy,
                        onWordClick = { selectedWord = it },
                    )
                }
            }

            if (mediumWords.isNotEmpty()) {
                item {
                    WordGroupSection(
                        title = "মধ্যম শব্দসমূহ",
                        words = mediumWords,
                        progressMap = progressMap,
                        grammarNote = detail.grammarNotes.medium,
                        onWordClick = { selectedWord = it },
                    )
                }
            }

            if (advancedWords.isNotEmpty()) {
                item {
                    WordGroupSection(
                        title = "উন্নত শব্দসমূহ",
                        words = advancedWords,
                        progressMap = progressMap,
                        grammarNote = detail.grammarNotes.advanced,
                        onWordClick = { selectedWord = it },
                    )
                }
            }

            // Section 5: Full dua / surah with harakat & tappable words + full Bangla meaning
            item {
                FullTextSection(
                    verses = detail.verses,
                    wordsById = wordsById,
                    onWordClick = { selectedWord = it },
                )
            }

            // Section 6: One extra dua and one story with sources
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.48f),
                    border = BorderStroke(1.dp, SalatThemeExtras.colors.goldAccent.copy(alpha = 0.35f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.MenuBook,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "অতিরিক্ত দোয়া",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                                )
                            }
                            VerificationBadge(status = detail.extraDua.verificationStatus)
                        }
                        Text(
                            text = detail.extraDua.titleBn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (detail.extraDua.arabic.isNotBlank() && detail.extraDua.arabic != "—") {
                            ArabicText(
                                text = detail.extraDua.arabic,
                                baseSize = 23.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth(),
                                textAlign = TextAlign.Start,
                            )
                        }
                        BanglaScaledText(
                            text = detail.extraDua.meaningBn,
                            baseSize = 14.sp,
                        )
                        Text(
                            text = "সূত্র: ${detail.extraDua.source}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            item {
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
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AutoStories,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(
                                    text = "প্রেক্ষাপট ও গল্প",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                            VerificationBadge(status = detail.story.verificationStatus)
                        }
                        Text(
                            text = detail.story.titleBn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        BanglaScaledText(
                            text = detail.story.bodyBn,
                            baseSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "সূত্র: ${detail.story.source}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // Section 7: Quick revision + Start Quiz
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "দ্রুত রিভিশন",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    detail.quickRevision.forEachIndexed { idx, rev ->
                        val isOpen = expandedRevision[idx] == true
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { expandedRevision[idx] = !isOpen },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = rev.promptBn,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier.weight(1f),
                                    )
                                    Icon(
                                        imageVector = if (isOpen) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                        contentDescription = if (isOpen) "লুকান" else "উত্তর দেখুন",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                AnimatedVisibility(visible = isOpen) {
                                    Column {
                                        Spacer(Modifier.height(8.dp))
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                                        Spacer(Modifier.height(8.dp))
                                        Text(
                                            text = rev.answerBn,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(4.dp))
                Button(
                    onClick = onStartQuiz,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("start_topic_quiz_button"),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                    ),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Quiz,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "এই বিষয়ের কুইজ শুরু করুন",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    )
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    selectedWord?.let { word ->
        val linkedLessons = remember(word.id, wordGrammarLinks, allGrammarLessons) {
            val ids = wordGrammarLinks.filter { it.wordId == word.id }.map { it.lessonId }.toSet()
            allGrammarLessons.filter { it.id in ids }
        }
        WordDetailBottomSheet(
            word = word,
            progress = progressMap[word.id],
            isBookmarked = word.id in bookmarkedWordIds,
            linkedGrammarLessons = linkedLessons,
            onOpenGrammarLesson = { lesson ->
                selectedWord = null
                onOpenGrammarLesson(lesson)
            },
            onToggleBookmark = { onToggleWordBookmark(word) },
            onDismiss = { selectedWord = null },
        )
    }
}

@Composable
private fun WordGroupSection(
    title: String,
    words: List<WordEntity>,
    progressMap: Map<String, WordProgressEntity>,
    grammarNote: String,
    onWordClick: (WordEntity) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "$title (${words.size})",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
        )

        // Two left-aligned columns, collapsing to 1 column on very narrow screens (< 330.dp)
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val useSingleColumn = maxWidth < 330.dp
            if (useSingleColumn) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    words.forEach { w ->
                        WordCard(
                            word = w,
                            progress = progressMap[w.id],
                            onClick = { onWordClick(w) },
                        )
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    words.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            WordCard(
                                word = pair[0],
                                progress = progressMap[pair[0].id],
                                onClick = { onWordClick(pair[0]) },
                                modifier = Modifier.weight(1f),
                            )
                            if (pair.size > 1) {
                                WordCard(
                                    word = pair[1],
                                    progress = progressMap[pair[1].id],
                                    onClick = { onWordClick(pair[1]) },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Short grammar note after each word group
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Lightbulb,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(18.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "সংক্ষিপ্ত ব্যাকরণ নোট",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                    BanglaScaledText(
                        text = grammarNote,
                        baseSize = 13.5.sp,
                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FullTextSection(
    verses: List<VerseJson>,
    wordsById: Map<String, WordEntity>,
    onWordClick: (WordEntity) -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column {
                Text(
                    text = "পূর্ণ পাঠ (হরকতসহ ও ট্যাপযোগ্য শব্দ)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "নিচের যেকোনো শব্দ-চিপে ট্যাপ করে সরাসরি অর্থ ও মূল দেখুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            verses.forEachIndexed { idx, verse ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = "অংশ ${verse.index}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                            )
                        }
                        Text(
                            text = verse.sourceRef,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }

                    // Full harakat Arabic line
                    ArabicText(
                        text = verse.arabic,
                        baseSize = 26.sp,
                        lineHeightMultiplier = 1.75f,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Start,
                    )

                    // Tappable word chips in RTL order
                    val tappableWords = verse.wordIds.mapNotNull { wordsById[it] }
                    if (tappableWords.isNotEmpty()) {
                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                tappableWords.forEach { w ->
                                    Surface(
                                        modifier = Modifier.clickable { onWordClick(w) },
                                        shape = RoundedCornerShape(10.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                                        border = BorderStroke(
                                            1.dp,
                                            MaterialTheme.colorScheme.primary.copy(alpha = 0.2f),
                                        ),
                                    ) {
                                        ArabicText(
                                            text = w.arabic,
                                            baseSize = 18.sp,
                                            lineHeightMultiplier = 1.3f,
                                            color = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }

                    BanglaScaledText(
                        text = verse.meaningBn,
                        baseSize = 14.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }

                if (idx < verses.lastIndex) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
                }
            }
        }
    }
}
