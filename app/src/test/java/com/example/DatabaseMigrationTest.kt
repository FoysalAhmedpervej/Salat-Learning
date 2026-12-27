package com.example

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.GrammarProgressEntity
import com.example.data.local.SalatDatabase
import com.example.data.local.WordGrammarLinkEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DatabaseMigrationTest {

    private class V1SchemaHelper(context: Context, dbName: String) :
        SQLiteOpenHelper(context, dbName, null, 1) {
        override fun onCreate(db: SQLiteDatabase) {
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `topics` (
                    `id` TEXT NOT NULL,
                    `orderIndex` INTEGER NOT NULL,
                    `section` TEXT NOT NULL,
                    `titleBn` TEXT NOT NULL,
                    `titleAr` TEXT NOT NULL,
                    `subtitleBn` TEXT NOT NULL,
                    `postureKey` TEXT NOT NULL,
                    `sourceName` TEXT NOT NULL,
                    `sourceRef` TEXT NOT NULL,
                    `verificationStatus` TEXT NOT NULL,
                    `assetFile` TEXT NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `words` (
                    `id` TEXT NOT NULL,
                    `topicId` TEXT NOT NULL,
                    `orderIndex` INTEGER NOT NULL,
                    `arabic` TEXT NOT NULL,
                    `transliterationBn` TEXT NOT NULL,
                    `meaningBn` TEXT NOT NULL,
                    `level` TEXT NOT NULL,
                    `root` TEXT NOT NULL,
                    `partOfSpeechBn` TEXT NOT NULL,
                    `grammarBn` TEXT NOT NULL,
                    `otherQuranExampleAr` TEXT NOT NULL,
                    `otherQuranExampleRef` TEXT NOT NULL,
                    `otherQuranExampleMeaningBn` TEXT NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_words_topicId` ON `words` (`topicId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_words_level` ON `words` (`level`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_words_root` ON `words` (`root`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `word_progress` (
                    `wordId` TEXT NOT NULL,
                    `topicId` TEXT NOT NULL,
                    `learned` INTEGER NOT NULL,
                    `totalAttempts` INTEGER NOT NULL,
                    `totalCorrect` INTEGER NOT NULL,
                    `last5ResultsCsv` TEXT NOT NULL,
                    `last5TimesMsCsv` TEXT NOT NULL,
                    `category` TEXT NOT NULL,
                    `lastReviewAtMs` INTEGER NOT NULL,
                    `nextReviewAtMs` INTEGER NOT NULL,
                    `easeFactor` REAL NOT NULL,
                    `intervalDays` INTEGER NOT NULL,
                    `repetitions` INTEGER NOT NULL,
                    PRIMARY KEY(`wordId`)
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_word_progress_topicId` ON `word_progress` (`topicId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_word_progress_category` ON `word_progress` (`category`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_word_progress_nextReviewAtMs` ON `word_progress` (`nextReviewAtMs`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `attempt_logs` (
                    `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                    `wordId` TEXT NOT NULL,
                    `topicId` TEXT NOT NULL,
                    `questionType` TEXT NOT NULL,
                    `isCorrect` INTEGER NOT NULL,
                    `responseTimeMs` INTEGER NOT NULL,
                    `timestampMs` INTEGER NOT NULL
                )
                """.trimIndent()
            )
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_attempt_logs_wordId` ON `attempt_logs` (`wordId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_attempt_logs_topicId` ON `attempt_logs` (`topicId`)")
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_attempt_logs_timestampMs` ON `attempt_logs` (`timestampMs`)")

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `bookmarks` (
                    `itemType` TEXT NOT NULL,
                    `itemId` TEXT NOT NULL,
                    `createdAtMs` INTEGER NOT NULL,
                    PRIMARY KEY(`itemType`, `itemId`)
                )
                """.trimIndent()
            )

            db.execSQL(
                """
                CREATE TABLE IF NOT EXISTS `app_settings` (
                    `id` INTEGER NOT NULL,
                    `minAttemptsForMastery` INTEGER NOT NULL,
                    `masteredAccuracyPct` INTEGER NOT NULL,
                    `masteredMaxMedianMs` INTEGER NOT NULL,
                    `mediumAccuracyPct` INTEGER NOT NULL,
                    `themeMode` TEXT NOT NULL,
                    `arabicFontScale` REAL NOT NULL,
                    `banglaFontScale` REAL NOT NULL,
                    `audioEnabled` INTEGER NOT NULL,
                    PRIMARY KEY(`id`)
                )
                """.trimIndent()
            )
        }

        override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit
    }

    @Test
    fun migrate1To2_preservesV1DataAndAddsGrammarTables() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbName = "migration_test_salat_v1_v2.db"
        context.deleteDatabase(dbName)

        // 1. Seed a real v1 database with user progress, bookmarks, and settings
        val helper = V1SchemaHelper(context, dbName)
        val v1Db = helper.writableDatabase
        v1Db.execSQL(
            """
            INSERT INTO topics VALUES (
                'surah_fatiha', 10, 'surah', 'সূরা আল-ফাতিহা', 'سُورَةُ الْفَاتِحَةِ',
                'প্রথম সূরা', 'qiyam', 'Tanzil', '1:1-7', 'verified', 'surah_fatiha.json'
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            INSERT INTO words VALUES (
                'fatiha_1', 'surah_fatiha', 1, 'الْحَمْدُ', 'আল-হামদু', 'সকল প্রশংসা',
                'easy', 'ح م د', 'বিশেষ্য (ইসম)', 'আল- যুক্ত নির্দিষ্ট শব্দ', 'لَهُ الْحَمْدُ',
                '30:18', 'সকল প্রশংসা তাঁরই'
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            INSERT INTO word_progress VALUES (
                'fatiha_1', 'surah_fatiha', 1, 4, 4, '1,1,1,1', '2100,1900,2500,2000',
                'MASTERED', 1700000000000, 1700500000000, 2.6, 6, 3
            )
            """.trimIndent()
        )
        v1Db.execSQL(
            """
            INSERT INTO attempt_logs (wordId, topicId, questionType, isCorrect, responseTimeMs, timestampMs)
            VALUES ('fatiha_1', 'surah_fatiha', 'AR_TO_BN', 1, 2100, 1700000000000)
            """.trimIndent()
        )
        v1Db.execSQL(
            "INSERT INTO bookmarks VALUES ('word', 'fatiha_1', 1700000000000)"
        )
        v1Db.execSQL(
            "INSERT INTO app_settings VALUES (1, 3, 90, 4000, 60, 'DARK', 1.2, 1.1, 0)"
        )
        v1Db.close()
        helper.close()

        // 2. Open with Room v3 + MIGRATION_1_2 + MIGRATION_2_3 (validates full schema + indices)
        val roomDb = Room.databaseBuilder(context, SalatDatabase::class.java, dbName)
            .addMigrations(SalatDatabase.MIGRATION_1_2, SalatDatabase.MIGRATION_2_3)
            .allowMainThreadQueries()
            .build()

        try {
            // 3. Assert all v1 data survived untouched
            val topics = roomDb.topicDao().observeAllTopics().first()
            assertEquals(1, topics.size)
            assertEquals("surah_fatiha", topics.first().id)

            val words = roomDb.wordDao().getAllWords()
            assertEquals(1, words.size)
            assertEquals("الْحَمْدُ", words.first().arabic)

            val progress = roomDb.progressDao().getProgress("fatiha_1")
            assertNotNull(progress)
            assertEquals("MASTERED", progress?.category)
            assertEquals(4, progress?.totalAttempts)
            assertEquals(4, progress?.totalCorrect)
            assertTrue(progress?.learned == true)

            val bookmarks = roomDb.bookmarkDao().observeAllBookmarks().first()
            assertEquals(1, bookmarks.size)
            assertEquals("word", bookmarks.first().itemType)
            assertEquals("fatiha_1", bookmarks.first().itemId)

            val settings = roomDb.settingsDao().getSettings()
            assertNotNull(settings)
            assertEquals("DARK", settings?.themeMode)
            assertEquals(1.2f, settings?.arabicFontScale ?: 0f, 0.001f)
            assertEquals(false, settings?.audioEnabled)

            // 4. Assert all v2 grammar tables accept inserts & queries cleanly
            roomDb.grammarDao().upsertLessons(
                listOf(
                    GrammarLessonEntity(
                        id = "gr_al",
                        orderIndex = 3,
                        level = "basic",
                        titleBn = "আল- (নির্দিষ্টকরণ)",
                        titleAr = "أَلْ التَّعْرِيف",
                        summaryBn = "শব্দের শুরুতে নির্দিষ্টতা",
                        verificationStatus = "verified",
                        assetFile = "grammar/grammar_lessons.json",
                    )
                )
            )
            roomDb.grammarDao().upsertGrammarProgress(
                GrammarProgressEntity(
                    lessonId = "gr_al",
                    totalAttempts = 3,
                    totalCorrect = 3,
                    last5ResultsCsv = "1,1,1",
                    category = "MASTERED",
                    lastReviewAtMs = 1700000001000L,
                )
            )
            roomDb.grammarDao().upsertLinks(
                listOf(WordGrammarLinkEntity(wordId = "fatiha_1", lessonId = "gr_al"))
            )

            val lessons = roomDb.grammarDao().observeAllLessons().first()
            assertEquals(1, lessons.size)
            assertEquals("gr_al", lessons.first().id)

            val gProgress = roomDb.grammarDao().getGrammarProgress("gr_al")
            assertEquals("MASTERED", gProgress?.category)

            val links = roomDb.grammarDao().observeAllLinks().first()
            assertEquals(1, links.size)
            assertEquals("fatiha_1", links.first().wordId)
            assertEquals("gr_al", links.first().lessonId)

            // Confirm grammar bookmark reuses existing composite-PK bookmarks table
            roomDb.bookmarkDao().addBookmark(
                com.example.data.local.BookmarkEntity("grammar", "gr_al", 1700000002000L)
            )
            val allBookmarks = roomDb.bookmarkDao().observeAllBookmarks().first()
            assertEquals(2, allBookmarks.size)

            // 5. Assert all v3 Book tables accept inserts & queries cleanly
            roomDb.bookDao().saveReadingState(
                com.example.data.local.BookReadingStateEntity(
                    id = 1,
                    lastAnchorId = "topic:surah_fatiha:verses:0",
                    readingMode = "SCROLL",
                    hideMeanings = true,
                    fontScale = 1.25f,
                    arabicScale = 1.3f,
                    lineSpacing = 1.7f,
                    updatedAtMs = 1700000003000L,
                )
            )
            val savedBookState = roomDb.bookDao().getReadingState()
            assertNotNull(savedBookState)
            assertEquals("topic:surah_fatiha:verses:0", savedBookState?.lastAnchorId)
            assertEquals("SCROLL", savedBookState?.readingMode)
            assertTrue(savedBookState?.hideMeanings == true)
            assertEquals(1.25f, savedBookState?.fontScale ?: 0f, 0.001f)

            roomDb.bookDao().addBookmark(
                com.example.data.local.BookBookmarkEntity(
                    anchorId = "topic:surah_fatiha:story",
                    chapterId = "topic_surah_fatiha",
                    labelBn = "সূরা আল-ফাতিহা — ঘটনা ও শিক্ষা",
                    createdAtMs = 1700000003100L,
                )
            )
            val bookBms = roomDb.bookDao().observeBookmarks().first()
            assertEquals(1, bookBms.size)
            assertEquals("topic:surah_fatiha:story", bookBms.first().anchorId)

            val annId = roomDb.bookDao().upsertAnnotation(
                com.example.data.local.BookAnnotationEntity(
                    anchorId = "topic:surah_fatiha:verses:0",
                    chapterId = "topic_surah_fatiha",
                    highlightColorKey = "GOLD",
                    excerptBn = "সূরা আল-ফাতিহা — পূর্ণ আরবি ও অর্থ",
                    noteText = "আয়াতগুলো মুখস্থ করতে হবে",
                    updatedAtMs = 1700000003200L,
                )
            )
            assertTrue(annId > 0L)
            val anns = roomDb.bookDao().observeAnnotations().first()
            assertEquals(1, anns.size)
            assertEquals("GOLD", anns.first().highlightColorKey)
            assertEquals("আয়াতগুলো মুখস্থ করতে হবে", anns.first().noteText)
        } finally {
            roomDb.close()
            context.deleteDatabase(dbName)
        }
    }
}
