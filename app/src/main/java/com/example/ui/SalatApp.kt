package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoStories
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.ImportContacts
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.ImportContacts
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Quiz
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.TopicEntity
import com.example.ui.screens.BookScreen
import com.example.ui.screens.BookmarksAndSearchScreen
import com.example.ui.screens.GrammarDetailScreen
import com.example.ui.screens.GrammarHubScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.QuizScreen
import com.example.ui.screens.ReviewHubScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.TopicDetailScreen
import com.example.ui.screens.TopicsScreen
import com.example.ui.theme.SalatArabicTheme

private enum class SalatTab(
    val labelBn: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
) {
    TOPICS("বিষয়", Icons.Rounded.MenuBook, Icons.Outlined.MenuBook, "nav_topics"),
    GRAMMAR("ব্যাকরণ", Icons.Rounded.AutoStories, Icons.Outlined.AutoStories, "nav_grammar"),
    BOOK("বই", Icons.Rounded.ImportContacts, Icons.Outlined.ImportContacts, "nav_book"),
    REVIEW("রিভিউ", Icons.Rounded.Quiz, Icons.Outlined.Quiz, "nav_review"),
    PROGRESS("অগ্রগতি", Icons.Rounded.BarChart, Icons.Outlined.BarChart, "nav_progress"),
    SETTINGS("সেটিংস", Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
}

@Composable
fun SalatApp(viewModel: SalatViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val topicDetail by viewModel.selectedTopicDetail.collectAsStateWithLifecycle()
    val grammarDetail by viewModel.selectedGrammarDetail.collectAsStateWithLifecycle()
    val quizState by viewModel.quizState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val themePrefs by viewModel.themePrefs.collectAsStateWithLifecycle()
    val bookContent by viewModel.bookContent.collectAsStateWithLifecycle()
    val bookReadingState by viewModel.bookReadingState.collectAsStateWithLifecycle()
    val bookBookmarks by viewModel.bookBookmarks.collectAsStateWithLifecycle()
    val bookAnnotations by viewModel.bookAnnotations.collectAsStateWithLifecycle()

    var currentTab by remember { mutableStateOf(SalatTab.TOPICS) }
    var activeTopic by remember { mutableStateOf<TopicEntity?>(null) }
    var activeGrammarLesson by remember { mutableStateOf<GrammarLessonEntity?>(null) }
    var showSavedAndSearch by remember { mutableStateOf(false) }

    LaunchedEffect(currentTab, uiState.isSeeding, uiState.topics.size, uiState.words.size) {
        if (currentTab == SalatTab.BOOK && !uiState.isSeeding) {
            viewModel.ensureBookLoaded()
        }
    }

    SalatArabicTheme(
        themePrefs = themePrefs,
        arabicFontScale = uiState.settings.arabicFontScale,
        banglaFontScale = uiState.settings.banglaFontScale,
    ) {
        if (uiState.isSeeding && uiState.topics.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@SalatArabicTheme
        }

        // Full-screen quiz flow
        if (quizState.active) {
            QuizScreen(
                state = quizState,
                onAnswer = viewModel::answerCurrentQuestion,
                onNext = viewModel::nextQuestion,
                onAppPaused = viewModel::onAppPaused,
                onClose = viewModel::closeQuiz,
            )
            return@SalatArabicTheme
        }

        // Full-screen Grammar Lesson Detail
        val openGrammar = activeGrammarLesson
        if (openGrammar != null) {
            val bookmarkedWordIds = remember(uiState.bookmarks) {
                uiState.bookmarks.filter { it.itemType == "word" }.map { it.itemId }.toSet()
            }
            val isLessonBookmarked = remember(uiState.bookmarks, openGrammar.id) {
                uiState.bookmarks.any { it.itemType == "grammar" && it.itemId == openGrammar.id }
            }
            GrammarDetailScreen(
                lessonEntity = openGrammar,
                detail = grammarDetail,
                progress = uiState.grammarProgressMap[openGrammar.id],
                allWords = uiState.words,
                wordProgressMap = uiState.progressMap,
                bookmarkedWordIds = bookmarkedWordIds,
                isBookmarked = isLessonBookmarked,
                allGrammarLessons = uiState.grammarLessons,
                wordGrammarLinks = uiState.wordGrammarLinks,
                onBack = {
                    activeGrammarLesson = null
                    viewModel.closeGrammarLesson()
                },
                onToggleBookmark = {
                    viewModel.toggleBookmark("grammar", openGrammar.id, isLessonBookmarked)
                },
                onToggleWordBookmark = { word ->
                    viewModel.toggleBookmark("word", word.id, word.id in bookmarkedWordIds)
                },
                onOpenGrammarLesson = { next ->
                    activeGrammarLesson = next
                    viewModel.openGrammarLesson(next.id)
                },
                onQuizCompleted = { results ->
                    viewModel.recordGrammarQuiz(openGrammar.id, results)
                },
            )
            return@SalatArabicTheme
        }

        // Full-screen Topic Detail
        val openTopic = activeTopic
        if (openTopic != null) {
            val bookmarkedWordIds = remember(uiState.bookmarks) {
                uiState.bookmarks.filter { it.itemType == "word" }.map { it.itemId }.toSet()
            }
            val isTopicBookmarked = remember(uiState.bookmarks, openTopic.id) {
                uiState.bookmarks.any { it.itemType == "topic" && it.itemId == openTopic.id }
            }
            val topicWords = remember(uiState.words, openTopic.id) {
                uiState.words.filter { it.topicId == openTopic.id }
            }
            TopicDetailScreen(
                topic = openTopic,
                detail = topicDetail,
                words = topicWords,
                progressMap = uiState.progressMap,
                bookmarkedWordIds = bookmarkedWordIds,
                isTopicBookmarked = isTopicBookmarked,
                audioEnabled = uiState.settings.audioEnabled,
                allGrammarLessons = uiState.grammarLessons,
                wordGrammarLinks = uiState.wordGrammarLinks,
                onOpenGrammarLesson = { lesson ->
                    activeTopic = null
                    viewModel.clearSelectedTopic()
                    activeGrammarLesson = lesson
                    viewModel.openGrammarLesson(lesson.id)
                },
                onBack = {
                    activeTopic = null
                    viewModel.clearSelectedTopic()
                },
                onToggleTopicBookmark = {
                    viewModel.toggleBookmark("topic", openTopic.id, isTopicBookmarked)
                },
                onToggleWordBookmark = { word ->
                    viewModel.toggleBookmark("word", word.id, word.id in bookmarkedWordIds)
                },
                onStartQuiz = {
                    viewModel.startTopicQuiz(openTopic)
                },
            )
            return@SalatArabicTheme
        }

        // Global Search & Bookmarks overlay screen
        if (showSavedAndSearch) {
            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                containerColor = MaterialTheme.colorScheme.background,
            ) { innerPadding ->
                BookmarksAndSearchScreen(
                    uiState = uiState,
                    onOpenTopic = { topic ->
                        showSavedAndSearch = false
                        activeTopic = topic
                        viewModel.openTopic(topic)
                    },
                    onOpenGrammarLesson = { lesson ->
                        showSavedAndSearch = false
                        activeGrammarLesson = lesson
                        viewModel.openGrammarLesson(lesson.id)
                    },
                    onToggleBookmark = viewModel::toggleBookmark,
                    onBack = { showSavedAndSearch = false },
                    modifier = Modifier.padding(innerPadding),
                )
            }
            return@SalatArabicTheme
        }

        // Adaptive shell: NavigationBar on compact width, NavigationRail on expanded width
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            val contentSlot: @Composable (Modifier) -> Unit = { mod ->
                Box(
                    modifier = mod.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    val innerMod = Modifier.widthIn(max = 720.dp)
                    when (currentTab) {
                        SalatTab.TOPICS -> TopicsScreen(
                            uiState = uiState,
                            searchQuery = searchQuery,
                            onSearchChange = viewModel::updateSearchQuery,
                            onOpenTopic = { topic ->
                                activeTopic = topic
                                viewModel.openTopic(topic)
                            },
                            onToggleTopicBookmark = { topic, isSaved ->
                                viewModel.toggleBookmark("topic", topic.id, isSaved)
                            },
                            onStartQuickReview = { currentTab = SalatTab.REVIEW },
                            onOpenSearchBookmarks = { showSavedAndSearch = true },
                            modifier = innerMod,
                        )
                        SalatTab.GRAMMAR -> GrammarHubScreen(
                            uiState = uiState,
                            onOpenLesson = { lesson ->
                                activeGrammarLesson = lesson
                                viewModel.openGrammarLesson(lesson.id)
                            },
                            onToggleBookmark = { lesson, isSaved ->
                                viewModel.toggleBookmark("grammar", lesson.id, isSaved)
                            },
                            onOpenSearchBookmarks = { showSavedAndSearch = true },
                            modifier = innerMod,
                        )
                        SalatTab.BOOK -> {
                            val bookmarkedWordIds = remember(uiState.bookmarks) {
                                uiState.bookmarks.filter { it.itemType == "word" }.map { it.itemId }.toSet()
                            }
                            BookScreen(
                                chapters = bookContent.first,
                                blocks = bookContent.second,
                                readingState = bookReadingState,
                                bookmarks = bookBookmarks,
                                annotations = bookAnnotations,
                                wordProgressMap = uiState.progressMap,
                                bookmarkedWordIds = bookmarkedWordIds,
                                allGrammarLessons = uiState.grammarLessons,
                                wordGrammarLinks = uiState.wordGrammarLinks,
                                onUpdateReadingState = viewModel::updateBookReadingState,
                                onToggleBookBookmark = viewModel::toggleBookBookmark,
                                onSaveAnnotation = viewModel::saveBookAnnotation,
                                onDeleteAnnotation = viewModel::deleteBookAnnotation,
                                onToggleWordBookmark = { word ->
                                    viewModel.toggleBookmark("word", word.id, word.id in bookmarkedWordIds)
                                },
                                onOpenGrammarLesson = { lesson ->
                                    activeGrammarLesson = lesson
                                    viewModel.openGrammarLesson(lesson.id)
                                },
                                modifier = innerMod,
                            )
                        }
                        SalatTab.REVIEW -> ReviewHubScreen(
                            uiState = uiState,
                            onStartReview = { topicId, category, count ->
                                viewModel.startReviewQuiz(topicId, category, count)
                            },
                            modifier = innerMod,
                        )
                        SalatTab.PROGRESS -> ProgressScreen(
                            uiState = uiState,
                            onToggleWordBookmark = { word, isSaved ->
                                viewModel.toggleBookmark("word", word.id, isSaved)
                            },
                            onOpenGrammarLesson = { lesson ->
                                activeGrammarLesson = lesson
                                viewModel.openGrammarLesson(lesson.id)
                            },
                            modifier = innerMod,
                        )
                        SalatTab.SETTINGS -> SettingsScreen(
                            settings = uiState.settings,
                            themePrefs = themePrefs,
                            onSelectThemeMode = viewModel::setThemeMode,
                            onSelectLightPreset = viewModel::setLightThemePreset,
                            onSelectDarkPreset = viewModel::setDarkThemePreset,
                            onSaveCustomTheme = viewModel::saveCustomTheme,
                            onResetCustomTheme = viewModel::resetCustomTheme,
                            onSaveSettings = viewModel::updateSettings,
                            onResetProgress = viewModel::resetProgress,
                            modifier = innerMod,
                        )
                    }
                }
            }

            if (useRail) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .windowInsetsPadding(WindowInsets.safeDrawing),
                ) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        SalatTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.labelBn,
                                    )
                                },
                                label = {
                                    Text(text = tab.labelBn, style = MaterialTheme.typography.labelSmall)
                                },
                                modifier = Modifier.testTag(tab.tag),
                            )
                        }
                    }
                    contentSlot(Modifier.weight(1f))
                }
            } else {
                Scaffold(
                    contentWindowInsets = WindowInsets.safeDrawing,
                    containerColor = MaterialTheme.colorScheme.background,
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            windowInsets = WindowInsets.navigationBars,
                        ) {
                            SalatTab.entries.forEach { tab ->
                                val selected = currentTab == tab
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { currentTab = tab },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelBn,
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.labelBn,
                                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    modifier = Modifier.testTag(tab.tag),
                                )
                            }
                        }
                    },
                ) { innerPadding ->
                    contentSlot(Modifier.padding(innerPadding))
                }
            }
        }
    }
}
