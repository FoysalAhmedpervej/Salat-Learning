package com.example.domain

import kotlin.math.ceil

/**
 * Deterministic, pure-Kotlin pagination engine.
 * Packs BookBlocks into balanced pages based on font scale, Arabic scale,
 * line spacing, and screen width (1 vs 2 columns), while avoiding blank or
 * nearly empty orphan pages.
 *
 * All positions, bookmarks, highlights, and notes reference block anchorId
 * values so they remain accurately mapped even after re-pagination.
 */
object BookPaginator {

    private const val ORPHAN_MERGE_THRESHOLD_RATIO = 0.24f
    private const val MAX_MERGE_SLACK_RATIO = 1.24f

    fun paginate(
        chapters: List<BookChapterMeta>,
        blocks: List<BookBlock>,
        config: BookPaginationConfig,
    ): PaginatedBook {
        if (blocks.isEmpty()) {
            return PaginatedBook(
                chapters = chapters,
                pages = emptyList(),
                anchorToPageIndex = emptyMap(),
                chapterToPageIndex = emptyMap(),
                totalWordEntries = 0,
            )
        }

        val budget = config.basePageBudget.coerceAtLeast(60f)
        val rawPages = mutableListOf<MutableList<BookBlock>>()
        var current = mutableListOf<BookBlock>()
        var currentWeight = 0f

        for (block in blocks) {
            val weight = estimateWeight(block, config)

            // Front cover & intro always occupy clean dedicated pages
            val isDedicated = block is BookBlock.Cover || block is BookBlock.Introduction
            if (isDedicated) {
                if (current.isNotEmpty()) {
                    rawPages.add(current)
                    current = mutableListOf()
                    currentWeight = 0f
                }
                rawPages.add(mutableListOf(block))
                continue
            }

            if (block.forceNewPageBefore && current.isNotEmpty()) {
                rawPages.add(current)
                current = mutableListOf()
                currentWeight = 0f
            }

            if (current.isNotEmpty() && (currentWeight + weight > budget)) {
                rawPages.add(current)
                current = mutableListOf()
                currentWeight = 0f
            }

            current.add(block)
            currentWeight += weight
        }
        if (current.isNotEmpty()) {
            rawPages.add(current)
        }

        // Prevent nearly empty orphan trailing pages within the same chapter
        val merged = mergeOrphanPages(rawPages, config, budget)

        val anchorToPage = mutableMapOf<String, Int>()
        val chapterToPage = mutableMapOf<String, Int>()
        val pages = merged.mapIndexed { idx, blockList ->
            val first = blockList.first()
            blockList.forEach { b ->
                anchorToPage.putIfAbsent(b.anchorId, idx)
                chapterToPage.putIfAbsent(b.chapterId, idx)
            }
            BookPage(
                pageNumber = idx + 1,
                section = first.section,
                chapterId = first.chapterId,
                chapterTitleBn = first.chapterTitleBn,
                blocks = blockList,
                estimatedWeight = blockList.sumOf { estimateWeight(it, config).toDouble() }.toFloat(),
            )
        }

        val uniqueWords = blocks
            .filterIsInstance<BookBlock.WordIndexChunk>()
            .sumOf { it.words.size }

        return PaginatedBook(
            chapters = chapters,
            pages = pages,
            anchorToPageIndex = anchorToPage,
            chapterToPageIndex = chapterToPage,
            totalWordEntries = uniqueWords,
        )
    }

    private fun mergeOrphanPages(
        rawPages: MutableList<MutableList<BookBlock>>,
        config: BookPaginationConfig,
        budget: Float,
    ): List<List<BookBlock>> {
        if (rawPages.size <= 1) return rawPages
        val result = mutableListOf<MutableList<BookBlock>>()
        for (page in rawPages) {
            if (result.isEmpty()) {
                result.add(page)
                continue
            }
            val prev = result.last()
            val prevIsDedicated = prev.size == 1 &&
                (prev.first() is BookBlock.Cover || prev.first() is BookBlock.Introduction)
            val currIsDedicated = page.size == 1 &&
                (page.first() is BookBlock.Cover || page.first() is BookBlock.Introduction)
            if (prevIsDedicated || currIsDedicated) {
                result.add(page)
                continue
            }

            val pageWeight = page.sumOf { estimateWeight(it, config).toDouble() }.toFloat()
            val prevWeight = prev.sumOf { estimateWeight(it, config).toDouble() }.toFloat()
            val sameChapter = prev.last().chapterId == page.first().chapterId
            val sameSection = prev.last().section == page.first().section

            if (pageWeight < budget * ORPHAN_MERGE_THRESHOLD_RATIO &&
                (sameChapter || (sameSection && !page.first().forceNewPageBefore)) &&
                prevWeight + pageWeight <= budget * MAX_MERGE_SLACK_RATIO
            ) {
                prev.addAll(page)
            } else {
                result.add(page)
            }
        }
        return result
    }

