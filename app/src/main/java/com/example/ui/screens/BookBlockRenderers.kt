package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.BookAnnotationEntity
import com.example.data.local.WordEntity
import com.example.domain.BookBlock
import com.example.ui.components.PostureIllustration
import com.example.ui.components.VerificationBadge
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SalatThemeExtras

data class BookRenderStyle(
    val fontScale: Float,
    val arabicScale: Float,
    val lineSpacing: Float,
    val hideMeanings: Boolean,
    val isNarrowScreen: Boolean,
)

@Composable
fun highlightTint(key: String): Color? = when (key) {
    "GOLD" -> MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f)
    "SAGE" -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.52f)
    "SKY" -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.65f)
    else -> null
}

@Composable
fun BookArabicText(
    text: String,
    style: BookRenderStyle,
    modifier: Modifier = Modifier,
    baseSize: TextUnit = 23.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    textAlign: TextAlign = TextAlign.Start,
    fontWeight: FontWeight = FontWeight.Normal,
) {
    val scaled = (baseSize.value * style.arabicScale).sp
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = text,
            modifier = modifier,
            fontFamily = AmiriFontFamily,
            fontSize = scaled,
            lineHeight = (scaled.value * 1.72f).sp,
            fontWeight = fontWeight,
            color = color,
            textAlign = textAlign,
        )
    }
}

@Composable
fun BookBanglaText(
    text: String,
    style: BookRenderStyle,
    modifier: Modifier = Modifier,
    baseSize: TextUnit = 14.5.sp,
    color: Color = MaterialTheme.colorScheme.onSurface,
    fontWeight: FontWeight = FontWeight.Normal,
    textAlign: TextAlign = TextAlign.Start,
) {
    val scaled = (baseSize.value * style.fontScale).sp
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = scaled,
            lineHeight = (scaled.value * style.lineSpacing).sp,
            fontWeight = fontWeight,
        ),
        color = color,
        textAlign = textAlign,
    )
}

