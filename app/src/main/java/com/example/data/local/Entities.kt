package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "topics")
data class TopicEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val section: String, // "salat" | "surah"
    val titleBn: String,
    val titleAr: String,
    val subtitleBn: String,
    val postureKey: String,
    val sourceName: String,
    val sourceRef: String,
    val verificationStatus: String,
    val assetFile: String,
)

@Entity(
    tableName = "words",
    indices = [Index("topicId"), Index("level"), Index("root")]
)
data class WordEntity(
    @PrimaryKey val id: String,
    val topicId: String,
    val orderIndex: Int,
    val arabic: String,
    val transliterationBn: String,
    val meaningBn: String,
    val level: String, // "easy" | "medium" | "advanced"
    val root: String,
    val partOfSpeechBn: String,
    val grammarBn: String,
    val otherQuranExampleAr: String,
    val otherQuranExampleRef: String,
    val otherQuranExampleMeaningBn: String,
)

@Entity(
    tableName = "word_progress",
    indices = [Index("topicId"), Index("category"), Index("nextReviewAtMs")]
)
data class WordProgressEntity(
    @PrimaryKey val wordId: String,
    val topicId: String,
    val learned: Boolean = false,
    val totalAttempts: Int = 0,
    val totalCorrect: Int = 0,
    val last5ResultsCsv: String = "",
    val last5TimesMsCsv: String = "",
    val category: String = "NEW", // WordCategory name
    val lastReviewAtMs: Long = 0L,
    val nextReviewAtMs: Long = 0L,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val repetitions: Int = 0,
)

@Entity(
    tableName = "attempt_logs",
    indices = [Index("wordId"), Index("topicId"), Index("timestampMs")]
)
data class AttemptLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val wordId: String,
    val topicId: String,
    val questionType: String,
    val isCorrect: Boolean,
    val responseTimeMs: Long,
    val timestampMs: Long,
)

@Entity(
    tableName = "bookmarks",
    primaryKeys = ["itemType", "itemId"]
)
data class BookmarkEntity(
    val itemType: String, // "word" | "topic"
    val itemId: String,
    val createdAtMs: Long,
)

@Entity(tableName = "app_settings")
data class AppSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val minAttemptsForMastery: Int = 3,
    val masteredAccuracyPct: Int = 90,
    val masteredMaxMedianMs: Long = 4_000L,
    val mediumAccuracyPct: Int = 60,
    val themeMode: String = "SYSTEM", // "SYSTEM" | "LIGHT" | "DARK"
    val arabicFontScale: Float = 1.0f,
    val banglaFontScale: Float = 1.0f,
    val audioEnabled: Boolean = true,
)
