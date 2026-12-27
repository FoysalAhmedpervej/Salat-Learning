package com.example

import com.example.data.local.GrammarLessonEntity
import com.example.data.local.TopicEntity
import com.example.data.local.WordEntity
import com.example.data.model.ExtraDuaJson
import com.example.data.model.GrammarExampleJson
import com.example.data.model.GrammarLessonJson
import com.example.data.model.GrammarNotesJson
import com.example.data.model.GrammarTableJson
import com.example.data.model.GrammarTermJson
import com.example.data.model.StoryJson
import com.example.data.model.TopicDetailJson
import com.example.data.model.VerseJson
import com.example.domain.BookBlock
import com.example.domain.BookContentBuilder
import com.example.domain.BookPaginationConfig
import com.example.domain.BookPaginator
import com.example.domain.BookSectionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class BookPaginatorTest {

    private fun sampleData(): Triple<List<TopicEntity>, Map<String, TopicDetailJson>, Pair<List<WordEntity>, Pair<List<GrammarLessonEntity>, Map<String, GrammarLessonJson>>>> {
        val tSalat = TopicEntity(
            id = "sana", orderIndex = 2, section = "salat", titleBn = "সানা",
            titleAr = "دعاء الاستفتاح", subtitleBn = "সুবহানাকা আল্লাহুম্মা",
            postureKey = "qiyam", sourceName = "আবু দাউদ", sourceRef = "৭৭৫",
            verificationStatus = "verified_hadith", assetFile = "sana.json",
        )
        val tSurah = TopicEntity(
            id = "asr", orderIndex = 11, section = "surah", titleBn = "সূরা আসর",
            titleAr = "سورة العصر", subtitleBn = "সময়ের শপথ",
            postureKey = "qiyam", sourceName = "তানজিল", sourceRef = "১০৩:১-৩",
            verificationStatus = "verified_tanzil", assetFile = "asr.json",
        )
        val words = (1..10).map { idx ->
            WordEntity(
                id = "w_$idx",
                topicId = if (idx <= 5) "sana" else "asr",
                orderIndex = idx,
                arabic = "كَلِمَةٌ $idx",
                transliterationBn = "কালিমাতুন $idx",
                meaningBn = "অর্থ $idx",
                level = when {
                    idx % 3 == 1 -> "easy"
                    idx % 3 == 2 -> "medium"
                    else -> "advanced"
                },
                root = "ك ل م",
                partOfSpeechBn = "বিশেষ্য",
                grammarBn = "ব্যাখ্যা $idx",
                otherQuranExampleAr = "كَلِمَةُ اللَّهِ",
                otherQuranExampleRef = "৯:৪০",
                otherQuranExampleMeaningBn = "আল্লাহর বাণী",
            )
        }
        val dSana = TopicDetailJson(
            id = "sana", titleBn = "সানা", titleAr = "دعاء الاستفتاح", section = "salat",
            postureKey = "qiyam", verificationStatus = "verified_hadith", sourceName = "আবু দাউদ",
            sourceRef = "৭৭৫", introBn = "সালাতের শুরুতে পঠিত প্রশংসা।", introSource = "আবু দাউদ ৭৭৫",
            grammarNotes = GrammarNotesJson("সহজ নোট", "মধ্যম নোট", "উন্নত নোট"),
            words = emptyList(),
            verses = listOf(VerseJson(1, "سُبْحَانَكَ اللَّهُمَّ", "হে আল্লাহ আপনি পবিত্র", "আবু দাউদ ৭৭৫", listOf("w_1"))),
            extraDua = ExtraDuaJson("অতিরিক্ত", "رَبَّنَا", "হে রব", "সূত্র", "verified_tanzil"),
            story = StoryJson("ঘটনা", "ছোট একটি শিক্ষণীয় ঘটনা।", "সূত্র", "verified_hadith"),
            quickRevision = emptyList(),
        )
        val dAsr = dSana.copy(id = "asr", titleBn = "সূরা আসর", section = "surah", verificationStatus = "verified_tanzil")
        val gBasic = GrammarLessonEntity("gr_1", 1, "basic", "হরফ ও হরকত", "الحروف", "মৌলিক", "verified", "g.json")
        val gAdv = GrammarLessonEntity("gr_2", 2, "advanced", "ই‘রাব", "الإعراب", "উন্নত", "needs_review", "g.json")
        val gDetail1 = GrammarLessonJson(
            id = "gr_1", orderIndex = 1, level = "basic", titleBn = "হরফ ও হরকত", titleAr = "الحروف",
            summaryBn = "মৌলিক", verificationStatus = "verified", explanationBn = "আরবি হরফ ও হরকতের পরিচয়।",
            glossary = listOf(GrammarTermJson("ফাতহা", "فَتْحَة", "আ-কার")),
            table = GrammarTableJson("হরকত", listOf("নাম", "চিহ্ন"), listOf(listOf("ফাতহা", "ـَ"))),
            examples = listOf(GrammarExampleJson("بِسْمِ", "بِ", "নামে", "যের যুক্ত", "১:১", "w_1")),
            commonMistakeBn = "টান কম-বেশি করা।",
            linkedWordIds = listOf("w_1", "w_2"),
            quiz = emptyList(),
        )
        val gDetail2 = gDetail1.copy(id = "gr_2", orderIndex = 2, level = "advanced", titleBn = "ই‘রাব", verificationStatus = "needs_review")
        return Triple(
            listOf(tSurah, tSalat), // intentionally unsorted to test ordering
            mapOf("sana" to dSana, "asr" to dAsr),
            words to (listOf(gAdv, gBasic) to mapOf("gr_1" to gDetail1, "gr_2" to gDetail2)),
        )
    }

    @Test
    fun assemble_ordersCoverIntroTocSalatSurahGrammarIndex() {
        val (topics, details, rest) = sampleData()
        val (words, grammarPair) = rest
        val (chapters, blocks) = BookContentBuilder.assemble(
            topics = topics,
            topicDetails = details,
            words = words,
            grammarLessons = grammarPair.first,
            grammarDetails = grammarPair.second,
        )

        assertTrue(blocks[0] is BookBlock.Cover)
        assertTrue(blocks[1] is BookBlock.Introduction)
        assertTrue(blocks[2] is BookBlock.TocChunk)

        val sectionOrder = chapters.map { it.section }
        assertEquals(
            listOf(
                BookSectionType.SALAT,
                BookSectionType.SURAH,
                BookSectionType.GRAMMAR,
                BookSectionType.GRAMMAR,
                BookSectionType.INDEX,
            ),
            sectionOrder,
        )
        // Grammar must be ordered basic -> advanced even though input was reversed
        val grammarMetas = chapters.filter { it.section == BookSectionType.GRAMMAR }
        assertEquals("grammar_gr_1", grammarMetas[0].chapterId)
        assertEquals("grammar_gr_2", grammarMetas[1].chapterId)
    }

    @Test
    fun paginate_hasNoBlankPagesAndLargerFontProducesAtLeastAsManyPages() {
        val (topics, details, rest) = sampleData()
        val (words, grammarPair) = rest
        val (chapters, blocks) = BookContentBuilder.assemble(
            topics, details, words, grammarPair.first, grammarPair.second
        )

        val smallBook = BookPaginator.paginate(
            chapters,
            blocks,
            BookPaginationConfig(fontScale = 0.85f, arabicScale = 0.85f, lineSpacing = 1.25f, isNarrowScreen = false),
        )
        val largeBook = BookPaginator.paginate(
            chapters,
            blocks,
            BookPaginationConfig(fontScale = 1.45f, arabicScale = 1.50f, lineSpacing = 1.95f, isNarrowScreen = true),
        )

        assertTrue(smallBook.pages.isNotEmpty())
        assertTrue(smallBook.pages.all { it.blocks.isNotEmpty() })
        assertTrue(largeBook.pages.all { it.blocks.isNotEmpty() })
        assertTrue(largeBook.pages.size >= smallBook.pages.size)

        // Cover is always page 1, intro is always page 2
        assertTrue(smallBook.pages[0].blocks.single() is BookBlock.Cover)
        assertTrue(smallBook.pages[1].blocks.single() is BookBlock.Introduction)
    }

    @Test
    fun anchorMapping_survivesFontSizeAndColumnChanges() {
        val (topics, details, rest) = sampleData()
        val (words, grammarPair) = rest
        val (chapters, blocks) = BookContentBuilder.assemble(
            topics, details, words, grammarPair.first, grammarPair.second
        )

        val anchor = "topic:asr:story"
        val normalBook = BookPaginator.paginate(
            chapters, blocks, BookPaginationConfig(fontScale = 1.0f, arabicScale = 1.0f, lineSpacing = 1.5f, isNarrowScreen = false)
        )
        val zoomedBook = BookPaginator.paginate(
            chapters, blocks, BookPaginationConfig(fontScale = 1.45f, arabicScale = 1.45f, lineSpacing = 1.9f, isNarrowScreen = true)
        )

        val normalIdx = normalBook.anchorToPageIndex[anchor]
        val zoomedIdx = zoomedBook.anchorToPageIndex[anchor]
        assertNotNull(normalIdx)
        assertNotNull(zoomedIdx)

        // Both mapped pages must actually contain the bookmarked/highlighted anchor!
        assertTrue(normalBook.pages[normalIdx!!].blocks.any { it.anchorId == anchor })
        assertTrue(zoomedBook.pages[zoomedIdx!!].blocks.any { it.anchorId == anchor })
    }
}
