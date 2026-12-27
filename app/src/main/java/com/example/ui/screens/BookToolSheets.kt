package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.BookAnnotationEntity
import com.example.data.local.BookBookmarkEntity
import com.example.data.local.BookReadingStateEntity
import com.example.domain.BookBlock
import com.example.domain.BookSectionType
import com.example.domain.PaginatedBook

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookTocSheet(
    book: PaginatedBook,
    currentChapterId: String,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "সূচিপত্র (${book.pages.size} পৃষ্ঠা)",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                )
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "বন্ধ করুন")
                }
            }
            val frontItems = listOf(
                "প্রচ্ছদ" to "front:cover",
                "ভূমিকা ও পড়ার নির্দেশিকা" to "front:intro",
                "বইয়ের সূচিপত্র" to "front:toc:salat",
            )
            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                items(frontItems) { (title, anchor) ->
                    val pageIdx = book.pageIndexForAnchor(anchor)
                    TocRowItem(
                        title = title,
                        subtitle = "মুখবন্ধ",
                        pageNo = pageIdx + 1,
                        active = false,
                        onClick = { onSelectPage(pageIdx); onDismiss() },
                    )
                }
                val sections = listOf(
                    BookSectionType.SALAT,
                    BookSectionType.SURAH,
                    BookSectionType.GRAMMAR,
                    BookSectionType.INDEX,
                )
                sections.forEach { sec ->
                    val itemsInSec = book.chapters.filter { it.section == sec }
                    if (itemsInSec.isNotEmpty()) {
                        item {
                            Text(
                                text = sec.labelBn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.padding(top = 8.dp, bottom = 2.dp),
                            )
                        }
                        items(itemsInSec, key = { it.chapterId }) { ch ->
                            val pageIdx = book.pageIndexForChapter(ch.chapterId)
                            TocRowItem(
                                title = "${ch.chapterNumber}. ${ch.titleBn}",
                                subtitle = ch.subtitleBn,
                                pageNo = pageIdx + 1,
                                active = ch.chapterId == currentChapterId,
                                onClick = { onSelectPage(pageIdx); onDismiss() },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TocRowItem(
    title: String,
    subtitle: String,
    pageNo: Int,
    active: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = if (active) MaterialTheme.colorScheme.primaryContainer
        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                    ),
                    color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (active) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = "পৃ. $pageNo",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = if (active) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSearchSheet(
    book: PaginatedBook,
    annotations: List<BookAnnotationEntity>,
    onSelectPage: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var query by remember { mutableStateOf("") }
    val trimmed = query.trim().lowercase()

    val results = remember(book, annotations, trimmed) {
        if (trimmed.isEmpty()) emptyList()
        else {
            val blockHits = book.pages.flatMapIndexed { pageIdx, page ->
                page.blocks.filter { b ->
                    b !is BookBlock.TocChunk &&
                        (b.searchableText.lowercase().contains(trimmed) ||
                            b.labelBn.lowercase().contains(trimmed))
                }.map { b -> Triple(pageIdx, b.labelBn, b.chapterTitleBn) }
            }
            val noteHits = annotations
                .filter { it.noteText.lowercase().contains(trimmed) }
                .map { a ->
                    val pageIdx = book.pageIndexForAnchor(a.anchorId)
                    Triple(pageIdx, "ব্যক্তিগত নোট: ${a.noteText}", "নোট")
                }
            (noteHits + blockHits).distinctBy { it.first to it.second }.take(40)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 520.dp)
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "বইয়ে অনুসন্ধান (অফলাইন)",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("আরবি, বাংলা অর্থ, মূল অক্ষর, ব্যাকরণ বা নোট...") },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_search_input"),
            )
            if (trimmed.isEmpty()) {
                Text(
                    text = "যেকোনো দোয়া, সূরার শব্দ, ব্যাকরণ পরিভাষা বা নিজের নোট লিখে খুঁজুন।",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (results.isEmpty()) {
                Text(
                    text = "“$query” এর সাথে মিল পাওয়া যায়নি।",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(results) { (pageIdx, title, sub) ->
                        TocRowItem(
                            title = title,
                            subtitle = sub,
                            pageNo = pageIdx + 1,
                            active = false,
                            onClick = { onSelectPage(pageIdx); onDismiss() },
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSavedSheet(
    book: PaginatedBook,
    bookmarks: List<BookBookmarkEntity>,
    annotations: List<BookAnnotationEntity>,
    onSelectPage: (Int) -> Unit,
    onRemoveBookmark: (String) -> Unit,
    onEditAnnotation: (BookAnnotationEntity) -> Unit,
    onDeleteAnnotation: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabIdx by remember { mutableIntStateOf(0) }
    val highlights = remember(annotations) { annotations.filter { it.highlightColorKey != "NONE" } }
    val notes = remember(annotations) { annotations.filter { it.noteText.isNotBlank() } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(horizontal = 18.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "বুকমার্ক, হাইলাইট ও নোট",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            TabRow(selectedTabIndex = tabIdx) {
                Tab(selected = tabIdx == 0, onClick = { tabIdx = 0 }, text = { Text("বুকমার্ক (${bookmarks.size})") })
                Tab(selected = tabIdx == 1, onClick = { tabIdx = 1 }, text = { Text("হাইলাইট (${highlights.size})") })
                Tab(selected = tabIdx == 2, onClick = { tabIdx = 2 }, text = { Text("নোট (${notes.size})") })
            }
            when (tabIdx) {
                0 -> {
                    if (bookmarks.isEmpty()) {
                        EmptyHintText("কোনো পৃষ্ঠা এখনো বুকমার্ক করা হয়নি।")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(bookmarks, key = { it.anchorId }) { bm ->
                                val pageIdx = book.pageIndexForAnchor(bm.anchorId)
                                SavedItemRow(
                                    title = bm.labelBn,
                                    subtitle = "পৃষ্ঠা ${pageIdx + 1}",
                                    tint = null,
                                    onClick = { onSelectPage(pageIdx); onDismiss() },
                                    onDelete = { onRemoveBookmark(bm.anchorId) },
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (highlights.isEmpty()) {
                        EmptyHintText("কোনো অংশ এখনো হাইলাইট করা হয়নি।")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(highlights, key = { it.id }) { ann ->
                                val pageIdx = book.pageIndexForAnchor(ann.anchorId)
                                SavedItemRow(
                                    title = ann.excerptBn.ifBlank { ann.anchorId },
                                    subtitle = "পৃষ্ঠা ${pageIdx + 1}${if (ann.noteText.isNotBlank()) " • ${ann.noteText}" else ""}",
                                    tint = ann.highlightColorKey,
                                    onClick = { onSelectPage(pageIdx); onDismiss() },
                                    onDelete = { onDeleteAnnotation(ann.id) },
                                )
                            }
                        }
                    }
                }
                else -> {
                    if (notes.isEmpty()) {
                        EmptyHintText("কোনো ব্যক্তিগত নোট এখনো লেখা হয়নি।")
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(notes, key = { it.id }) { ann ->
                                val pageIdx = book.pageIndexForAnchor(ann.anchorId)
                                SavedItemRow(
                                    title = ann.noteText,
                                    subtitle = "${ann.excerptBn} • পৃষ্ঠা ${pageIdx + 1}",
                                    tint = ann.highlightColorKey.takeIf { it != "NONE" },
                                    onClick = { onEditAnnotation(ann); onDismiss() },
                                    onDelete = { onDeleteAnnotation(ann.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyHintText(msg: String) {
    Text(
        text = msg,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 20.dp),
    )
}

@Composable
private fun SavedItemRow(
    title: String,
    subtitle: String,
    tint: String?,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = tint?.let { highlightTint(it) } ?: MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Outlined.Delete,
                    contentDescription = "মুছে ফেলুন",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookAnnotationEditorSheet(
    excerptBn: String,
    existing: BookAnnotationEntity?,
    onSave: (highlightColorKey: String, noteText: String) -> Unit,
    onDelete: (() -> Unit)?,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var colorKey by remember(existing) { mutableStateOf(existing?.highlightColorKey ?: "GOLD") }
    var noteText by remember(existing) { mutableStateOf(existing?.noteText ?: "") }

    val colorChoices = listOf(
        "NONE" to "রঙ নেই",
        "GOLD" to "সোনালি",
        "SAGE" to "সবুজ",
        "SKY" to "আকাশি",
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "হাইলাইট ও ব্যক্তিগত নোট",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            Text(
                text = excerptBn,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                colorChoices.forEach { (key, lbl) ->
                    FilterChip(
                        selected = colorKey == key,
                        onClick = { colorKey = key },
                        label = { Text(lbl, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.weight(1f),
                    )
                }
            }
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = { Text("ব্যক্তিগত নোট লিখুন") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("book_note_textfield"),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (onDelete != null) {
                    OutlinedButton(
                        onClick = { onDelete(); onDismiss() },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("মুছুন")
                    }
                }
                Button(
                    onClick = { onSave(colorKey, noteText.trim()); onDismiss() },
                    modifier = Modifier
                        .weight(1.4f)
                        .testTag("book_note_save_button"),
                ) {
                    Text("সংরক্ষণ করুন")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookSettingsSheet(
    readingState: BookReadingStateEntity,
    currentPageNumber: Int,
    totalPages: Int,
    onUpdateState: (BookReadingStateEntity) -> Unit,
    onJumpToPageNumber: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var jumpInput by remember(currentPageNumber) { mutableStateOf(currentPageNumber.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = "পড়ার সেটিংস ও পৃষ্ঠায় যান",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )

            // Reading mode
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                FilterChip(
                    selected = readingState.readingMode == "PAGE",
                    onClick = { onUpdateState(readingState.copy(readingMode = "PAGE")) },
                    label = { Text("পৃষ্ঠা মোড (সোয়াইপ)") },
                    modifier = Modifier.weight(1f),
                )
                FilterChip(
                    selected = readingState.readingMode == "SCROLL",
                    onClick = { onUpdateState(readingState.copy(readingMode = "SCROLL")) },
                    label = { Text("স্ক্রল মোড") },
                    modifier = Modifier.weight(1f),
                )
            }

            // Self-test toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("বাংলা অর্থ লুকান (সেলফ-টেস্ট)", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium))
                    Text("ট্যাপ করে একে একে অর্থ দেখুন", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Switch(
                    checked = readingState.hideMeanings,
                    onCheckedChange = { onUpdateState(readingState.copy(hideMeanings = it)) },
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // Bangla font size
            Column {
                Text("বাংলা ফন্ট: ${(readingState.fontScale * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = readingState.fontScale,
                    onValueChange = { onUpdateState(readingState.copy(fontScale = it)) },
                    valueRange = 0.85f..1.45f,
                )
            }

            // Arabic font size
            Column {
                Text("আরবি ফন্ট: ${(readingState.arabicScale * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = readingState.arabicScale,
                    onValueChange = { onUpdateState(readingState.copy(arabicScale = it)) },
                    valueRange = 0.85f..1.50f,
                )
            }

            // Line spacing
            Column {
                Text("লাইন স্পেসিং: ${String.format("%.2f", readingState.lineSpacing)}×", style = MaterialTheme.typography.labelLarge)
                Slider(
                    value = readingState.lineSpacing,
                    onValueChange = { onUpdateState(readingState.copy(lineSpacing = it)) },
                    valueRange = 1.25f..1.95f,
                )
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))

            // Jump to page
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = jumpInput,
                    onValueChange = { v -> jumpInput = v.filter { it.isDigit() } },
                    label = { Text("পৃষ্ঠা নম্বর (১–$totalPages)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f),
                )
                Button(
                    onClick = {
                        val target = jumpInput.toIntOrNull()?.coerceIn(1, totalPages.coerceAtLeast(1)) ?: currentPageNumber
                        onJumpToPageNumber(target)
                        onDismiss()
                    },
                    modifier = Modifier.minimumInteractiveComponentSize(),
                ) {
                    Text("যান")
                }
            }
            Text(
                text = "বইটি অ্যাপের বর্তমান থিম (কাস্টম থিমসহ) অনুসরণ করে। ফন্ট বদলালেও বুকমার্ক ও হাইলাইট সঠিক অংশেই থাকে।",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
