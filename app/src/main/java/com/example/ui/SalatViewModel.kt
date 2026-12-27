package com.example.ui

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppSettingsEntity
import com.example.data.local.AttemptLogEntity
import com.example.data.local.BookAnnotationEntity
import com.example.data.local.BookBookmarkEntity
import com.example.data.local.BookReadingStateEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.ContentAssetLoader
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.GrammarProgressEntity
import com.example.data.local.SalatDatabase
import com.example.data.local.TopicEntity
import com.example.data.local.WordEntity
import com.example.data.local.WordGrammarLinkEntity
import com.example.data.local.WordProgressEntity
import com.example.data.model.GrammarLessonJson
import com.example.data.model.TopicDetailJson
import com.example.data.preferences.ThemePreferencesRepository
import com.example.data.preferences.themeDataStore
import com.example.data.repository.SalatRepository
import com.example.domain.BookBlock
import com.example.domain.BookChapterMeta
import com.example.domain.BookContentBuilder
import com.example.domain.CategoryEngine
import com.example.domain.QuizQuestion
import com.example.domain.WordCategory
import com.example.ui.theme.CustomThemeConfig
import com.example.ui.theme.DarkThemePreset
import com.example.ui.theme.LightThemePreset
import com.example.ui.theme.ThemePreferences
import com.example.ui.theme.ThemeSelectionMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizAttemptSummary(
    val word: WordEntity,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val ignoredBecausePaused: Boolean,
    val newCategory: WordCategory,
)

data class QuizSessionState(
    val active: Boolean = false,
    val titleBn: String = "",
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedOptionId: String? = null,
    val isAnswered: Boolean = false,
    val isCorrect: Boolean = false,
    val lastResponseTimeMs: Long = 0L,
    val lastAttemptIgnoredPaused: Boolean = false,
    val lastNewCategory: WordCategory? = null,
    val questionStartedElapsedMs: Long = 0L,
    val wasPausedDuringQuestion: Boolean = false,
    val results: List<QuizAttemptSummary> = emptyList(),
    val completed: Boolean = false,
) {
    val currentQuestion: QuizQuestion?
        get() = questions.getOrNull(currentIndex)
}

data class TopicMasterySummary(
    val topic: TopicEntity,
    val totalWords: Int,
    val learnedWords: Int,
    val masteredWords: Int,
    val mediumWords: Int,
    val hardWords: Int,
    val newWords: Int,
) {
    val masteryFraction: Float
        get() = if (totalWords == 0) 0f else masteredWords.toFloat() / totalWords.toFloat()
    val learnedFraction: Float
        get() = if (totalWords == 0) 0f else learnedWords.toFloat() / totalWords.toFloat()
}

data class GrammarLevelSummary(
    val level: String,
    val labelBn: String,
    val totalLessons: Int,
    val masteredCount: Int,
    val mediumCount: Int,
    val hardCount: Int,
) {
    val masteredFraction: Float
        get() = if (totalLessons == 0) 0f else masteredCount.toFloat() / totalLessons.toFloat()
}

data class MainUiState(
    val isSeeding: Boolean = true,
    val topics: List<TopicEntity> = emptyList(),
    val words: List<WordEntity> = emptyList(),
    val progressMap: Map<String, WordProgressEntity> = emptyMap(),
    val recentAttempts: List<AttemptLogEntity> = emptyList(),
    val bookmarks: List<BookmarkEntity> = emptyList(),
    val settings: AppSettingsEntity = AppSettingsEntity(),
    val categoryCounts: Map<WordCategory, Int> = emptyMap(),
    val dueReviewCount: Int = 0,
    val topicMasteries: List<TopicMasterySummary> = emptyList(),
    val weakestWords: List<Pair<WordEntity, WordProgressEntity>> = emptyList(),
    val grammarLessons: List<GrammarLessonEntity> = emptyList(),
    val grammarProgressMap: Map<String, GrammarProgressEntity> = emptyMap(),
    val wordGrammarLinks: List<WordGrammarLinkEntity> = emptyList(),
    val grammarLevelSummaries: List<GrammarLevelSummary> = emptyList(),
)

private data class CoreDataBundle(
    val topics: List<TopicEntity>,
    val words: List<WordEntity>,
    val progressList: List<WordProgressEntity>,
    val attempts: List<AttemptLogEntity>,
    val bookmarks: List<BookmarkEntity>,
)

