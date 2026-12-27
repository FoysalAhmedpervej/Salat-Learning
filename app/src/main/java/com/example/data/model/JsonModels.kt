package com.example.data.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class TopicsIndexJson(
    val schemaVersion: Int,
    val lastUpdated: String,
    val topics: List<TopicSummaryJson>,
)

@JsonClass(generateAdapter = true)
data class TopicSummaryJson(
    val id: String,
    val orderIndex: Int,
    val section: String, // "salat" or "surah"
    val titleBn: String,
    val titleAr: String,
    val subtitleBn: String,
    val postureKey: String, // "qiyam", "ruku", "sujud", "jalsa"
    val sourceName: String,
    val sourceRef: String,
    val verificationStatus: String, // "verified_tanzil", "verified_hadith", "needs_verification"
    val assetFile: String,
)

@JsonClass(generateAdapter = true)
data class TopicDetailJson(
    val id: String,
    val titleBn: String,
    val titleAr: String,
    val section: String,
    val postureKey: String,
    val verificationStatus: String,
    val sourceName: String,
    val sourceRef: String,
    val introBn: String,
    val introSource: String,
    val audioAttribution: String? = null,
    val audioAssetPath: String? = null,
    val grammarNotes: GrammarNotesJson,
    val words: List<WordJson>,
    val verses: List<VerseJson>,
    val extraDua: ExtraDuaJson,
    val story: StoryJson,
    val quickRevision: List<QuickRevisionJson>,
)

@JsonClass(generateAdapter = true)
data class GrammarNotesJson(
    val easy: String,
    val medium: String,
    val advanced: String,
)

@JsonClass(generateAdapter = true)
data class WordJson(
    val id: String,
    val orderIndex: Int,
    val arabic: String,
    val transliterationBn: String,
    val meaningBn: String,
    val level: String, // "easy", "medium", "advanced"
    val root: String, // e.g., "ح م د" or "—" for particles
    val partOfSpeechBn: String,
    val grammarBn: String,
    val otherQuranExampleAr: String,
    val otherQuranExampleRef: String,
    val otherQuranExampleMeaningBn: String,
)

@JsonClass(generateAdapter = true)
data class VerseJson(
    val index: Int,
    val arabic: String,
    val meaningBn: String,
    val sourceRef: String,
    val wordIds: List<String>,
)

@JsonClass(generateAdapter = true)
data class ExtraDuaJson(
    val titleBn: String,
    val arabic: String,
    val meaningBn: String,
    val source: String,
    val verificationStatus: String,
)

@JsonClass(generateAdapter = true)
data class StoryJson(
    val titleBn: String,
    val bodyBn: String,
    val source: String,
    val verificationStatus: String,
)

@JsonClass(generateAdapter = true)
data class QuickRevisionJson(
    val promptBn: String,
    val answerBn: String,
)
