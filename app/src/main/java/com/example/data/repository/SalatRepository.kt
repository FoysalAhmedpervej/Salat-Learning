package com.example.data.repository

import com.example.data.local.AppSettingsEntity
import com.example.data.local.AttemptLogEntity
import com.example.data.local.BookAnnotationEntity
import com.example.data.local.BookBookmarkEntity
import com.example.data.local.BookDao
import com.example.data.local.BookReadingStateEntity
import com.example.data.local.BookmarkDao
import com.example.data.local.BookmarkEntity
import com.example.data.local.ContentAssetLoader
import com.example.data.local.GrammarDao
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.GrammarProgressEntity
import com.example.data.local.ProgressDao
import com.example.data.local.SettingsDao
import com.example.data.local.TopicDao
import com.example.data.local.TopicEntity
import com.example.data.local.WordDao
import com.example.data.local.WordEntity
import com.example.data.local.WordGrammarLinkEntity
import com.example.data.local.WordProgressEntity
import com.example.data.model.GrammarLessonJson
import com.example.data.model.TopicDetailJson
import com.example.data.model.VerseJson
import com.example.domain.CategoryEngine
import com.example.domain.GrammarCategoryEngine
import com.example.domain.QuizEngine
import com.example.domain.QuizQuestion
import com.example.domain.ReviewCandidate
import com.example.domain.ThresholdConfig
import com.example.domain.WordCategory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class SalatRepository(
    private val topicDao: TopicDao,
    private val wordDao: WordDao,
    private val progressDao: ProgressDao,
    private val bookmarkDao: BookmarkDao,
    private val settingsDao: SettingsDao,
    private val grammarDao: GrammarDao,
    private val bookDao: BookDao,
    private val assetLoader: ContentAssetLoader,
) {
    val allTopics: Flow<List<TopicEntity>> = topicDao.observeAllTopics()
    val allWords: Flow<List<WordEntity>> = wordDao.observeAllWords()
    val allProgress: Flow<List<WordProgressEntity>> = progressDao.observeAllProgress()
    val recentAttempts: Flow<List<AttemptLogEntity>> = progressDao.observeRecentAttempts()
    val allBookmarks: Flow<List<BookmarkEntity>> = bookmarkDao.observeAllBookmarks()
    val allGrammarLessons: Flow<List<GrammarLessonEntity>> = grammarDao.observeAllLessons()
    val allGrammarProgress: Flow<List<GrammarProgressEntity>> = grammarDao.observeAllGrammarProgress()
    val allWordGrammarLinks: Flow<List<WordGrammarLinkEntity>> = grammarDao.observeAllLinks()
    val bookReadingState: Flow<BookReadingStateEntity> = bookDao.observeReadingState()
        .map { it ?: BookReadingStateEntity() }
    val bookBookmarks: Flow<List<BookBookmarkEntity>> = bookDao.observeBookmarks()
    val bookAnnotations: Flow<List<BookAnnotationEntity>> = bookDao.observeAnnotations()
    val settings: Flow<AppSettingsEntity> = settingsDao.observeSettings()
        .map { it ?: AppSettingsEntity() }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        if (settingsDao.getSettings() == null) {
            settingsDao.saveSettings(AppSettingsEntity())
        }

        val index = assetLoader.loadTopicsIndex()
        val topicEntities = index.topics.map { summary ->
            TopicEntity(
                id = summary.id,
                orderIndex = summary.orderIndex,
                section = summary.section,
                titleBn = summary.titleBn,
                titleAr = summary.titleAr,
                subtitleBn = summary.subtitleBn,
                postureKey = summary.postureKey,
                sourceName = summary.sourceName,
                sourceRef = summary.sourceRef,
                verificationStatus = summary.verificationStatus,
                assetFile = summary.assetFile,
            )
        }
        topicDao.upsertTopics(topicEntities)

        val allWordEntities = mutableListOf<WordEntity>()
        val existingProgress = progressDao.getAllProgress().associateBy { it.wordId }
        val newProgressRows = mutableListOf<WordProgressEntity>()

        for (summary in index.topics) {
            val detail = assetLoader.loadTopicDetail(summary.assetFile)
            for (w in detail.words) {
                allWordEntities.add(
                    WordEntity(
                        id = w.id,
                        topicId = detail.id,
                        orderIndex = w.orderIndex,
                        arabic = w.arabic,
                        transliterationBn = w.transliterationBn,
                        meaningBn = w.meaningBn,
                        level = w.level,
                        root = w.root,
                        partOfSpeechBn = w.partOfSpeechBn,
                        grammarBn = w.grammarBn,
                        otherQuranExampleAr = w.otherQuranExampleAr,
                        otherQuranExampleRef = w.otherQuranExampleRef,
                        otherQuranExampleMeaningBn = w.otherQuranExampleMeaningBn,
                    )
                )
                if (!existingProgress.containsKey(w.id)) {
                    newProgressRows.add(
                        WordProgressEntity(
                            wordId = w.id,
                            topicId = detail.id,
                            category = WordCategory.NEW.name,
                        )
                    )
                }
            }
        }
        if (allWordEntities.isNotEmpty()) {
            wordDao.upsertWords(allWordEntities)
        }
        if (newProgressRows.isNotEmpty()) {
            progressDao.upsertAllProgress(newProgressRows)
        }

        // Seed grammar curriculum, bidirectional word links & initial grammar progress rows
        val grammarBundle = assetLoader.loadGrammarBundle()
        val grammarEntities = grammarBundle.lessons.map { l ->
            GrammarLessonEntity(
                id = l.id,
                orderIndex = l.orderIndex,
                level = l.level,
                titleBn = l.titleBn,
                titleAr = l.titleAr,
                summaryBn = l.summaryBn,
                verificationStatus = l.verificationStatus,
                assetFile = "grammar_lessons.json",
            )
        }
        grammarDao.upsertLessons(grammarEntities)

        val validWordIds = allWordEntities.map { it.id }.toSet()
        val links = grammarBundle.lessons.flatMap { lesson ->
            lesson.linkedWordIds
                .filter { it in validWordIds }
                .map { wid -> WordGrammarLinkEntity(wordId = wid, lessonId = lesson.id) }
        }
        if (links.isNotEmpty()) {
            grammarDao.upsertLinks(links)
        }
    }

    suspend fun loadGrammarLessonDetail(lessonId: String): GrammarLessonJson? =
        withContext(Dispatchers.IO) {
            assetLoader.loadGrammarLesson(lessonId)
        }

    suspend fun recordGrammarQuizCompletion(
        lessonId: String,
        results: List<Boolean>,
    ): WordCategory = withContext(Dispatchers.IO) {
        val current = grammarDao.getGrammarProgress(lessonId)
            ?: GrammarProgressEntity(lessonId = lessonId)
        val newCorrect = results.count { it }
        val combinedWindow = (CategoryEngine.parseBoolCsv(current.last5ResultsCsv) + results).takeLast(5)
        val category = GrammarCategoryEngine.classifyFromResults(combinedWindow)
        grammarDao.upsertGrammarProgress(
            current.copy(
                totalAttempts = current.totalAttempts + results.size,
                totalCorrect = current.totalCorrect + newCorrect,
                last5ResultsCsv = CategoryEngine.toBoolCsv(combinedWindow),
                category = category.name,
                lastReviewAtMs = System.currentTimeMillis(),
            )
        )
        category
    }

    suspend fun loadTopicDetail(topic: TopicEntity): TopicDetailJson = withContext(Dispatchers.IO) {
        assetLoader.loadTopicDetail(topic.assetFile)
    }

    suspend fun loadAllTopicDetails(topics: List<TopicEntity>): Map<String, TopicDetailJson> =
        withContext(Dispatchers.IO) {
            topics.associate { it.id to assetLoader.loadTopicDetail(it.assetFile) }
        }

    suspend fun loadAllGrammarDetails(): Map<String, GrammarLessonJson> =
        withContext(Dispatchers.IO) {
            assetLoader.loadGrammarBundle().lessons.associateBy { it.id }
        }

    suspend fun saveBookReadingState(state: BookReadingStateEntity) = withContext(Dispatchers.IO) {
        bookDao.saveReadingState(
            state.copy(
                id = 1,
                fontScale = state.fontScale.coerceIn(0.85f, 1.45f),
                arabicScale = state.arabicScale.coerceIn(0.85f, 1.50f),
                lineSpacing = state.lineSpacing.coerceIn(1.25f, 1.95f),
                updatedAtMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun toggleBookBookmark(
        anchorId: String,
        chapterId: String,
        labelBn: String,
        currentlyBookmarked: Boolean,
    ) = withContext(Dispatchers.IO) {
        if (currentlyBookmarked) {
            bookDao.removeBookmark(anchorId)
        } else {
            bookDao.addBookmark(
                BookBookmarkEntity(
                    anchorId = anchorId,
                    chapterId = chapterId,
                    labelBn = labelBn,
                    createdAtMs = System.currentTimeMillis(),
                )
            )
        }
    }

    suspend fun saveBookAnnotation(
        existingId: Long,
        anchorId: String,
        chapterId: String,
        colorKey: String,
        excerptBn: String,
        noteText: String,
    ) = withContext(Dispatchers.IO) {
        if (colorKey == "NONE" && noteText.isBlank()) {
            if (existingId != 0L) bookDao.deleteAnnotationById(existingId)
            return@withContext
        }
        bookDao.upsertAnnotation(
            BookAnnotationEntity(
                id = existingId,
                anchorId = anchorId,
                chapterId = chapterId,
                highlightColorKey = colorKey,
                excerptBn = excerptBn,
                noteText = noteText,
                updatedAtMs = System.currentTimeMillis(),
            )
        )
    }

    suspend fun deleteBookAnnotation(id: Long) = withContext(Dispatchers.IO) {
        bookDao.deleteAnnotationById(id)
    }

    fun observeWordsByTopic(topicId: String): Flow<List<WordEntity>> =
        wordDao.observeWordsByTopic(topicId)

    fun observeProgressByTopic(topicId: String): Flow<List<WordProgressEntity>> =
        progressDao.observeProgressByTopic(topicId)

    fun searchWords(query: String): Flow<List<WordEntity>> = wordDao.searchWords(query)

    suspend fun toggleBookmark(itemType: String, itemId: String, currentlyBookmarked: Boolean) {
        if (currentlyBookmarked) {
            bookmarkDao.removeBookmark(itemType, itemId)
        } else {
            bookmarkDao.addBookmark(BookmarkEntity(itemType, itemId, System.currentTimeMillis()))
        }
    }

    suspend fun saveSettingsAndReclassify(newSettings: AppSettingsEntity) = withContext(Dispatchers.IO) {
        val safe = newSettings.copy(
            id = 1,
            minAttemptsForMastery = newSettings.minAttemptsForMastery.coerceIn(1, 5),
            masteredAccuracyPct = newSettings.masteredAccuracyPct.coerceIn(50, 100),
            masteredMaxMedianMs = newSettings.masteredMaxMedianMs.coerceIn(1_000L, 15_000L),
            mediumAccuracyPct = newSettings.mediumAccuracyPct.coerceIn(10, newSettings.masteredAccuracyPct),
            arabicFontScale = newSettings.arabicFontScale.coerceIn(0.85f, 1.55f),
            banglaFontScale = newSettings.banglaFontScale.coerceIn(0.85f, 1.40f),
        )
        settingsDao.saveSettings(safe)

        val config = ThresholdConfig(
            minAttempts = safe.minAttemptsForMastery,
            masteredAccuracyPct = safe.masteredAccuracyPct,
            masteredMaxMedianMs = safe.masteredMaxMedianMs,
            mediumAccuracyPct = safe.mediumAccuracyPct,
        )
        val all = progressDao.getAllProgress()
        val reclassified = all.map { row ->
            val results = CategoryEngine.parseBoolCsv(row.last5ResultsCsv)
            val times = CategoryEngine.parseLongCsv(row.last5TimesMsCsv)
            val newCat = CategoryEngine.classify(
                previousCategory = WordCategory.fromName(row.category),
                last5Results = results,
                last5TimesMs = times,
                config = config,
                lastAnswerCorrect = null, // threshold change re-evaluates purely from stats
            )
            row.copy(category = newCat.name)
        }
        progressDao.upsertAllProgress(reclassified)
    }

    suspend fun recordAttempt(
        wordId: String,
        topicId: String,
        questionType: String,
        isCorrect: Boolean,
        responseTimeMs: Long,
        wasPaused: Boolean,
    ): WordCategory = withContext(Dispatchers.IO) {
        val current = progressDao.getProgress(wordId)
            ?: WordProgressEntity(wordId = wordId, topicId = topicId)
        if (wasPaused) {
            // Spec: ignore attempts where the app was paused
            return@withContext WordCategory.fromName(current.category)
        }

        val s = settingsDao.getSettings() ?: AppSettingsEntity()
        val config = ThresholdConfig(
            minAttempts = s.minAttemptsForMastery,
            masteredAccuracyPct = s.masteredAccuracyPct,
            masteredMaxMedianMs = s.masteredMaxMedianMs,
            mediumAccuracyPct = s.mediumAccuracyPct,
        )
        val now = System.currentTimeMillis()
        val nextResults = CategoryEngine.appendResult(
            CategoryEngine.parseBoolCsv(current.last5ResultsCsv),
            isCorrect,
        )
        val nextTimes = CategoryEngine.appendTime(
            CategoryEngine.parseLongCsv(current.last5TimesMsCsv),
            responseTimeMs,
        )
        val prevCategory = WordCategory.fromName(current.category)
        val newCategory = CategoryEngine.classify(
            previousCategory = prevCategory,
            last5Results = nextResults,
            last5TimesMs = nextTimes,
            config = config,
            lastAnswerCorrect = isCorrect,
        )
        val sr = CategoryEngine.nextSpacedRepetition(
            prevIntervalDays = current.intervalDays,
            prevEaseFactor = current.easeFactor,
            prevRepetitions = current.repetitions,
            isCorrect = isCorrect,
            responseTimeMs = responseTimeMs,
            nowMs = now,
        )

        progressDao.upsertProgress(
            current.copy(
                learned = true, // A word becomes "learned" after its first quiz answer
                totalAttempts = current.totalAttempts + 1,
                totalCorrect = current.totalCorrect + if (isCorrect) 1 else 0,
                last5ResultsCsv = CategoryEngine.toBoolCsv(nextResults),
                last5TimesMsCsv = CategoryEngine.toLongCsv(nextTimes),
                category = newCategory.name,
                lastReviewAtMs = now,
                nextReviewAtMs = sr.nextReviewAtMs,
                easeFactor = sr.easeFactor,
                intervalDays = sr.intervalDays,
                repetitions = sr.repetitions,
            )
        )
        progressDao.insertAttemptLog(
            AttemptLogEntity(
                wordId = wordId,
                topicId = topicId,
                questionType = questionType,
                isCorrect = isCorrect,
                responseTimeMs = responseTimeMs,
                timestampMs = now,
            )
        )
        newCategory
    }

    suspend fun buildTopicQuiz(topic: TopicEntity, maxQuestions: Int = 10): List<QuizQuestion> =
        withContext(Dispatchers.IO) {
            val detail = assetLoader.loadTopicDetail(topic.assetFile)
            val topicWords = wordDao.getWordsByTopic(topic.id)
            val allWords = wordDao.getAllWords()
            val versesByWordId = mutableMapOf<String, VerseJson>()
            detail.verses.forEach { v ->
                v.wordIds.forEach { wid -> versesByWordId.putIfAbsent(wid, v) }
            }
            QuizEngine.generateQuestions(
                targetWords = topicWords.take(maxQuestions),
                distractorPool = allWords,
                versesByWordId = versesByWordId,
            )
        }

    suspend fun buildReviewQuiz(
        topicFilter: String?,
        categoryFilter: WordCategory?,
        targetCount: Int = 12,
    ): List<QuizQuestion> = withContext(Dispatchers.IO) {
        val allWords = wordDao.getAllWords()
        val progressMap = progressDao.getAllProgress().associateBy { it.wordId }
        val topics = assetLoader.loadTopicsIndex().topics
        val versesByWordId = mutableMapOf<String, VerseJson>()
        topics.forEach { t ->
            if (topicFilter == null || t.id == topicFilter) {
                val d = assetLoader.loadTopicDetail(t.assetFile)
                d.verses.forEach { v ->
                    v.wordIds.forEach { wid -> versesByWordId.putIfAbsent(wid, v) }
                }
            }
        }

        val candidates = allWords
            .filter { topicFilter == null || it.topicId == topicFilter }
            .map { w ->
                val p = progressMap[w.id]
                val results = if (p != null) CategoryEngine.parseBoolCsv(p.last5ResultsCsv) else emptyList()
                ReviewCandidate(
                    wordId = w.id,
                    topicId = w.topicId,
                    category = if (p != null) WordCategory.fromName(p.category) else WordCategory.NEW,
                    nextReviewAtMs = p?.nextReviewAtMs ?: 0L,
                    accuracyPct = CategoryEngine.accuracyPct(results),
                )
            }
            .filter { categoryFilter == null || it.category == categoryFilter }

        val picked = if (categoryFilter == null) {
            CategoryEngine.buildWeightedReviewMix(candidates, targetCount)
        } else {
            candidates.sortedBy { it.nextReviewAtMs }.take(targetCount)
        }
        val wordsById = allWords.associateBy { it.id }
        val targetWords = picked.mapNotNull { wordsById[it.wordId] }
        QuizEngine.generateQuestions(
            targetWords = targetWords,
            distractorPool = allWords,
            versesByWordId = versesByWordId,
        )
    }

    suspend fun resetAllProgress() = withContext(Dispatchers.IO) {
        progressDao.clearAllAttemptLogs()
        grammarDao.clearAllGrammarProgress()
        val words = wordDao.getAllWords()
        progressDao.clearAllProgress()
        progressDao.upsertAllProgress(
            words.map {
                WordProgressEntity(
                    wordId = it.id,
                    topicId = it.topicId,
                    category = WordCategory.NEW.name,
                )
            }
        )
    }
}
