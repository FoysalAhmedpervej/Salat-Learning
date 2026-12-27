package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TopicEntity::class,
        WordEntity::class,
        WordProgressEntity::class,
        AttemptLogEntity::class,
        BookmarkEntity::class,
        AppSettingsEntity::class,
        GrammarLessonEntity::class,
        GrammarProgressEntity::class,
        WordGrammarLinkEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class SalatDatabase : RoomDatabase() {
    abstract fun topicDao(): TopicDao
    abstract fun wordDao(): WordDao
    abstract fun progressDao(): ProgressDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun settingsDao(): SettingsDao
    abstract fun grammarDao(): GrammarDao

    companion object {
        @Volatile
        private var INSTANCE: SalatDatabase? = null

        /**
         * Preserves all existing v1 tables & user progress (topics, words, word_progress,
         * attempt_logs, bookmarks, app_settings) and adds v2 grammar tables.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `grammar_lessons` (
                        `id` TEXT NOT NULL,
                        `orderIndex` INTEGER NOT NULL,
                        `level` TEXT NOT NULL,
                        `titleBn` TEXT NOT NULL,
                        `titleAr` TEXT NOT NULL,
                        `summaryBn` TEXT NOT NULL,
                        `verificationStatus` TEXT NOT NULL,
                        `assetFile` TEXT NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_grammar_lessons_level` ON `grammar_lessons` (`level`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_grammar_lessons_orderIndex` ON `grammar_lessons` (`orderIndex`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `grammar_progress` (
                        `lessonId` TEXT NOT NULL,
                        `totalAttempts` INTEGER NOT NULL,
                        `totalCorrect` INTEGER NOT NULL,
                        `last5ResultsCsv` TEXT NOT NULL,
                        `category` TEXT NOT NULL,
                        `lastReviewAtMs` INTEGER NOT NULL,
                        PRIMARY KEY(`lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_grammar_progress_category` ON `grammar_progress` (`category`)"
                )

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `word_grammar_links` (
                        `wordId` TEXT NOT NULL,
                        `lessonId` TEXT NOT NULL,
                        PRIMARY KEY(`wordId`, `lessonId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_word_grammar_links_wordId` ON `word_grammar_links` (`wordId`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_word_grammar_links_lessonId` ON `word_grammar_links` (`lessonId`)"
                )
            }
        }

        fun getInstance(context: Context): SalatDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SalatDatabase::class.java,
                    "salat_arabic.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
