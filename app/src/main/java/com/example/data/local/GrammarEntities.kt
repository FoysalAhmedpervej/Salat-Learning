package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "grammar_lessons",
    indices = [Index("level"), Index("orderIndex")]
)
data class GrammarLessonEntity(
    @PrimaryKey val id: String,
    val orderIndex: Int,
    val level: String, // "basic" | "intermediate" | "advanced"
    val titleBn: String,
    val titleAr: String,
    val summaryBn: String,
    val verificationStatus: String,
    val assetFile: String,
)

@Entity(
    tableName = "grammar_progress",
    indices = [Index("category")]
)
data class GrammarProgressEntity(
    @PrimaryKey val lessonId: String,
    val totalAttempts: Int = 0,
    val totalCorrect: Int = 0,
    val last5ResultsCsv: String = "",
    val category: String = "NEW", // "NEW" | "HARD" | "MEDIUM" | "MASTERED"
    val lastReviewAtMs: Long = 0L,
)

@Entity(
    tableName = "word_grammar_links",
    primaryKeys = ["wordId", "lessonId"],
    indices = [Index("wordId"), Index("lessonId")]
)
data class WordGrammarLinkEntity(
    val wordId: String,
    val lessonId: String,
)