@Composable
private fun BlockToolbarRow(
    anchorId: String,
    labelBn: String,
    isBookmarked: Boolean,
    annotation: BookAnnotationEntity?,
    onToggleBookmark: () -> Unit,
    onOpenAnnotation: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = labelBn,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (annotation != null && annotation.noteText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                    modifier = Modifier.padding(end = 2.dp),
                ) {
                    Text(
                        text = "নোট",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            IconButton(
                onClick = onOpenAnnotation,
                modifier = Modifier.testTag("book_note_btn_$anchorId"),
            ) {
                Icon(
                    imageVector = Icons.Outlined.EditNote,
                    contentDescription = "হাইলাইট বা নোট যোগ করুন",
                    tint = if (annotation != null) MaterialTheme.colorScheme.tertiary
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
            IconButton(
                onClick = onToggleBookmark,
                modifier = Modifier.testTag("book_bookmark_btn_$anchorId"),
            ) {
                Icon(
                    imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                    contentDescription = if (isBookmarked) "বুকমার্ক সরান" else "বুকমার্ক করুন",
                    tint = if (isBookmarked) SalatThemeExtras.colors.goldAccent
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BookBlockView(
    block: BookBlock,
    style: BookRenderStyle,
    isBookmarked: Boolean,
    annotation: BookAnnotationEntity?,
    revealedAnchors: Set<String>,
    chapterToPageNumber: Map<String, Int>,
    onRevealAnchor: (String) -> Unit,
    onJumpToChapter: (String) -> Unit,
    onWordClick: (WordEntity) -> Unit,
    onToggleBookmark: () -> Unit,
    onOpenAnnotation: () -> Unit,
) {
    val bgTint = annotation?.let { highlightTint(it.highlightColorKey) }
    val showActions = block !is BookBlock.Cover && block !is BookBlock.TocChunk

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("book_block_${block.anchorId}"),
        shape = RoundedCornerShape(14.dp),
        color = bgTint ?: Color.Transparent,
        border = if (bgTint != null) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)) else null,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (bgTint != null) 10.dp else 0.dp, vertical = if (bgTint != null) 8.dp else 2.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (showActions) {
                BlockToolbarRow(
                    anchorId = block.anchorId,
                    labelBn = when (block) {
                        is BookBlock.Introduction -> "ভূমিকা"
                        is BookBlock.TopicOverview -> "অধ্যায় ${block.chapterNumber}"
                        is BookBlock.TopicVerses -> if (block.isContinued) "পূর্ণ আরবি (চলমান)" else "পূর্ণ আরবি ও অর্থ"
                        is BookBlock.TopicWordsChunk -> block.groupHeadingBn
                        is BookBlock.TopicGrammarNotes -> "ব্যাকরণ নোট"
                        is BookBlock.TopicExtraDua -> "অতিরিক্ত দোয়া"
                        is BookBlock.TopicStory -> "ঘটনা ও শিক্ষা"
                        is BookBlock.GrammarOverview -> "ব্যাকরণ অধ্যায় ${block.chapterNumber}"
                        is BookBlock.GrammarTable -> "ব্যাকরণ ছক"
                        is BookBlock.GrammarExamplesChunk -> block.headingBn
                        is BookBlock.GrammarMistakeAndWords -> "সাধারণ ভুল ও শব্দ"
                        is BookBlock.WordIndexChunk -> "মূল: ${block.headingBn}"
                        else -> ""
                    },
                    isBookmarked = isBookmarked,
                    annotation = annotation,
                    onToggleBookmark = onToggleBookmark,
                    onOpenAnnotation = onOpenAnnotation,
                )
            }

            when (block) {
                is BookBlock.Cover -> CoverBlockView(block, style)
                is BookBlock.Introduction -> IntroBlockView(block, style)
                is BookBlock.TocChunk -> TocBlockView(block, style, chapterToPageNumber, onJumpToChapter)
                is BookBlock.TopicOverview -> TopicOverviewBlockView(block, style)
                is BookBlock.TopicVerses -> {
                    val revealed = !style.hideMeanings || block.anchorId in revealedAnchors
                    VersesBlockView(block, style, revealed) { onRevealAnchor(block.anchorId) }
                }
                is BookBlock.TopicWordsChunk -> WordsGridBlockView(
                    words = block.words,
                    style = style,
                    revealedAnchors = revealedAnchors,
                    onRevealAnchor = onRevealAnchor,
                    onWordClick = onWordClick,
                )
                is BookBlock.TopicGrammarNotes -> TopicGrammarNotesView(block, style)
                is BookBlock.TopicExtraDua -> {
                    val revealed = !style.hideMeanings || block.anchorId in revealedAnchors
                    ExtraDuaBlockView(block, style, revealed) { onRevealAnchor(block.anchorId) }
                }
                is BookBlock.TopicStory -> StoryBlockView(block, style)
                is BookBlock.GrammarOverview -> GrammarOverviewBlockView(block, style)
                is BookBlock.GrammarTable -> GrammarTableBlockView(block, style)
                is BookBlock.GrammarExamplesChunk -> {
                    val revealed = !style.hideMeanings || block.anchorId in revealedAnchors
                    GrammarExamplesBlockView(block, style, revealed) { onRevealAnchor(block.anchorId) }
                }
                is BookBlock.GrammarMistakeAndWords -> GrammarMistakeBlockView(block, style, onWordClick)
                is BookBlock.WordIndexChunk -> WordsGridBlockView(
                    words = block.words,
                    style = style,
                    revealedAnchors = revealedAnchors,
                    onRevealAnchor = onRevealAnchor,
                    onWordClick = onWordClick,
                    compactIndex = true,
                )
            }

            if (annotation != null && annotation.noteText.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "ব্যক্তিগত নোট",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        BookBanglaText(text = annotation.noteText, style = style, baseSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun CoverBlockView(block: BookBlock.Cover, style: BookRenderStyle) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .background(MaterialTheme.colorScheme.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.MenuBook,
                    contentDescription = "সালাত আরবি বই",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(32.dp),
                )
            }
            BookArabicText(
                text = "فَهْمُ الصَّلَاةِ وَالْقُرْآنِ",
                style = style,
                baseSize = 28.sp,
                color = MaterialTheme.colorScheme.primary,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Bold,
            )
            HorizontalDivider(
                modifier = Modifier.width(88.dp),
                thickness = 2.dp,
                color = SalatThemeExtras.colors.goldAccent,
            )
            Text(
                text = "সালাত আরবি",
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                textAlign = TextAlign.Center,
            )
            BookBanglaText(
                text = "বাংলাভাষী শিক্ষার্থীদের জন্য শব্দে শব্দে সালাতের দোয়া, ছোট সূরা ও আরবি ব্যাকরণের পাঠ্যবই",
                style = style,
                baseSize = 15.sp,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.9f),
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = "${block.totalSalatChapters}টি সালাতের দোয়া • ${block.totalSurahChapters}টি সূরা",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Text(
                        text = "${block.totalGrammarChapters}টি ব্যাকরণ অধ্যায় • ${block.totalWords}টি শব্দসূচি",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Text(
                text = "সম্পূর্ণ অফলাইন সংস্করণ • ডানদিকে সোয়াইপ করে পড়া শুরু করুন",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun IntroBlockView(block: BookBlock.Introduction, style: BookRenderStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "ভূমিকা ও পড়ার নির্দেশিকা",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.primary,
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        BookBanglaText(
            text = "এই বইটি অ্যাপের বিদ্যমান পাঠ, সূরা, ব্যাকরণ ও শব্দভাণ্ডার থেকে স্বয়ংক্রিয়ভাবে সাজানো হয়েছে—কোনো আলাদা কপি নয়। এখানে প্রতিটি অধ্যায় নিজের গতিতে পড়া যায়।",
            style = style,
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "বইয়ের ক্রম",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                )
                BookBanglaText(text = "১. সালাতের দোয়াসমূহ — নিয়ত ও তাকবির থেকে সালাম ও কুনুত", style = style, baseSize = 14.sp)
                BookBanglaText(text = "২. ছোট সূরাসমূহ — ফাতিহা, আসর, কাওসার, ইখলাস, ফালাক ও নাস", style = style, baseSize = 14.sp)
                BookBanglaText(text = "৩. আরবি ব্যাকরণ — মৌলিক থেকে মধ্যম ও উন্নত পর্যায়", style = style, baseSize = 14.sp)
                BookBanglaText(text = "৪. শব্দসূচি — মূল অক্ষর অনুযায়ী সাজানো সকল শব্দ", style = style, baseSize = 14.sp)
            }
        }
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.38f),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "সেলফ-টেস্ট ও পড়ার সুবিধা",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                BookBanglaText(
                    text = "• উপরের চোখের আইকনে ট্যাপ করে বাংলা অর্থ লুকিয়ে নিজেকে যাচাই করুন।\n" +
                        "• যেকোনো আরবি শব্দে ট্যাপ করলে মূল অক্ষর, ব্যাকরণ ও কুরআনের অন্য উদাহরণ দেখা যাবে।\n" +
                        "• ফন্টের আকার বা লাইন স্পেসিং বদলালেও আপনার বুকমার্ক ও হাইলাইট সঠিক অংশেই থাকবে।",
                    style = style,
                    baseSize = 13.5.sp,
                )
            }
        }
        if (block.unverifiedCount > 0) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SalatThemeExtras.colors.mediumBg,
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Info,
                        contentDescription = null,
                        tint = SalatThemeExtras.colors.mediumFg,
                        modifier = Modifier.size(18.dp),
                    )
                    BookBanglaText(
                        text = "তথ্য-সততা নোট: বর্তমানে ${block.unverifiedCount}টি অধ্যায় বা হাদিস-সূত্র 'পর্যালোচনার জন্য চিহ্নিত' রয়েছে। কোনো কুরআন, দোয়া বা হাদিস পাঠ অনুমান করে যোগ করা হয়নি।",
                        style = style,
                        baseSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }
    }
}

@Composable
private fun TocBlockView(
    block: BookBlock.TocChunk,
    style: BookRenderStyle,
    chapterToPageNumber: Map<String, Int>,
    onJumpToChapter: (String) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (block.isFirstTocBlock) {
            Text(
                text = "সূচিপত্র",
                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary,
            )
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
        }
        Text(
            text = block.groupTitleBn,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 4.dp),
        )
        block.entries.forEach { entry ->
            val pageNo = chapterToPageNumber[entry.chapterId] ?: 1
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .clickable { onJumpToChapter(entry.chapterId) },
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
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
                            text = "${entry.chapterNumber}. ${entry.titleBn}",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = entry.subtitleBn,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "$pageNo",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        }
    }
}

