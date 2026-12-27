package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.FormatListBulleted
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookAnnotationEntity
import com.example.data.local.BookBookmarkEntity
import com.example.data.local.BookReadingStateEntity
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.WordEntity
import com.example.data.local.WordGrammarLinkEntity
import com.example.data.local.WordProgressEntity
import com.example.domain.BookBlock
import com.example.domain.BookChapterMeta
import com.example.domain.BookPaginationConfig
import com.example.domain.BookPaginator
import com.example.ui.components.WordDetailBottomSheet
import com.example.ui.theme.SalatThemeExtras
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

@Composable
fun BookScreen(
    chapters: List<BookChapterMeta>,
    blocks: List<BookBlock>,
    readingState: BookReadingStateEntity,
    bookmarks: List<BookBookmarkEntity>,
    annotations: List<BookAnnotationEntity>,
    wordProgressMap: Map<String, WordProgressEntity>,
    bookmarkedWordIds: Set<String>,
    allGrammarLessons: List<GrammarLessonEntity>,
    wordGrammarLinks: List<WordGrammarLinkEntity>,
    onUpdateReadingState: (BookReadingStateEntity) -> Unit,
    onToggleBookBookmark: (anchorId: String, chapterId: String, labelBn: String, currentlyBookmarked: Boolean) -> Unit,
    onSaveAnnotation: (existingId: Long, anchorId: String, chapterId: String, colorKey: String, excerptBn: String, noteText: String) -> Unit,
    onDeleteAnnotation: (Long) -> Unit,
    onToggleWordBookmark: (WordEntity) -> Unit,
    onOpenGrammarLesson: (GrammarLessonEntity) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scope = rememberCoroutineScope()

    var showToc by remember { mutableStateOf(false) }
    var showSearch by remember { mutableStateOf(false) }
    var showSaved by remember { mutableStateOf(false) }
    var showSettings by remember { mutableStateOf(false) }
    var selectedWord by remember { mutableStateOf<WordEntity?>(null) }
    var editingBlock by remember { mutableStateOf<BookBlock?>(null) }
    var revealedAnchors by remember { mutableStateOf(setOf<String>()) }

    // Clear per-item reveals when self-test mode flips off
    LaunchedEffect(readingState.hideMeanings) {
        if (!readingState.hideMeanings) revealedAnchors = emptySet()
    }

    if (blocks.isEmpty()) {
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val bookmarkSet = remember(bookmarks) { bookmarks.map { it.anchorId }.toSet() }
    val annotationByAnchor = remember(annotations) {
        annotations.groupBy { it.anchorId }.mapValues { (_, list) -> list.maxByOrNull { it.updatedAtMs }!! }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isNarrow = maxWidth < 340.dp
        val renderStyle = remember(
            readingState.fontScale,
            readingState.arabicScale,
            readingState.lineSpacing,
            readingState.hideMeanings,
            isNarrow,
        ) {
            BookRenderStyle(
                fontScale = readingState.fontScale,
                arabicScale = readingState.arabicScale,
                lineSpacing = readingState.lineSpacing,
                hideMeanings = readingState.hideMeanings,
                isNarrowScreen = isNarrow,
            )
        }

        val paginationConfig = remember(
            readingState.fontScale,
            readingState.arabicScale,
            readingState.lineSpacing,
            isNarrow,
        ) {
            BookPaginationConfig(
                fontScale = readingState.fontScale,
                arabicScale = readingState.arabicScale,
                lineSpacing = readingState.lineSpacing,
                isNarrowScreen = isNarrow,
                basePageBudget = 100f,
            )
        }

        val book = remember(chapters, blocks, paginationConfig) {
            BookPaginator.paginate(chapters, blocks, paginationConfig)
        }
        val chapterToPageNumber = remember(book) {
            book.chapterToPageIndex.mapValues { it.value + 1 }
        }
        val pageCount = book.pages.size.coerceAtLeast(1)

        val initialPage = remember(book) {
            book.pageIndexForAnchor(readingState.lastAnchorId).coerceIn(0, pageCount - 1)
        }
        val pagerState = rememberPagerState(initialPage = initialPage, pageCount = { pageCount })
        val scrollState = rememberLazyListState(initialFirstVisibleItemIndex = initialPage)

        // Keep saved anchor accurately aligned when font size, line spacing, or screen width re-paginates!
        var isRestoringAnchor by remember { mutableStateOf(false) }
        val latestReadingState by androidx.compose.runtime.rememberUpdatedState(readingState)

        LaunchedEffect(book, readingState.readingMode) {
            val targetIdx = book.pageIndexForAnchor(latestReadingState.lastAnchorId).coerceIn(0, pageCount - 1)
            isRestoringAnchor = true
            try {
                if (readingState.readingMode == "PAGE") {
                    if (pagerState.currentPage != targetIdx) {
                        pagerState.scrollToPage(targetIdx)
                    }
                } else {
                    if (scrollState.firstVisibleItemIndex != targetIdx) {
                        scrollState.scrollToItem(targetIdx)
                    }
                }
            } finally {
                isRestoringAnchor = false
            }
        }

        // Track active page and persist anchorId (never raw page number)
        val currentPageIdx by remember(readingState.readingMode, pagerState, scrollState) {
            derivedStateOf {
                if (readingState.readingMode == "PAGE") pagerState.currentPage
                else scrollState.firstVisibleItemIndex
            }
        }
        val safePageIdx = currentPageIdx.coerceIn(0, (book.pages.size - 1).coerceAtLeast(0))
        val activePage = book.pages.getOrNull(safePageIdx)

        LaunchedEffect(readingState.readingMode, book) {
            if (readingState.readingMode == "PAGE") {
                snapshotFlow { pagerState.settledPage }
                    .distinctUntilChanged()
                    .collect { idx ->
                        if (isRestoringAnchor) return@collect
                        val page = book.pages.getOrNull(idx) ?: return@collect
                        val curr = latestReadingState
                        if (page.primaryAnchorId != curr.lastAnchorId) {
                            onUpdateReadingState(curr.copy(lastAnchorId = page.primaryAnchorId))
                        }
                    }
            } else {
                snapshotFlow { scrollState.firstVisibleItemIndex }
                    .distinctUntilChanged()
                    .collect { idx ->
                        if (isRestoringAnchor) return@collect
                        val page = book.pages.getOrNull(idx) ?: return@collect
                        val curr = latestReadingState
                        if (page.primaryAnchorId != curr.lastAnchorId) {
                            onUpdateReadingState(curr.copy(lastAnchorId = page.primaryAnchorId))
                        }
                    }
            }
        }

        fun jumpToPage(idx: Int) {
            val clamped = idx.coerceIn(0, pageCount - 1)
            val targetAnchor = book.pages.getOrNull(clamped)?.primaryAnchorId ?: "front:cover"
            onUpdateReadingState(readingState.copy(lastAnchorId = targetAnchor))
            scope.launch {
                if (readingState.readingMode == "PAGE") {
                    pagerState.animateScrollToPage(clamped)
                } else {
                    scrollState.scrollToItem(clamped)
                }
            }
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Book Header Toolbar
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activePage?.chapterTitleBn ?: "সালাত আরবি বই",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "পৃষ্ঠা ${safePageIdx + 1} / $pageCount • ${activePage?.section?.labelBn.orEmpty()}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        IconButton(
                            onClick = { onUpdateReadingState(readingState.copy(hideMeanings = !readingState.hideMeanings)) },
                            modifier = Modifier.testTag("book_selftest_toggle"),
                        ) {
                            Icon(
                                imageVector = if (readingState.hideMeanings) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = if (readingState.hideMeanings) "বাংলা অর্থ দেখান" else "বাংলা অর্থ লুকান",
                                tint = if (readingState.hideMeanings) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { showToc = true },
                            modifier = Modifier.testTag("book_toc_button"),
                        ) {
                            Icon(Icons.Outlined.FormatListBulleted, contentDescription = "সূচিপত্র")
                        }
                        IconButton(
                            onClick = { showSearch = true },
                            modifier = Modifier.testTag("book_search_button"),
                        ) {
                            Icon(Icons.Outlined.Search, contentDescription = "বইয়ে খুঁজুন")
                        }
                        IconButton(
                            onClick = { showSaved = true },
                            modifier = Modifier.testTag("book_saved_button"),
                        ) {
                            Icon(
                                Icons.Outlined.BookmarkBorder,
                                contentDescription = "বুকমার্ক ও নোট",
                                tint = if (bookmarks.isNotEmpty() || annotations.isNotEmpty())
                                    SalatThemeExtras.colors.goldAccent
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        IconButton(
                            onClick = { showSettings = true },
                            modifier = Modifier.testTag("book_settings_button"),
                        ) {
                            Icon(Icons.Outlined.Tune, contentDescription = "পড়ার সেটিংস")
                        }
                    }
                    LinearProgressIndicator(
                        progress = { ((safePageIdx + 1).toFloat() / pageCount.toFloat()).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }

            // Reader Body: Page Swipe or Continuous Scroll
            if (readingState.readingMode == "PAGE") {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("book_horizontal_pager"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    pageSpacing = 12.dp,
                ) { pageIdx ->
                    val page = book.pages[pageIdx]
                    BookPageCard(
                        pageNumber = page.pageNumber,
                        totalPages = pageCount,
                        chapterTitleBn = page.chapterTitleBn,
                        sectionLabelBn = page.section.labelBn,
                        blocks = page.blocks,
                        style = renderStyle,
                        bookmarkSet = bookmarkSet,
                        annotationByAnchor = annotationByAnchor,
                        revealedAnchors = revealedAnchors,
                        chapterToPageNumber = chapterToPageNumber,
                        onRevealAnchor = { a -> revealedAnchors = revealedAnchors + a },
                        onJumpToChapter = { chId -> jumpToPage(book.pageIndexForChapter(chId)) },
                        onWordClick = { w -> selectedWord = w },
                        onToggleBookmark = { b ->
                            onToggleBookBookmark(b.anchorId, b.chapterId, b.labelBn, b.anchorId in bookmarkSet)
                        },
                        onOpenAnnotation = { b -> editingBlock = b },
                        scrollable = true,
                    )
                }
            } else {
                LazyColumn(
                    state = scrollState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .testTag("book_scroll_list"),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    itemsIndexed(book.pages, key = { _, p -> p.pageNumber }) { _, page ->
                        BookPageCard(
                            pageNumber = page.pageNumber,
                            totalPages = pageCount,
                            chapterTitleBn = page.chapterTitleBn,
                            sectionLabelBn = page.section.labelBn,
                            blocks = page.blocks,
                            style = renderStyle,
                            bookmarkSet = bookmarkSet,
                            annotationByAnchor = annotationByAnchor,
                            revealedAnchors = revealedAnchors,
                            chapterToPageNumber = chapterToPageNumber,
                            onRevealAnchor = { a -> revealedAnchors = revealedAnchors + a },
                            onJumpToChapter = { chId -> jumpToPage(book.pageIndexForChapter(chId)) },
                            onWordClick = { w -> selectedWord = w },
                            onToggleBookmark = { b ->
                                onToggleBookBookmark(b.anchorId, b.chapterId, b.labelBn, b.anchorId in bookmarkSet)
                            },
                            onOpenAnnotation = { b -> editingBlock = b },
                            scrollable = false,
                        )
                    }
                }
            }
        }

        // Modals
        if (showToc) {
            BookTocSheet(
                book = book,
                currentChapterId = activePage?.chapterId.orEmpty(),
                onSelectPage = ::jumpToPage,
                onDismiss = { showToc = false },
            )
        }
        if (showSearch) {
            BookSearchSheet(
                book = book,
                annotations = annotations,
                onSelectPage = ::jumpToPage,
                onDismiss = { showSearch = false },
            )
        }
        if (showSaved) {
            BookSavedSheet(
                book = book,
                bookmarks = bookmarks,
                annotations = annotations,
                onSelectPage = ::jumpToPage,
                onRemoveBookmark = { anchorId ->
                    onToggleBookBookmark(anchorId, "", "", true)
                },
                onEditAnnotation = { ann ->
                    val pageIdx = book.pageIndexForAnchor(ann.anchorId)
                    jumpToPage(pageIdx)
                    val blk = book.pages.getOrNull(pageIdx)?.blocks?.firstOrNull { it.anchorId == ann.anchorId }
                    if (blk != null) editingBlock = blk
                },
                onDeleteAnnotation = onDeleteAnnotation,
                onDismiss = { showSaved = false },
            )
        }
        if (showSettings) {
            BookSettingsSheet(
                readingState = readingState,
                currentPageNumber = safePageIdx + 1,
                totalPages = pageCount,
                onUpdateState = onUpdateReadingState,
                onJumpToPageNumber = { targetNo -> jumpToPage(targetNo - 1) },
                onDismiss = { showSettings = false },
            )
        }
        editingBlock?.let { blk ->
            val existing = annotationByAnchor[blk.anchorId]
            BookAnnotationEditorSheet(
                excerptBn = blk.labelBn,
                existing = existing,
                onSave = { colorKey, noteText ->
                    onSaveAnnotation(
                        existing?.id ?: 0L,
                        blk.anchorId,
                        blk.chapterId,
                        colorKey,
                        blk.labelBn,
                        noteText,
                    )
                },
                onDelete = if (existing != null) { { onDeleteAnnotation(existing.id) } } else null,
                onDismiss = { editingBlock = null },
            )
        }
        selectedWord?.let { w ->
            val linkedLessons = remember(allGrammarLessons, wordGrammarLinks, w.id) {
                val byId = allGrammarLessons.associateBy { it.id }
                wordGrammarLinks
                    .filter { it.wordId == w.id }
                    .mapNotNull { byId[it.lessonId] }
                    .sortedBy { it.orderIndex }
            }
            WordDetailBottomSheet(
                word = w,
                progress = wordProgressMap[w.id],
                isBookmarked = w.id in bookmarkedWordIds,
                linkedGrammarLessons = linkedLessons,
                onOpenGrammarLesson = { lesson ->
                    selectedWord = null
                    onOpenGrammarLesson(lesson)
                },
                onToggleBookmark = { onToggleWordBookmark(w) },
                onDismiss = { selectedWord = null },
            )
        }
    }
}

@Composable
private fun BookPageCard(
    pageNumber: Int,
    totalPages: Int,
    chapterTitleBn: String,
    sectionLabelBn: String,
    blocks: List<BookBlock>,
    style: BookRenderStyle,
    bookmarkSet: Set<String>,
    annotationByAnchor: Map<String, BookAnnotationEntity>,
    revealedAnchors: Set<String>,
    chapterToPageNumber: Map<String, Int>,
    onRevealAnchor: (String) -> Unit,
    onJumpToChapter: (String) -> Unit,
    onWordClick: (WordEntity) -> Unit,
    onToggleBookmark: (BookBlock) -> Unit,
    onOpenAnnotation: (BookBlock) -> Unit,
    scrollable: Boolean,
) {
    Surface(
        modifier = if (scrollable) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
        tonalElevation = 1.dp,
    ) {
        Column(modifier = if (scrollable) Modifier.fillMaxSize() else Modifier.fillMaxWidth()) {
            // Running Header (except cover page)
            if (blocks.firstOrNull() !is BookBlock.Cover) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = sectionLabelBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = chapterTitleBn,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            }

            // Page Content
            val contentModifier = if (scrollable) {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            } else {
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            }

            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                blocks.forEachIndexed { idx, block ->
                    if (idx > 0) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.22f))
                    }
                    BookBlockView(
                        block = block,
                        style = style,
                        isBookmarked = block.anchorId in bookmarkSet,
                        annotation = annotationByAnchor[block.anchorId],
                        revealedAnchors = revealedAnchors,
                        chapterToPageNumber = chapterToPageNumber,
                        onRevealAnchor = onRevealAnchor,
                        onJumpToChapter = onJumpToChapter,
                        onWordClick = onWordClick,
                        onToggleBookmark = { onToggleBookmark(block) },
                        onOpenAnnotation = { onOpenAnnotation(block) },
                    )
                }
                Spacer(Modifier.height(4.dp))
            }

            // Running Footer with centered page number
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.28f))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "— $pageNumber / $totalPages —",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}
