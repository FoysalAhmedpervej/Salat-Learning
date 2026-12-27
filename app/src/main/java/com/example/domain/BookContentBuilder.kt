package com.example.domain

import com.example.data.local.GrammarLessonEntity
import com.example.data.local.TopicEntity
import com.example.data.local.WordEntity
import com.example.data.model.GrammarLessonJson
import com.example.data.model.TopicDetailJson

/**
 * Assembles the complete Bangla book directly from the app's existing lesson data
 * (topics, topic JSON details, grammar lessons, and words) with ZERO duplication.
 * Order: Cover -> Introduction -> TOC -> Salat duas -> Surahs -> Grammar (basic..advanced) -> Word Index.
 */
object BookContentBuilder {

    fun assemble(
        topics: List<TopicEntity>,
        topicDetails: Map<String, TopicDetailJson>,
        words: List<WordEntity>,
        grammarLessons: List<GrammarLessonEntity>,
        grammarDetails: Map<String, GrammarLessonJson>,
    ): Pair<List<BookChapterMeta>, List<BookBlock>> {
        val salatTopics = topics.filter { it.section == "salat" }.sortedBy { it.orderIndex }
        val surahTopics = topics.filter { it.section == "surah" }.sortedBy { it.orderIndex }
        val levelRank = mapOf("basic" to 0, "intermediate" to 1, "advanced" to 2)
        val sortedGrammar = grammarLessons.sortedWith(
            compareBy({ levelRank[it.level] ?: 3 }, { it.orderIndex })
        )

        val wordsByTopic = words.groupBy { it.topicId }
        val wordsById = words.associateBy { it.id }

        val chapters = mutableListOf<BookChapterMeta>()
        var chapterNo = 0

        val salatMetas = salatTopics.map { t ->
            chapterNo++
            BookChapterMeta(
                chapterId = "topic_${t.id}",
                section = BookSectionType.SALAT,
                chapterNumber = chapterNo,
                titleBn = t.titleBn,
                titleAr = t.titleAr,
                subtitleBn = t.subtitleBn,
                firstAnchorId = "topic:${t.id}:overview",
                verificationStatus = t.verificationStatus,
            )
        }
        val surahMetas = surahTopics.map { t ->
            chapterNo++
            BookChapterMeta(
                chapterId = "topic_${t.id}",
                section = BookSectionType.SURAH,
                chapterNumber = chapterNo,
                titleBn = t.titleBn,
                titleAr = t.titleAr,
                subtitleBn = t.subtitleBn,
                firstAnchorId = "topic:${t.id}:overview",
                verificationStatus = t.verificationStatus,
            )
        }
        val grammarMetas = sortedGrammar.map { g ->
            chapterNo++
            BookChapterMeta(
                chapterId = "grammar_${g.id}",
                section = BookSectionType.GRAMMAR,
                chapterNumber = chapterNo,
                titleBn = g.titleBn,
                titleAr = g.titleAr,
                subtitleBn = when (g.level) {
                    "basic" -> "মৌলিক • ${g.summaryBn}"
                    "intermediate" -> "মধ্যম • ${g.summaryBn}"
                    else -> "উন্নত • ${g.summaryBn}"
                },
                firstAnchorId = "grammar:${g.id}:overview",
                verificationStatus = g.verificationStatus,
            )
        }
        val indexMeta = BookChapterMeta(
            chapterId = "word_index",
            section = BookSectionType.INDEX,
            chapterNumber = ++chapterNo,
            titleBn = "শব্দসূচি (Word Index)",
            titleAr = "فِهْرِسُ الكَلِمَاتِ",
            subtitleBn = "মূল অক্ষর ও আরবি বর্ণক্রমে সাজানো ${words.size}টি শব্দ",
            firstAnchorId = "index:0",
            verificationStatus = "verified",
        )

        chapters.addAll(salatMetas)
        chapters.addAll(surahMetas)
        chapters.addAll(grammarMetas)
        chapters.add(indexMeta)

        val unverifiedCount = topics.count { it.verificationStatus == "needs_verification" } +
            sortedGrammar.count { it.verificationStatus == "needs_review" }

        val blocks = mutableListOf<BookBlock>()

        // 1. Cover & Introduction
        blocks.add(
            BookBlock.Cover(
                totalSalatChapters = salatTopics.size,
                totalSurahChapters = surahTopics.size,
                totalGrammarChapters = sortedGrammar.size,
                totalWords = words.size,
            )
        )
        blocks.add(BookBlock.Introduction(unverifiedCount = unverifiedCount))

        // 2. Table of Contents (grouped cleanly for scannability)
        blocks.add(
            BookBlock.TocChunk(
                anchorId = "front:toc:salat",
                groupTitleBn = "সালাতের দোয়াসমূহ",
                entries = salatMetas,
                isFirstTocBlock = true,
            )
        )
        blocks.add(
            BookBlock.TocChunk(
                anchorId = "front:toc:surah",
                groupTitleBn = "ছোট সূরাসমূহ",
                entries = surahMetas,
                isFirstTocBlock = false,
            )
        )
        sortedGrammar.chunked(7).forEachIndexed { idx, chunk ->
            val ids = chunk.map { "grammar_${it.id}" }.toSet()
            val metas = grammarMetas.filter { it.chapterId in ids }
            val title = when (idx) {
                0 -> "ব্যাকরণ — মৌলিক ও মধ্যম"
                1 -> "ব্যাকরণ — মধ্যম ও উন্নত"
                else -> "ব্যাকরণ — উন্নত অধ্যায়"
            }
            blocks.add(
                BookBlock.TocChunk(
                    anchorId = "front:toc:grammar:$idx",
                    groupTitleBn = title,
                    entries = metas,
                    isFirstTocBlock = false,
                )
            )
        }
        blocks.add(
            BookBlock.TocChunk(
                anchorId = "front:toc:index",
                groupTitleBn = "পরিশিষ্ট ও শব্দসূচি",
                entries = listOf(indexMeta),
                isFirstTocBlock = false,
            )
        )

        // 3. Salat duas & 4. Surahs chapters
        fun appendTopicChapters(topicList: List<TopicEntity>, metas: List<BookChapterMeta>, section: BookSectionType) {
            topicList.forEachIndexed { i, topic ->
                val detail = topicDetails[topic.id]
                val meta = metas[i]
                blocks.add(
                    BookBlock.TopicOverview(
                        anchorId = "topic:${topic.id}:overview",
                        chapterId = meta.chapterId,
                        chapterTitleBn = topic.titleBn,
                        section = section,
                        chapterNumber = meta.chapterNumber,
                        titleAr = topic.titleAr,
                        postureKey = topic.postureKey,
                        introBn = detail?.introBn ?: topic.subtitleBn,
                        introSource = detail?.introSource ?: topic.sourceRef,
                        sourceName = detail?.sourceName ?: topic.sourceName,
                        sourceRef = detail?.sourceRef ?: topic.sourceRef,
                        verificationStatus = detail?.verificationStatus ?: topic.verificationStatus,
                    )
                )
                if (detail != null) {
                    if (detail.verses.isNotEmpty()) {
                        detail.verses.chunked(3).forEachIndexed { vIdx, vChunk ->
                            blocks.add(
                                BookBlock.TopicVerses(
                                    anchorId = "topic:${topic.id}:verses:$vIdx",
                                    chapterId = meta.chapterId,
                                    chapterTitleBn = topic.titleBn,
                                    section = section,
                                    verses = vChunk,
                                    verificationStatus = detail.verificationStatus,
                                    isContinued = vIdx > 0,
                                )
                            )
                        }
                    }

                    val topicWords = wordsByTopic[topic.id].orEmpty().sortedBy { it.orderIndex }
                    val grouped = listOf(
                        "easy" to "সহজ শব্দ",
                        "medium" to "মধ্যম শব্দ",
                        "advanced" to "উন্নত শব্দ",
                    )
                    grouped.forEach { (levelKey, label) ->
                        val levelWords = topicWords.filter { it.level == levelKey }
                        levelWords.chunked(6).forEachIndexed { wIdx, wChunk ->
                            val heading = if (wIdx == 0) label else "$label (চলমান)"
                            blocks.add(
                                BookBlock.TopicWordsChunk(
                                    anchorId = "topic:${topic.id}:words:$levelKey:$wIdx",
                                    chapterId = meta.chapterId,
                                    chapterTitleBn = topic.titleBn,
                                    section = section,
                                    groupHeadingBn = heading,
                                    words = wChunk,
                                )
                            )
                        }
                    }

                    blocks.add(
                        BookBlock.TopicGrammarNotes(
                            anchorId = "topic:${topic.id}:grammar",
                            chapterId = meta.chapterId,
                            chapterTitleBn = topic.titleBn,
                            section = section,
                            notes = detail.grammarNotes,
                        )
                    )
                    blocks.add(
                        BookBlock.TopicExtraDua(
                            anchorId = "topic:${topic.id}:extra_dua",
                            chapterId = meta.chapterId,
                            chapterTitleBn = topic.titleBn,
                            section = section,
                            extraDua = detail.extraDua,
                        )
                    )
                    blocks.add(
                        BookBlock.TopicStory(
                            anchorId = "topic:${topic.id}:story",
                            chapterId = meta.chapterId,
                            chapterTitleBn = topic.titleBn,
                            section = section,
                            story = detail.story,
                        )
                    )
                }
            }
        }

        appendTopicChapters(salatTopics, salatMetas, BookSectionType.SALAT)
        appendTopicChapters(surahTopics, surahMetas, BookSectionType.SURAH)

        // 5. Grammar chapters (Basic -> Intermediate -> Advanced)
        sortedGrammar.forEachIndexed { i, lesson ->
            val detail = grammarDetails[lesson.id]
            val meta = grammarMetas[i]
            blocks.add(
                BookBlock.GrammarOverview(
                    anchorId = "grammar:${lesson.id}:overview",
                    chapterId = meta.chapterId,
                    chapterTitleBn = lesson.titleBn,
                    chapterNumber = meta.chapterNumber,
                    level = lesson.level,
                    titleAr = lesson.titleAr,
                    summaryBn = lesson.summaryBn,
                    explanationBn = detail?.explanationBn ?: lesson.summaryBn,
                    glossary = detail?.glossary.orEmpty(),
                    verificationStatus = detail?.verificationStatus ?: lesson.verificationStatus,
                )
            )
            if (detail != null) {
                blocks.add(
                    BookBlock.GrammarTable(
                        anchorId = "grammar:${lesson.id}:table",
                        chapterId = meta.chapterId,
                        chapterTitleBn = lesson.titleBn,
                        table = detail.table,
                    )
                )
                detail.examples.chunked(3).forEachIndexed { eIdx, exChunk ->
                    blocks.add(
                        BookBlock.GrammarExamplesChunk(
                            anchorId = "grammar:${lesson.id}:examples:$eIdx",
                            chapterId = meta.chapterId,
                            chapterTitleBn = lesson.titleBn,
                            examples = exChunk,
                            headingBn = if (eIdx == 0) "কুরআন ও দোয়া থেকে উদাহরণ" else "আরও উদাহরণ",
                        )
                    )
                }
                val linked = detail.linkedWordIds.mapNotNull { wordsById[it] }
                blocks.add(
                    BookBlock.GrammarMistakeAndWords(
                        anchorId = "grammar:${lesson.id}:mistake",
                        chapterId = meta.chapterId,
                        chapterTitleBn = lesson.titleBn,
                        commonMistakeBn = detail.commonMistakeBn,
                        linkedWords = linked,
                        verificationStatus = detail.verificationStatus,
                    )
                )
            }
        }

        // 6. Word Index (sorted alphabetically by root, particles last)
        val sortedWords = words.sortedWith(
            compareBy<WordEntity>(
                { it.root == "—" || it.root.isBlank() },
                { it.root },
                { it.arabic },
            )
        )
        sortedWords.chunked(8).forEachIndexed { idx, chunk ->
            val firstLabel = chunk.firstOrNull()?.root?.takeIf { it != "—" && it.isNotBlank() } ?: "অব্যয় ও অন্যান্য"
            val lastLabel = chunk.lastOrNull()?.root?.takeIf { it != "—" && it.isNotBlank() } ?: "অব্যয় ও অন্যান্য"
            val heading = if (firstLabel == lastLabel) firstLabel else "$firstLabel — $lastLabel"
            blocks.add(
                BookBlock.WordIndexChunk(
                    anchorId = "index:$idx",
                    headingBn = heading,
                    words = chunk,
                    isFirstIndexBlock = idx == 0,
                )
            )
        }

        return chapters to blocks
    }
}