    fun estimateWeight(block: BookBlock, config: BookPaginationConfig): Float {
        val bnScale = config.fontScale.coerceIn(0.8f, 1.6f)
        val arScale = config.arabicScale.coerceIn(0.8f, 1.7f)
        val spacingFactor = (config.lineSpacing / 1.50f).coerceIn(0.75f, 1.45f)
        val cols = if (config.isNarrowScreen) 1 else 2

        return when (block) {
            is BookBlock.Cover -> config.basePageBudget
            is BookBlock.Introduction -> config.basePageBudget
            is BookBlock.TocChunk -> {
                val base = 9f
                val rows = block.entries.size * (6.2f * bnScale * spacingFactor)
                base + rows
            }
            is BookBlock.TopicOverview -> {
                val header = 28f * (0.85f + 0.15f * arScale)
                val bodyLines = ceil(block.introBn.length / (50f / bnScale)).toFloat().coerceAtLeast(2f)
                header + bodyLines * 4.4f * bnScale * spacingFactor + 8f
            }
            is BookBlock.TopicVerses -> {
                val verseCost = block.verses.sumOf { v ->
                    val arLines = ceil(v.arabic.length / (28f / arScale)).toDouble().coerceAtLeast(1.0)
                    val bnLines = ceil(v.meaningBn.length / (48f / bnScale)).toDouble().coerceAtLeast(1.0)
                    arLines * 7.2 * arScale + bnLines * 4.2 * bnScale * spacingFactor + 5.0
                }.toFloat()
                6f + verseCost
            }
            is BookBlock.TopicWordsChunk -> {
                val rows = ceil(block.words.size.toFloat() / cols.toFloat())
                val perRow = (14.5f * bnScale * spacingFactor) + (4.2f * arScale)
                7f + rows * perRow
            }
            is BookBlock.TopicGrammarNotes -> {
                val totalChars = block.notes.easy.length + block.notes.medium.length + block.notes.advanced.length
                val lines = ceil(totalChars / (46f / bnScale)).toFloat().coerceAtLeast(4f)
                10f + lines * 4.4f * bnScale * spacingFactor + 12f
            }
            is BookBlock.TopicExtraDua -> {
                val arLines = ceil(block.extraDua.arabic.length / (30f / arScale)).toFloat().coerceAtLeast(1f)
                val bnLines = ceil(block.extraDua.meaningBn.length / (46f / bnScale)).toFloat().coerceAtLeast(1f)
                12f + arLines * 7.0f * arScale + bnLines * 4.5f * bnScale * spacingFactor
            }
            is BookBlock.TopicStory -> {
                val lines = ceil(block.story.bodyBn.length / (48f / bnScale)).toFloat().coerceAtLeast(3f)
                12f + lines * 4.4f * bnScale * spacingFactor
            }
            is BookBlock.GrammarOverview -> {
                val expLines = ceil(block.explanationBn.length / (48f / bnScale)).toFloat().coerceAtLeast(3f)
                val termCost = block.glossary.size * (9.0f * bnScale * spacingFactor)
                18f + expLines * 4.4f * bnScale * spacingFactor + termCost
            }
            is BookBlock.GrammarTable -> {
                val rowHeight = 7.4f * bnScale * spacingFactor
                12f + (block.table.rows.size + 1) * rowHeight
            }
            is BookBlock.GrammarExamplesChunk -> {
                val cost = block.examples.sumOf { ex ->
                    val arLines = ceil(ex.arabicFull.length / (28f / arScale)).toDouble().coerceAtLeast(1.0)
                    val bnLines = ceil((ex.meaningBn.length + ex.noteBn.length) / (46f / bnScale)).toDouble().coerceAtLeast(1.0)
                    arLines * 7.0 * arScale + bnLines * 4.1 * bnScale * spacingFactor + 6.0
                }.toFloat()
                7f + cost
            }
            is BookBlock.GrammarMistakeAndWords -> {
                val lines = ceil(block.commonMistakeBn.length / (46f / bnScale)).toFloat().coerceAtLeast(2f)
                val chipRows = ceil(block.linkedWords.size.toFloat() / 3f)
                12f + lines * 4.3f * bnScale * spacingFactor + chipRows * 8.5f
            }
            is BookBlock.WordIndexChunk -> {
                val rows = ceil(block.words.size.toFloat() / cols.toFloat())
                val perRow = (13.2f * bnScale * spacingFactor) + (3.6f * arScale)
                8f + rows * perRow
            }
        }
    }
}
