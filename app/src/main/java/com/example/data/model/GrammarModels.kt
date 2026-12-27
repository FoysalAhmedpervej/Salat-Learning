package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class GrammarBundleJson(
    val schemaVersion: Int,
    val lastUpdated: String,
    val lessons: List<GrammarLessonJson>,
)

@JsonClass(generateAdapter = true)
data class GrammarLessonJson(
    val id: String,
    val orderIndex: Int,
    val level: String, // "basic" | "intermediate" | "advanced"
    val titleBn: String,
    val titleAr: String,
    val summaryBn: String,
    val verificationStatus: String, // "verified" | "needs_review"
    val explanationBn: String,
    val glossary: List<GrammarTermJson>,
    val table: GrammarTableJson,
    val examples: List<GrammarExampleJson>,
    val commonMistakeBn: String,
    val linkedWordIds: List<String>,
    val quiz: List<GrammarQuizQuestionJson>,
)

@JsonClass(generateAdapter = true)
data class GrammarTermJson(
    val termBn: String,
    val termAr: String,
    val definitionBn: String,
)

@JsonClass(generateAdapter = true)
data class GrammarTableJson(
    val titleBn: String,
    val headers: List<String>,
    val rows: List<List<String>>,
)

@JsonClass(generateAdapter = true)
data class GrammarExampleJson(
    val arabicFull: String,
    val highlightArabic: String,
    val meaningBn: String,
    val noteBn: String,
    val sourceRef: String,
    val linkedWordId: String? = null,
)

@JsonClass(generateAdapter = true)
data class GrammarQuizQuestionJson(
    val id: String,
    val promptBn: String,
    val promptArabic: String? = null,
    val options: List<String>,
    val correctIndex: Int,
    val explanationBn: String,
)