private data class GrammarDataBundle(
    val lessons: List<GrammarLessonEntity>,
    val progress: List<GrammarProgressEntity>,
    val links: List<WordGrammarLinkEntity>,
)

class SalatViewModel(application: Application) : AndroidViewModel(application) {
    private val db = SalatDatabase.getInstance(application)
    private val themePrefsRepo = ThemePreferencesRepository(application.themeDataStore)
    val themePrefs: StateFlow<ThemePreferences> = themePrefsRepo.themePreferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = ThemePreferences(),
        )
    private val repository = SalatRepository(
        topicDao = db.topicDao(),
        wordDao = db.wordDao(),
        progressDao = db.progressDao(),
        bookmarkDao = db.bookmarkDao(),
        settingsDao = db.settingsDao(),
        grammarDao = db.grammarDao(),
        bookDao = db.bookDao(),
        assetLoader = ContentAssetLoader(application),
    )

    private val _isSeeding = MutableStateFlow(true)
    private val _selectedTopicDetail = MutableStateFlow<TopicDetailJson?>(null)
    val selectedTopicDetail: StateFlow<TopicDetailJson?> = _selectedTopicDetail.asStateFlow()

    private val _selectedGrammarDetail = MutableStateFlow<GrammarLessonJson?>(null)
    val selectedGrammarDetail: StateFlow<GrammarLessonJson?> = _selectedGrammarDetail.asStateFlow()

    private val _bookContent = MutableStateFlow<Pair<List<BookChapterMeta>, List<BookBlock>>>(emptyList<BookChapterMeta>() to emptyList())
    val bookContent: StateFlow<Pair<List<BookChapterMeta>, List<BookBlock>>> = _bookContent.asStateFlow()

    val bookReadingState: StateFlow<BookReadingStateEntity> = repository.bookReadingState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), BookReadingStateEntity())

    val bookBookmarks: StateFlow<List<BookBookmarkEntity>> = repository.bookBookmarks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bookAnnotations: StateFlow<List<BookAnnotationEntity>> = repository.bookAnnotations
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _quizState = MutableStateFlow(QuizSessionState())
    val quizState: StateFlow<QuizSessionState> = _quizState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val coreBundleFlow = combine(
        repository.allTopics,
        repository.allWords,
        repository.allProgress,
        repository.recentAttempts,
        repository.allBookmarks,
    ) { topics, words, progressList, attempts, bookmarks ->
        CoreDataBundle(topics, words, progressList, attempts, bookmarks)
    }

    private val grammarBundleFlow = combine(
        repository.allGrammarLessons,
        repository.allGrammarProgress,
        repository.allWordGrammarLinks,
    ) { lessons, progress, links ->
        GrammarDataBundle(lessons, progress, links)
    }

    val uiState: StateFlow<MainUiState> = combine(
        _isSeeding,
        coreBundleFlow,
        grammarBundleFlow,
        repository.settings,
    ) { seeding, bundle, grammarBundle, settings ->
        val progressMap = bundle.progressList.associateBy { it.wordId }
        val now = System.currentTimeMillis()
        val counts = mutableMapOf(
            WordCategory.NEW to 0,
            WordCategory.HARD to 0,
            WordCategory.MEDIUM to 0,
            WordCategory.MASTERED to 0,
        )
        var dueCount = 0
        for (w in bundle.words) {
            val p = progressMap[w.id]
            val cat = if (p != null) WordCategory.fromName(p.category) else WordCategory.NEW
            counts[cat] = (counts[cat] ?: 0) + 1
            if (p == null || p.nextReviewAtMs <= now) {
                dueCount++
            }
        }

        val wordsByTopic = bundle.words.groupBy { it.topicId }
        val topicMasteries = bundle.topics.map { topic ->
            val tWords = wordsByTopic[topic.id].orEmpty()
            var learned = 0
            var mastered = 0
            var medium = 0
            var hard = 0
            var newC = 0
            for (w in tWords) {
                val p = progressMap[w.id]
                if (p?.learned == true) learned++
                when (if (p != null) WordCategory.fromName(p.category) else WordCategory.NEW) {
                    WordCategory.MASTERED -> mastered++
                    WordCategory.MEDIUM -> medium++
                    WordCategory.HARD -> hard++
                    WordCategory.NEW -> newC++
                }
            }
            TopicMasterySummary(
                topic = topic,
                totalWords = tWords.size,
                learnedWords = learned,
                masteredWords = mastered,
                mediumWords = medium,
                hardWords = hard,
                newWords = newC,
            )
        }

        val weakest = bundle.words
            .mapNotNull { w ->
                val p = progressMap[w.id]
                if (p != null && p.totalAttempts > 0) w to p else null
            }
            .sortedWith(
                compareBy<Pair<WordEntity, WordProgressEntity>>(
                    { WordCategory.fromName(it.second.category).sortOrder },
                    {
                        CategoryEngine.accuracyPct(
                            CategoryEngine.parseBoolCsv(it.second.last5ResultsCsv)
                        )
                    },
                    { -it.second.totalAttempts }
                )
            )
            .take(8)

        val gProgressMap = grammarBundle.progress.associateBy { it.lessonId }
        val levelOrder = listOf(
            "basic" to "মৌলিক (Basic)",
            "intermediate" to "মধ্যম (Intermediate)",
            "advanced" to "উন্নত (Advanced)",
        )
        val gSummaries = levelOrder.map { (lvl, lbl) ->
            val lessons = grammarBundle.lessons.filter { it.level == lvl }
            var m = 0; var med = 0; var h = 0
            lessons.forEach { l ->
                when (gProgressMap[l.id]?.let { WordCategory.fromName(it.category) }) {
                    WordCategory.MASTERED -> m++
                    WordCategory.MEDIUM -> med++
                    WordCategory.HARD -> h++
                    else -> Unit
                }
            }
            GrammarLevelSummary(lvl, lbl, lessons.size, m, med, h)
        }

        MainUiState(
            isSeeding = seeding,
            topics = bundle.topics,
            words = bundle.words,
            progressMap = progressMap,
            recentAttempts = bundle.attempts,
            bookmarks = bundle.bookmarks,
            settings = settings,
            categoryCounts = counts,
            dueReviewCount = dueCount,
            topicMasteries = topicMasteries,
            weakestWords = weakest,
            grammarLessons = grammarBundle.lessons,
            grammarProgressMap = gProgressMap,
            wordGrammarLinks = grammarBundle.links,
            grammarLevelSummaries = gSummaries,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState(),
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
            _isSeeding.value = false
        }
    }

    fun openTopic(topic: TopicEntity) {
        viewModelScope.launch {
            _selectedTopicDetail.value = null
            _selectedTopicDetail.value = repository.loadTopicDetail(topic)
        }
    }

    fun clearSelectedTopic() {
        _selectedTopicDetail.value = null
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleBookmark(itemType: String, itemId: String, currentlyBookmarked: Boolean) {
        viewModelScope.launch {
            repository.toggleBookmark(itemType, itemId, currentlyBookmarked)
        }
    }

    fun startTopicQuiz(topic: TopicEntity) {
        viewModelScope.launch {
            val questions = repository.buildTopicQuiz(topic, maxQuestions = 10)
            _quizState.value = QuizSessionState(
                active = questions.isNotEmpty(),
                titleBn = "${topic.titleBn} — কুইজ",
                questions = questions,
                currentIndex = 0,
                questionStartedElapsedMs = SystemClock.elapsedRealtime(),
                wasPausedDuringQuestion = false,
            )
        }
    }

    fun startReviewQuiz(topicId: String?, category: WordCategory?, count: Int = 12) {
        viewModelScope.launch {
            val questions = repository.buildReviewQuiz(topicId, category, count)
            val title = buildString {
                append("রিভিউ সেশন")
                if (category != null) append(" • ${category.labelBn}")
            }
            _quizState.value = QuizSessionState(
                active = questions.isNotEmpty(),
                titleBn = title,
                questions = questions,
                currentIndex = 0,
                questionStartedElapsedMs = SystemClock.elapsedRealtime(),
                wasPausedDuringQuestion = false,
            )
        }
    }

    fun onAppPaused() {
        _quizState.update { state ->
            if (state.active && !state.completed && !state.isAnswered) {
                state.copy(wasPausedDuringQuestion = true)
            } else {
                state
            }
        }
    }

    fun answerCurrentQuestion(optionId: String) {
        val state = _quizState.value
        val question = state.currentQuestion ?: return
        if (state.isAnswered) return

        val elapsedMs = (SystemClock.elapsedRealtime() - state.questionStartedElapsedMs)
            .coerceAtLeast(100L)
        val isCorrect = optionId == question.correctOptionId
        val wasPaused = state.wasPausedDuringQuestion

        viewModelScope.launch {
            val newCat = repository.recordAttempt(
                wordId = question.word.id,
                topicId = question.word.topicId,
                questionType = question.type.name,
                isCorrect = isCorrect,
                responseTimeMs = elapsedMs,
                wasPaused = wasPaused,
            )
            _quizState.update { s ->
                val summary = QuizAttemptSummary(
                    word = question.word,
                    isCorrect = isCorrect,
                    responseTimeMs = elapsedMs,
                    ignoredBecausePaused = wasPaused,
                    newCategory = newCat,
                )
                s.copy(
                    selectedOptionId = optionId,
                    isAnswered = true,
                    isCorrect = isCorrect,
                    lastResponseTimeMs = elapsedMs,
                    lastAttemptIgnoredPaused = wasPaused,
                    lastNewCategory = newCat,
                    results = s.results + summary,
                )
            }
        }
    }

    fun nextQuestion() {
        _quizState.update { s ->
            val nextIdx = s.currentIndex + 1
            if (nextIdx >= s.questions.size) {
                s.copy(completed = true)
            } else {
                s.copy(
                    currentIndex = nextIdx,
                    selectedOptionId = null,
                    isAnswered = false,
                    isCorrect = false,
                    lastResponseTimeMs = 0L,
                    lastAttemptIgnoredPaused = false,
                    lastNewCategory = null,
                    questionStartedElapsedMs = SystemClock.elapsedRealtime(),
                    wasPausedDuringQuestion = false,
                )
            }
        }
    }

    fun closeQuiz() {
        _quizState.value = QuizSessionState()
    }

    fun updateSettings(newSettings: AppSettingsEntity) {
        viewModelScope.launch {
            repository.saveSettingsAndReclassify(newSettings)
        }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetAllProgress()
        }
    }

    fun setThemeMode(mode: ThemeSelectionMode) {
        viewModelScope.launch { themePrefsRepo.saveMode(mode) }
    }

    fun setLightThemePreset(preset: LightThemePreset) {
        viewModelScope.launch { themePrefsRepo.saveLightPreset(preset) }
    }

    fun setDarkThemePreset(preset: DarkThemePreset) {
        viewModelScope.launch { themePrefsRepo.saveDarkPreset(preset) }
    }

    fun saveCustomTheme(config: CustomThemeConfig) {
        viewModelScope.launch { themePrefsRepo.saveCustomTheme(config) }
    }

    fun resetCustomTheme(isDarkBase: Boolean) {
        viewModelScope.launch { themePrefsRepo.resetCustomTheme(isDarkBase) }
    }

    fun openGrammarLesson(lessonId: String) {
        viewModelScope.launch {
            _selectedGrammarDetail.value = null
            _selectedGrammarDetail.value = repository.loadGrammarLessonDetail(lessonId)
        }
    }

    fun closeGrammarLesson() {
        _selectedGrammarDetail.value = null
    }

    fun recordGrammarQuiz(lessonId: String, results: List<Boolean>) {
        viewModelScope.launch {
            repository.recordGrammarQuizCompletion(lessonId, results)
        }
    }

    fun ensureBookLoaded() {
        if (_bookContent.value.second.isNotEmpty()) return
        val state = uiState.value
        if (state.topics.isEmpty() || state.words.isEmpty()) return
        viewModelScope.launch {
            val topicDetails = repository.loadAllTopicDetails(state.topics)
            val grammarDetails = repository.loadAllGrammarDetails()
            _bookContent.value = BookContentBuilder.assemble(
                topics = state.topics,
                topicDetails = topicDetails,
                words = state.words,
                grammarLessons = state.grammarLessons,
                grammarDetails = grammarDetails,
            )
        }
    }

    fun updateBookReadingState(newState: BookReadingStateEntity) {
        viewModelScope.launch {
            repository.saveBookReadingState(newState)
        }
    }

    fun toggleBookBookmark(
        anchorId: String,
        chapterId: String,
        labelBn: String,
        currentlyBookmarked: Boolean,
    ) {
        viewModelScope.launch {
            repository.toggleBookBookmark(anchorId, chapterId, labelBn, currentlyBookmarked)
        }
    }

    fun saveBookAnnotation(
        existingId: Long,
        anchorId: String,
        chapterId: String,
        colorKey: String,
        excerptBn: String,
        noteText: String,
    ) {
        viewModelScope.launch {
            repository.saveBookAnnotation(existingId, anchorId, chapterId, colorKey, excerptBn, noteText)
        }
    }

    fun deleteBookAnnotation(id: Long) {
        viewModelScope.launch {
            repository.deleteBookAnnotation(id)
        }
    }
}
