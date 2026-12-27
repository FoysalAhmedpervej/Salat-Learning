package com.example.domain

import com.example.data.local.WordEntity
import com.example.data.model.ExtraDuaJson
import com.example.data.model.GrammarExampleJson
import com.example.data.model.GrammarNotesJson
import com.example.data.model.GrammarTableJson
import com.example.data.model.GrammarTermJson
import com.example.data.model.StoryJson
import com.example.data.model.VerseJson

enum class BookSectionType(val labelBn: String) {
    FRONT("মুখবন্ধ ও সূচিপত্র"),
    SALAT("সালাতের দোয়াসমূহ"),
    SURAH("ছোট সূরাসমূহ"),
    GRAMMAR("আরবি ব্যাকরণ (মৌলিক থেকে উন্নত)"),
    INDEX("শব্দসূচি"),
}

data class BookChapterMeta(
    val chapterId: String,
    val section: BookSectionType,
    val chapterNumber: Int, // 0 for front matter
    val titleBn: String,
    val titleAr: String,
    val subtitleBn: String,
    val firstAnchorId: String,
    val verificationStatus: String = "verified",
)

sealed class BookBlock {
    abstract val anchorId: String
    abstract val chapterId: String
    abstract val chapterTitleBn: String
    abstract val section: BookSectionType
    abstract val forceNewPageBefore: Boolean
    abstract val searchableText: String
    abstract val labelBn: String

    data class Cover(
        override val anchorId: String = "front:cover",
        override val chapterId: String = "front_cover",
        override val chapterTitleBn: String = "প্রচ্ছদ",
        override val section: BookSectionType = BookSectionType.FRONT,
        val totalSalatChapters: Int,
        val totalSurahChapters: Int,
        val totalGrammarChapters: Int,
        val totalWords: Int,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = true
        override val labelBn: String = "প্রচ্ছদ — সালাত আরবি বই"
        override val searchableText: String = "সালাত আরবি বই প্রচ্ছদ সূচনা"
    }

    data class Introduction(
        override val anchorId: String = "front:intro",
        override val chapterId: String = "front_intro",
        override val chapterTitleBn: String = "ভূমিকা",
        override val section: BookSectionType = BookSectionType.FRONT,
        val unverifiedCount: Int,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = true
        override val labelBn: String = "ভূমিকা ও পড়ার নির্দেশিকা"
        override val searchableText: String =
            "ভূমিকা পড়ার নিয়ম সেলফ টেস্ট অফলাইন তানজিল হাদিস যাচাই নির্দেশিকা"
    }

    data class TocChunk(
        override val anchorId: String,
        override val chapterId: String = "front_toc",
        override val chapterTitleBn: String = "সূচিপত্র",
        override val section: BookSectionType = BookSectionType.FRONT,
        val groupTitleBn: String,
        val entries: List<BookChapterMeta>,
        val isFirstTocBlock: Boolean,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = isFirstTocBlock
        override val labelBn: String = "সূচিপত্র — $groupTitleBn"
        override val searchableText: String =
            (listOf(groupTitleBn) + entries.flatMap { listOf(it.titleBn, it.titleAr, it.subtitleBn) })
                .joinToString(" ")
    }

    data class TopicOverview(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType,
        val chapterNumber: Int,
        val titleAr: String,
        val postureKey: String,
        val introBn: String,
        val introSource: String,
        val sourceName: String,
        val sourceRef: String,
        val verificationStatus: String,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = true
        override val labelBn: String = "$chapterTitleBn — পরিচিতি"
        override val searchableText: String =
            "$chapterTitleBn $titleAr $introBn $introSource $sourceName $sourceRef"
    }

    data class TopicVerses(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType,
        val verses: List<VerseJson>,
        val verificationStatus: String,
        val isContinued: Boolean = false,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — পূর্ণ আরবি ও অর্থ"
        override val searchableText: String =
            verses.joinToString(" ") { "${it.arabic} ${it.meaningBn} ${it.sourceRef}" }
    }

    data class TopicWordsChunk(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType,
        val groupHeadingBn: String,
        val words: List<WordEntity>,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — শব্দার্থ ($groupHeadingBn)"
        override val searchableText: String =
            words.joinToString(" ") { "${it.arabic} ${it.meaningBn} ${it.transliterationBn} ${it.root} ${it.grammarBn}" }
    }