@Composable
private fun TopicOverviewBlockView(block: BookBlock.TopicOverview, style: BookRenderStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = block.section.labelBn,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = "${block.chapterNumber}. ${block.chapterTitleBn}",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        BookArabicText(
            text = block.titleAr,
            style = style,
            baseSize = 24.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            PostureIllustration(
                postureKey = block.postureKey,
                modifier = Modifier.width(88.dp),
                aspectRatio = 1f,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                VerificationBadge(status = block.verificationStatus)
                Text(
                    text = "সূত্র: ${block.sourceName}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = block.sourceRef,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
        BookBanglaText(text = block.introBn, style = style)
        Text(
            text = "হাদিস/কুরআন সূত্র: ${block.introSource}",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun VersesBlockView(
    block: BookBlock.TopicVerses,
    style: BookRenderStyle,
    meaningVisible: Boolean,
    onReveal: () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = if (block.isContinued) "পূর্ণ পাঠ (চলমান)" else "পূর্ণ আরবি পাঠ ও বাংলা অর্থ",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
        )
        block.verses.forEach { verse ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BookArabicText(
                        text = verse.arabic,
                        style = style,
                        baseSize = 24.sp,
                        modifier = Modifier.fillMaxWidth(),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (meaningVisible) {
                        BookBanglaText(
                            text = verse.meaningBn,
                            style = style,
                            baseSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    } else {
                        HiddenMeaningPill(onReveal = onReveal)
                    }
                    Text(
                        text = verse.sourceRef,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun WordsGridBlockView(
    words: List<WordEntity>,
    style: BookRenderStyle,
    revealedAnchors: Set<String>,
    onRevealAnchor: (String) -> Unit,
    onWordClick: (WordEntity) -> Unit,
    compactIndex: Boolean = false,
) {
    val cols = if (style.isNarrowScreen) 1 else 2
    val rows = words.chunked(cols)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        rows.forEach { rowWords ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                rowWords.forEach { w ->
                    val meaningVisible = !style.hideMeanings || "word:${w.id}" in revealedAnchors
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clickable { onWordClick(w) }
                            .testTag("book_word_${w.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                            horizontalAlignment = Alignment.Start,
                            verticalArrangement = Arrangement.spacedBy(3.dp),
                        ) {
                            BookArabicText(
                                text = w.arabic,
                                style = style,
                                baseSize = if (compactIndex) 20.sp else 22.sp,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.fillMaxWidth(),
                            )
                            if (meaningVisible) {
                                BookBanglaText(
                                    text = w.meaningBn,
                                    style = style,
                                    baseSize = 13.5.sp,
                                    fontWeight = FontWeight.Medium,
                                )
                            } else {
                                HiddenMeaningPill(onReveal = { onRevealAnchor("word:${w.id}") })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = SalatThemeExtras.colors.levelBg(w.level),
                                ) {
                                    Text(
                                        text = when (w.level) {
                                            "easy" -> "সহজ"
                                            "medium" -> "মধ্যম"
                                            else -> "উন্নত"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SalatThemeExtras.colors.levelFg(w.level),
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                    )
                                }
                                Text(
                                    text = if (w.root != "—") "মূল: ${w.root}" else w.partOfSpeechBn,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
                if (rowWords.size < cols) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun HiddenMeaningPill(onReveal: () -> Unit) {
    Surface(
        onClick = onReveal,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f),
        modifier = Modifier.minimumInteractiveComponentSize(),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Outlined.Visibility,
                contentDescription = "অর্থ দেখুন",
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = "অর্থ দেখুন",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
        }
    }
}

@Composable
private fun TopicGrammarNotesView(block: BookBlock.TopicGrammarNotes, style: BookRenderStyle) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.42f),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "সংক্ষিপ্ত ব্যাকরণ নোট",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            BookBanglaText(text = "• সহজ: ${block.notes.easy}", style = style, baseSize = 13.5.sp)
            BookBanglaText(text = "• মধ্যম: ${block.notes.medium}", style = style, baseSize = 13.5.sp)
            BookBanglaText(text = "• উন্নত: ${block.notes.advanced}", style = style, baseSize = 13.5.sp)
        }
    }
}

@Composable
private fun ExtraDuaBlockView(
    block: BookBlock.TopicExtraDua,
    style: BookRenderStyle,
    meaningVisible: Boolean,
    onReveal: () -> Unit,
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.4f),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "অতিরিক্ত দোয়া: ${block.extraDua.titleBn}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            BookArabicText(
                text = block.extraDua.arabic,
                style = style,
                baseSize = 21.sp,
                modifier = Modifier.fillMaxWidth(),
            )
            if (meaningVisible) {
                BookBanglaText(text = block.extraDua.meaningBn, style = style, baseSize = 13.5.sp)
            } else {
                HiddenMeaningPill(onReveal = onReveal)
            }
            Text(
                text = "সূত্র: ${block.extraDua.source}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun StoryBlockView(block: BookBlock.TopicStory, style: BookRenderStyle) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "ঘটনা ও শিক্ষা: ${block.story.titleBn}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
            )
            BookBanglaText(text = block.story.bodyBn, style = style, baseSize = 14.sp)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "সূত্র: ${block.story.source}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                VerificationBadge(status = block.story.verificationStatus)
            }
        }
    }
}

@Composable
private fun GrammarOverviewBlockView(block: BookBlock.GrammarOverview, style: BookRenderStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = SalatThemeExtras.colors.levelBg(block.level),
            ) {
                Text(
                    text = when (block.level) {
                        "basic" -> "মৌলিক ব্যাকরণ"
                        "intermediate" -> "মধ্যম ব্যাকরণ"
                        else -> "উন্নত ব্যাকরণ"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = SalatThemeExtras.colors.levelFg(block.level),
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                )
            }
            val verified = block.verificationStatus == "verified"
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = if (verified) SalatThemeExtras.colors.masteredBg else SalatThemeExtras.colors.mediumBg,
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (verified) Icons.Outlined.Verified else Icons.Outlined.Info,
                        contentDescription = null,
                        tint = if (verified) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.mediumFg,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = if (verified) "যাচাইকৃত" else "পর্যালোচনার জন্য চিহ্নিত",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (verified) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.mediumFg,
                    )
                }
            }
        }
        Text(
            text = "${block.chapterNumber}. ${block.chapterTitleBn}",
            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
        )
        BookArabicText(
            text = block.titleAr,
            style = style,
            baseSize = 24.sp,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.fillMaxWidth(),
        )
        BookBanglaText(text = block.explanationBn, style = style)
        if (block.glossary.isNotEmpty()) {
            HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            Text(
                text = "মূল পরিভাষা",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.primary,
            )
            block.glossary.forEach { term ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = term.termBn,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        BookBanglaText(text = term.definitionBn, style = style, baseSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    BookArabicText(text = term.termAr, style = style, baseSize = 16.sp, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@Composable
private fun GrammarTableBlockView(block: BookBlock.GrammarTable, style: BookRenderStyle) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = block.table.titleBn,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
        ) {
            val colWidth = if (block.table.headers.size <= 3) 104.dp else 88.dp
            Row(
                modifier = Modifier
                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                    .padding(vertical = 7.dp),
            ) {
                block.table.headers.forEach { h ->
                    Text(
                        text = h,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier
                            .width(colWidth)
                            .padding(horizontal = 6.dp),
                    )
                }
            }
            block.table.rows.forEachIndexed { rIdx, row ->
                Row(
                    modifier = Modifier
                        .background(
                            if (rIdx % 2 == 0) MaterialTheme.colorScheme.surface
                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f)
                        )
                        .padding(vertical = 7.dp),
                ) {
                    row.forEach { cell ->
                        Text(
                            text = cell,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier
                                .width(colWidth)
                                .padding(horizontal = 6.dp),
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
            }
        }
    }
}

@Composable
private fun GrammarExamplesBlockView(
    block: BookBlock.GrammarExamplesChunk,
    style: BookRenderStyle,
    meaningVisible: Boolean,
    onReveal: () -> Unit,
) {
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = block.headingBn,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.primary,
        )
        block.examples.forEach { ex ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
            ) {
                Column(
                    modifier = Modifier.padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Text(
                        text = ex.sourceRef,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val idx = ex.arabicFull.indexOf(ex.highlightArabic)
                    val annotated = buildAnnotatedString {
                        if (idx >= 0 && ex.highlightArabic.isNotBlank()) {
                            append(ex.arabicFull.substring(0, idx))
                            withStyle(
                                SpanStyle(
                                    background = primaryContainer,
                                    color = onPrimaryContainer,
                                    fontWeight = FontWeight.Bold,
                                )
                            ) {
                                append(ex.highlightArabic)
                            }
                            append(ex.arabicFull.substring(idx + ex.highlightArabic.length))
                        } else {
                            append(ex.arabicFull)
                        }
                    }
                    val scaled = (22f * style.arabicScale).sp
                    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                        Text(
                            text = annotated,
                            fontFamily = AmiriFontFamily,
                            fontSize = scaled,
                            lineHeight = (scaled.value * 1.72f).sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    if (meaningVisible) {
                        BookBanglaText(text = ex.meaningBn, style = style, baseSize = 13.5.sp, fontWeight = FontWeight.Medium)
                    } else {
                        HiddenMeaningPill(onReveal = onReveal)
                    }
                    BookBanglaText(text = ex.noteBn, style = style, baseSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GrammarMistakeBlockView(
    block: BookBlock.GrammarMistakeAndWords,
    style: BookRenderStyle,
    onWordClick: (WordEntity) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            color = SalatThemeExtras.colors.mediumBg,
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Outlined.WarningAmber,
                    contentDescription = null,
                    tint = SalatThemeExtras.colors.mediumFg,
                    modifier = Modifier.size(18.dp),
                )
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = "সাধারণ ভুল",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = SalatThemeExtras.colors.mediumFg,
                    )
                    BookBanglaText(text = block.commonMistakeBn, style = style, baseSize = 13.5.sp)
                }
            }
        }
        if (block.linkedWords.isNotEmpty()) {
            Text(
                text = "সম্পর্কিত শব্দ (ট্যাপ করুন)",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                block.linkedWords.forEach { w ->
                    Surface(
                        onClick = { onWordClick(w) },
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                        modifier = Modifier.minimumInteractiveComponentSize(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            BookArabicText(
                                text = w.arabic,
                                style = style,
                                baseSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = w.meaningBn,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                            )
                        }
                    }
                }
            }
        }
    }
}
