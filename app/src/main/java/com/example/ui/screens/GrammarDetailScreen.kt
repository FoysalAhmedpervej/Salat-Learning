package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.GrammarProgressEntity
import com.example.data.local.WordEntity
import com.example.data.local.WordGrammarLinkEntity
import com.example.data.local.WordProgressEntity
import com.example.data.model.GrammarLessonJson
import com.example.domain.GrammarCategoryEngine
import com.example.domain.WordCategory
import com.example.ui.components.ArabicText
import com.example.ui.components.BanglaScaledText
import com.example.ui.components.CategoryBadge
import com.example.ui.components.WordDetailBottomSheet
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.SalatThemeExtras

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun GrammarDetailScreen(
    lessonEntity: GrammarLessonEntity,
    detail: GrammarLessonJson?,
    progress: GrammarProgressEntity?,
    allWords: List<WordEntity>,
    wordProgressMap: Map<String, WordProgressEntity>,
    bookmarkedWordIds: Set<String>,
    isBookmarked: Boolean,
    allGrammarLessons: List<GrammarLessonEntity>,
    wordGrammarLinks: List<WordGrammarLinkEntity>,
    onBack: () -> Unit,
    onToggleBookmark: () -> Unit,
    onToggleWordBookmark: (WordEntity) -> Unit,
    onOpenGrammarLesson: (GrammarLessonEntity) -> Unit,
    onQuizCompleted: (List<Boolean>) -> Unit,
) {
    BackHandler(onBack = onBack)

    var selectedWord by remember { mutableStateOf<WordEntity?>(null) }
    var quizStarted by remember { mutableStateOf(false) }
    var quizIndex by remember(detail?.id) { mutableIntStateOf(0) }
    var selectedOpt by remember(detail?.id, quizIndex) { mutableStateOf<Int?>(null) }
    val quizResults = remember(detail?.id) { mutableStateListOf<Boolean>() }
    var quizDone by remember(detail?.id) { mutableStateOf(false) }

    val wordsById = remember(allWords) { allWords.associateBy { it.id } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = lessonEntity.titleBn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            maxLines = 1,
                        )
                        Text(
                            text = when (lessonEntity.level) {
                                "basic" -> "মৌলিক • প্রস্তাবিত ক্রম ${lessonEntity.orderIndex}"
                                "intermediate" -> "মধ্যম • প্রস্তাবিত ক্রম ${lessonEntity.orderIndex}"
                                else -> "উন্নত • প্রস্তাবিত ক্রম ${lessonEntity.orderIndex}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("grammar_back_button")) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "ফিরে যান")
                    }
                },
                actions = {
                    IconButton(onClick = onToggleBookmark, modifier = Modifier.testTag("grammar_bookmark_button")) {
                        Icon(
                            imageVector = if (isBookmarked) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                            contentDescription = if (isBookmarked) "সংরক্ষণ সরান" else "পাঠ সংরক্ষণ করুন",
                            tint = if (isBookmarked) SalatThemeExtras.colors.goldAccent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (detail == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            }
            return@Scaffold
        }

        val currentCat = if (progress != null) WordCategory.fromName(progress.category) else WordCategory.NEW

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Plain Explanation Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            CategoryBadge(category = currentCat)
                            val isVerified = detail.verificationStatus == "verified"
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (isVerified) SalatThemeExtras.colors.masteredBg else SalatThemeExtras.colors.mediumBg,
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = if (isVerified) Icons.Outlined.Verified else Icons.Outlined.Info,
                                        contentDescription = null,
                                        tint = if (isVerified) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.mediumFg,
                                        modifier = Modifier.size(13.dp),
                                    )
                                    Text(
                                        text = if (isVerified) "যাচাইকৃত পাঠ" else "পর্যালোচনার জন্য চিহ্নিত",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isVerified) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.mediumFg,
                                    )
                                }
                            }
                        }

                        ArabicText(
                            text = detail.titleAr,
                            baseSize = 26.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        BanglaScaledText(text = detail.explanationBn, baseSize = 15.sp)
                    }
                }
            }

            // Technical Terms Glossary
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = "মূল পরিভাষা (Technical Terms)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                        )
                        detail.glossary.forEach { term ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surface,
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = term.termBn,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        ArabicText(
                                            text = term.termAr,
                                            baseSize = 17.sp,
                                            lineHeightMultiplier = 1.25f,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }
                                    Text(
                                        text = term.definitionBn,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Structured Table / Diagram
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = detail.table.titleBn,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                        ) {
                            val colCount = detail.table.headers.size.coerceAtLeast(1)
                            val colWidth = if (colCount <= 3) 118.dp else 98.dp
                            // Header row
                            Row(
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                                    .padding(vertical = 8.dp),
                            ) {
                                detail.table.headers.forEach { h ->
                                    Text(
                                        text = h,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                                        modifier = Modifier
                                            .width(colWidth)
                                            .padding(horizontal = 8.dp),
                                    )
                                }
                            }
                            detail.table.rows.forEachIndexed { rIdx, row ->
                                Row(
                                    modifier = Modifier
                                        .background(
                                            if (rIdx % 2 == 0) MaterialTheme.colorScheme.surface
                                            else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        )
                                        .padding(vertical = 8.dp),
                                ) {
                                    row.forEach { cell ->
                                        Text(
                                            text = cell,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier
                                                .width(colWidth)
                                                .padding(horizontal = 8.dp),
                                        )
                                    }
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                            }
                        }
                    }
                }
            }

            // Examples from app duas & surahs (with highlighted word!)
            item {
                Text(
                    text = "সালাতের দোয়া ও সূরা থেকে উদাহরণ",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            detail.examples.forEach { ex ->
                item {
                    val linked = ex.linkedWordId?.let { wordsById[it] }
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = linked != null) { if (linked != null) selectedWord = linked },
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = ex.sourceRef,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                if (linked != null) {
                                    Text(
                                        text = "শব্দে ট্যাপ করুন",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            HighlightedArabicLine(
                                fullText = ex.arabicFull,
                                highlight = ex.highlightArabic,
                            )
                            Text(
                                text = ex.meaningBn,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = ex.noteBn,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            // Common Mistake Card
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SalatThemeExtras.colors.mediumBg,
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.WarningAmber,
                            contentDescription = null,
                            tint = SalatThemeExtras.colors.mediumFg,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(
                                text = "সাধারণ ভুল (সতর্ক থাকুন)",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = SalatThemeExtras.colors.mediumFg,
                            )
                            BanglaScaledText(
                                text = detail.commonMistakeBn,
                                baseSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Linked words back to dictionary/topics
            val linkedWords = detail.linkedWordIds.mapNotNull { wordsById[it] }
            if (linkedWords.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "সম্পর্কিত শব্দসমূহ (ট্যাপ করে বিস্তারিত দেখুন)",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            linkedWords.forEach { w ->
                                Surface(
                                    onClick = { selectedWord = w },
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        ArabicText(
                                            text = w.arabic,
                                            baseSize = 17.sp,
                                            lineHeightMultiplier = 1.25f,
                                            color = MaterialTheme.colorScheme.primary,
                                        )
                                        Text(
                                            text = "• ${w.meaningBn}",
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

            // Short Bangla Grammar Quiz
            item {
                if (!quizStarted && !quizDone) {
                    Button(
                        onClick = { quizStarted = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("start_grammar_quiz_button"),
                        shape = RoundedCornerShape(16.dp),
                    ) {
                        Icon(Icons.Outlined.Quiz, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("সংক্ষিপ্ত ব্যাকরণ কুইজ শুরু করুন (${detail.quiz.size} প্রশ্ন)")
                    }
                } else if (quizDone) {
                    val correct = quizResults.count { it }
                    val newCat = GrammarCategoryEngine.classifyQuizScore(correct, detail.quiz.size)
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        color = SalatThemeExtras.colors.bgFor(newCat),
                    ) {
                        Column(
                            modifier = Modifier.padding(18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "ব্যাকরণ কুইজ সম্পন্ন",
                                style = MaterialTheme.typography.titleLarge,
                                color = SalatThemeExtras.colors.fgFor(newCat),
                            )
                            Text(
                                text = "$correct / ${detail.quiz.size} সঠিক",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            CategoryBadge(category = newCat)
                            Button(
                                onClick = {
                                    quizResults.clear()
                                    quizIndex = 0
                                    selectedOpt = null
                                    quizDone = false
                                    quizStarted = true
                                },
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text("আবার চেষ্টা করুন")
                            }
                        }
                    }
                } else {
                    val q = detail.quiz.getOrNull(quizIndex)
                    if (q != null) {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = "কুইজ প্রশ্ন ${quizIndex + 1} / ${detail.quiz.size}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                BanglaScaledText(
                                    text = q.promptBn,
                                    baseSize = 15.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                q.promptArabic?.let { ar ->
                                    ArabicText(
                                        text = ar,
                                        baseSize = 26.sp,
                                        color = MaterialTheme.colorScheme.primary,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                q.options.forEachIndexed { idx, opt ->
                                    val answered = selectedOpt != null
                                    val isChosen = selectedOpt == idx
                                    val isCorrectOpt = idx == q.correctIndex
                                    val bg = when {
                                        !answered -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                        isCorrectOpt -> SalatThemeExtras.colors.masteredBg
                                        isChosen -> SalatThemeExtras.colors.hardBg
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                    Surface(
                                        onClick = {
                                            if (!answered) {
                                                selectedOpt = idx
                                                quizResults.add(idx == q.correctIndex)
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        color = bg,
                                        border = BorderStroke(
                                            1.dp,
                                            when {
                                                answered && isCorrectOpt -> SalatThemeExtras.colors.masteredFg
                                                answered && isChosen -> SalatThemeExtras.colors.hardFg
                                                else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                                            }
                                        ),
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Text(
                                                text = opt,
                                                style = MaterialTheme.typography.bodyMedium,
                                                modifier = Modifier.weight(1f),
                                            )
                                            if (answered && isCorrectOpt) {
                                                Icon(
                                                    Icons.Rounded.CheckCircle,
                                                    contentDescription = "সঠিক",
                                                    tint = SalatThemeExtras.colors.masteredFg,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            } else if (answered && isChosen) {
                                                Icon(
                                                    Icons.Rounded.Close,
                                                    contentDescription = "ভুল",
                                                    tint = SalatThemeExtras.colors.hardFg,
                                                    modifier = Modifier.size(18.dp),
                                                )
                                            }
                                        }
                                    }
                                }
                                AnimatedVisibility(visible = selectedOpt != null) {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text(
                                            text = q.explanationBn,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                        Button(
                                            onClick = {
                                                if (quizIndex + 1 >= detail.quiz.size) {
                                                    onQuizCompleted(quizResults.toList())
                                                    quizDone = true
                                                    quizStarted = false
                                                } else {
                                                    quizIndex++
                                                    selectedOpt = null
                                                }
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(12.dp),
                                        ) {
                                            Text(if (quizIndex + 1 >= detail.quiz.size) "ফলাফল সংরক্ষণ করুন" else "পরবর্তী প্রশ্ন")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    selectedWord?.let { w ->
        val relatedLessons = remember(allGrammarLessons, wordGrammarLinks, w.id, lessonEntity.id) {
            val lessonById = allGrammarLessons.associateBy { it.id }
            wordGrammarLinks
                .filter { it.wordId == w.id && it.lessonId != lessonEntity.id }
                .mapNotNull { lessonById[it.lessonId] }
                .sortedBy { it.orderIndex }
        }
        WordDetailBottomSheet(
            word = w,
            progress = wordProgressMap[w.id],
            isBookmarked = w.id in bookmarkedWordIds,
            linkedGrammarLessons = relatedLessons,
            onOpenGrammarLesson = { l ->
                selectedWord = null
                onOpenGrammarLesson(l)
            },
            onToggleBookmark = { onToggleWordBookmark(w) },
            onDismiss = { selectedWord = null },
        )
    }
}

@Composable
private fun HighlightedArabicLine(
    fullText: String,
    highlight: String,
) {
    val scale = SalatThemeExtras.fontScale.arabicScale
    val primaryContainer = MaterialTheme.colorScheme.primaryContainer
    val onPrimaryContainer = MaterialTheme.colorScheme.onPrimaryContainer
    val startIdx = fullText.indexOf(highlight)
    val annotated = buildAnnotatedString {
        if (startIdx >= 0 && highlight.isNotBlank()) {
            append(fullText.substring(0, startIdx))
            withStyle(
                SpanStyle(
                    background = primaryContainer,
                    color = onPrimaryContainer,
                    fontWeight = FontWeight.Bold,
                )
            ) {
                append(highlight)
            }
            append(fullText.substring(startIdx + highlight.length))
        } else {
            append(fullText)
        }
    }
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        Text(
            text = annotated,
            fontFamily = AmiriFontFamily,
            fontSize = (24f * scale).sp,
            lineHeight = (24f * scale * 1.7f).sp,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Start,
        )
    }
}