    data class TopicGrammarNotes(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType,
        val notes: GrammarNotesJson,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — ব্যাকরণ নোট"
        override val searchableText: String =
            "ব্যাকরণ নোট ${notes.easy} ${notes.medium} ${notes.advanced}"
    }

    data class TopicExtraDua(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType,
        val extraDua: ExtraDuaJson,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — অতিরিক্ত দোয়া"
        override val searchableText: String =
            "${extraDua.titleBn} ${extraDua.arabic} ${extraDua.meaningBn} ${extraDua.source}"
    }

    data class TopicStory(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType,
        val story: StoryJson,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — ঘটনা ও শিক্ষা"
        override val searchableText: String =
            "${story.titleBn} ${story.bodyBn} ${story.source}"
    }

    data class GrammarOverview(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType = BookSectionType.GRAMMAR,
        val chapterNumber: Int,
        val level: String,
        val titleAr: String,
        val summaryBn: String,
        val explanationBn: String,
        val glossary: List<GrammarTermJson>,
        val verificationStatus: String,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = true
        override val labelBn: String = "$chapterTitleBn — ব্যাখ্যা ও পরিভাষা"
        override val searchableText: String =
            "$chapterTitleBn $titleAr $summaryBn $explanationBn " +
                glossary.joinToString(" ") { "${it.termBn} ${it.termAr} ${it.definitionBn}" }
    }

    data class GrammarTable(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType = BookSectionType.GRAMMAR,
        val table: GrammarTableJson,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — ছক ও উদাহরণ"
        override val searchableText: String =
            table.titleBn + " " + table.headers.joinToString(" ") + " " +
                table.rows.flatten().joinToString(" ")
    }

    data class GrammarExamplesChunk(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType = BookSectionType.GRAMMAR,
        val examples: List<GrammarExampleJson>,
        val headingBn: String,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — $headingBn"
        override val searchableText: String =
            examples.joinToString(" ") { "${it.arabicFull} ${it.meaningBn} ${it.noteBn} ${it.sourceRef}" }
    }

    data class GrammarMistakeAndWords(
        override val anchorId: String,
        override val chapterId: String,
        override val chapterTitleBn: String,
        override val section: BookSectionType = BookSectionType.GRAMMAR,
        val commonMistakeBn: String,
        val linkedWords: List<WordEntity>,
        val verificationStatus: String,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = false
        override val labelBn: String = "$chapterTitleBn — সাধারণ ভুল ও শব্দ"
        override val searchableText: String =
            "সাধারণ ভুল $commonMistakeBn " + linkedWords.joinToString(" ") { "${it.arabic} ${it.meaningBn}" }
    }

    data class WordIndexChunk(
        override val anchorId: String,
        override val chapterId: String = "word_index",
        override val chapterTitleBn: String = "শব্দসূচি",
        override val section: BookSectionType = BookSectionType.INDEX,
        val headingBn: String,
        val words: List<WordEntity>,
        val isFirstIndexBlock: Boolean,
    ) : BookBlock() {
        override val forceNewPageBefore: Boolean = isFirstIndexBlock
        override val labelBn: String = "শব্দসূচি — $headingBn"
        override val searchableText: String =
            words.joinToString(" ") { "${it.arabic} ${it.meaningBn} ${it.transliterationBn} ${it.root}" }
    }
}

data class BookPaginationConfig(
    val fontScale: Float = 1.0f,
    val arabicScale: Float = 1.0f,
    val lineSpacing: Float = 1.50f,
    val isNarrowScreen: Boolean = false,
    val basePageBudget: Float = 100f,
)

data class BookPage(
    val pageNumber: Int, // 1-based
    val section: BookSectionType,
    val chapterId: String,
    val chapterTitleBn: String,
    val blocks: List<BookBlock>,
    val estimatedWeight: Float,
) {
    val primaryAnchorId: String
        get() = blocks.firstOrNull()?.anchorId ?: "front:cover"
}

data class PaginatedBook(
    val chapters: List<BookChapterMeta>,
    val pages: List<BookPage>,
    val anchorToPageIndex: Map<String, Int>,
    val chapterToPageIndex: Map<String, Int>,
    val totalWordEntries: Int,
) {
    fun pageIndexForAnchor(anchorId: String): Int =
        anchorToPageIndex[anchorId] ?: 0

    fun pageIndexForChapter(chapterId: String): Int =
        chapterToPageIndex[chapterId] ?: 0
}
