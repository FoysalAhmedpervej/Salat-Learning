package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.GrammarLessonEntity
import com.example.data.local.WordEntity
import com.example.domain.CategoryEngine
import com.example.domain.WordCategory
import com.example.ui.MainUiState
import com.example.ui.components.ArabicText
import com.example.ui.components.CategoryBadge
import com.example.ui.components.WordDetailBottomSheet
import com.example.ui.theme.SalatThemeExtras

@Composable
fun ProgressScreen(
    uiState: MainUiState,
    onToggleWordBookmark: (WordEntity, Boolean) -> Unit,
    onOpenGrammarLesson: (GrammarLessonEntity) -> Unit = {},
    modifier: Modifier = Modifier,
) {
    var selectedWord by remember { mutableStateOf<WordEntity?>(null) }
    val bookmarkedWordIds = remember(uiState.bookmarks) {
        uiState.bookmarks.filter { it.itemType == "word" }.map { it.itemId }.toSet()
    }

    val totalWords = uiState.words.size.coerceAtLeast(1)
    val hardCount = uiState.categoryCounts[WordCategory.HARD] ?: 0
    val newCount = uiState.categoryCounts[WordCategory.NEW] ?: 0
    val mediumCount = uiState.categoryCounts[WordCategory.MEDIUM] ?: 0
    val masteredCount = uiState.categoryCounts[WordCategory.MASTERED] ?: 0

    // Group recent attempts into chronological chunks of up to 5 to plot accuracy trend
    val trendPoints = remember(uiState.recentAttempts) {
        val chron = uiState.recentAttempts.sortedBy { it.timestampMs }
        if (chron.isEmpty()) emptyList()
        else chron.chunked(3).map { chunk ->
            (chunk.count { it.isCorrect }.toFloat() / chunk.size.toFloat())
        }.takeLast(10)
    }

    val colors = SalatThemeExtras.colors

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "অগ্রগতি ড্যাশবোর্ড",
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = "কোনো দৈনিক স্ট্রিক বা তাড়াহুড়ো নেই — নিজের গতিতে শিখুন",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Category Counts + Donut Chart Infographic
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                ) {
                    Box(
                        modifier = Modifier.size(124.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = Stroke(width = 20.dp.toPx(), cap = StrokeCap.Butt)
                            val inset = 12.dp.toPx()
                            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
                            val topLeft = Offset(inset, inset)
                            val segments = listOf(
                                masteredCount to colors.masteredFg,
                                mediumCount to colors.mediumFg,
                                newCount to colors.newFg,
                                hardCount to colors.hardFg,
                            )
                            var startAngle = -90f
                            segments.forEach { (count, col) ->
                                val sweep = (count.toFloat() / totalWords.toFloat()) * 360f
                                if (sweep > 0f) {
                                    drawArc(
                                        color = col,
                                        startAngle = startAngle,
                                        sweepAngle = sweep,
                                        useCenter = false,
                                        topLeft = topLeft,
                                        size = arcSize,
                                        style = stroke,
                                    )
                                    startAngle += sweep
                                }
                            }
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "$masteredCount",
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(
                                text = "আয়ত্ত",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        DonutLegendRow("আয়ত্ত", masteredCount, colors.masteredFg)
                        DonutLegendRow("মধ্যম", mediumCount, colors.mediumFg)
                        DonutLegendRow("নতুন", newCount, colors.newFg)
                        DonutLegendRow("কঠিন", hardCount, colors.hardFg)
                    }
                }
            }
        }

        // Accuracy Trend Chart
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
                    Text(
                        text = "সঠিকতার ধারা (Accuracy Trend)",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    )
                    if (trendPoints.isEmpty()) {
                        Text(
                            text = "কুইজ শুরু করলে এখানে আপনার সঠিকতার গ্রাফ দেখা যাবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    } else {
                        val lineColor = MaterialTheme.colorScheme.primary
                        val gridColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                        val dotColor = colors.goldAccent
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(130.dp)
                                .padding(horizontal = 4.dp, vertical = 8.dp)
                        ) {
                            listOf(0f, 0.5f, 1f).forEach { lvl ->
                                val y = size.height * (1f - lvl)
                                drawLine(
                                    color = gridColor,
                                    start = Offset(0f, y),
                                    end = Offset(size.width, y),
                                    strokeWidth = 1.dp.toPx(),
                                )
                            }
                            if (trendPoints.size == 1) {
                                val y = size.height * (1f - trendPoints[0])
                                drawCircle(dotColor, radius = 6.dp.toPx(), center = Offset(size.width / 2f, y))
                            } else {
                                val stepX = size.width / (trendPoints.size - 1).coerceAtLeast(1)
                                val path = Path()
                                trendPoints.forEachIndexed { idx, value ->
                                    val x = stepX * idx
                                    val y = size.height * (1f - value.coerceIn(0f, 1f))
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                }
                                drawPath(
                                    path = path,
                                    color = lineColor,
                                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                                )
                                trendPoints.forEachIndexed { idx, value ->
                                    val x = stepX * idx
                                    val y = size.height * (1f - value.coerceIn(0f, 1f))
                                    drawCircle(dotColor, radius = 4.5.dp.toPx(), center = Offset(x, y))
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text("শুরু", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("সর্বশেষ: ${(trendPoints.last() * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
        }

        // Weakest Words
        item {
            Text(
                text = "বেশি অনুশীলন প্রয়োজন এমন শব্দ",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (uiState.weakestWords.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                ) {
                    Text(
                        text = "এখনো কোনো কুইজের তথ্য নেই। যেকোনো বিষয়ের কুইজ দিয়ে শুরু করুন।",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(16.dp),
                    )
                }
            }
        } else {
            items(uiState.weakestWords, key = { it.first.id }) { (word, prog) ->
                val acc = CategoryEngine.accuracyPct(CategoryEngine.parseBoolCsv(prog.last5ResultsCsv)).toInt()
                val cat = WordCategory.fromName(prog.category)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedWord = word },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            ArabicText(
                                text = word.arabic,
                                baseSize = 21.sp,
                                lineHeightMultiplier = 1.35f,
                                color = MaterialTheme.colorScheme.primary,
                            )
                            Text(word.meaningBn, style = MaterialTheme.typography.bodySmall)
                        }
                        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            CategoryBadge(category = cat)
                            Text(
                                text = "সঠিক: $acc%",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }
        }

        // Mastery per topic
        item {
            Spacer(Modifier.height(4.dp))
            Text(
                text = "বিষয়ভিত্তিক অগ্রগতি",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        items(uiState.topicMasteries, key = { it.topic.id }) { tm ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = tm.topic.titleBn,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            modifier = Modifier.weight(1f),
                        )
                        Text(
                            text = "${tm.masteredWords}/${tm.totalWords} আয়ত্ত",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    LinearProgressIndicator(
                        progress = { tm.masteryFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(99.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    )
                }
            }
        }

        // Grammar Progress by Level (tracked separately from vocabulary!)
        if (uiState.grammarLevelSummaries.isNotEmpty()) {
            item {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "ব্যাকরণ অগ্রগতি (স্তর অনুযায়ী)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            items(uiState.grammarLevelSummaries, key = { "gr_${it.level}" }) { sum ->
                val fg = SalatThemeExtras.colors.levelFg(sum.level)
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = sum.labelBn,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            )
                            Text(
                                text = "আয়ত্ত ${sum.masteredCount}/${sum.totalLessons} • মধ্যম ${sum.mediumCount} • কঠিন ${sum.hardCount}",
                                style = MaterialTheme.typography.labelSmall,
                                color = fg,
                            )
                        }
                        LinearProgressIndicator(
                            progress = { sum.masteredFraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(99.dp)),
                            color = fg,
                            trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        )
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    selectedWord?.let { w ->
        val linkedLessons = remember(w.id, uiState.wordGrammarLinks, uiState.grammarLessons) {
            val ids = uiState.wordGrammarLinks.filter { it.wordId == w.id }.map { it.lessonId }.toSet()
            uiState.grammarLessons.filter { it.id in ids }
        }
        WordDetailBottomSheet(
            word = w,
            progress = uiState.progressMap[w.id],
            isBookmarked = w.id in bookmarkedWordIds,
            linkedGrammarLessons = linkedLessons,
            onOpenGrammarLesson = { lesson ->
                selectedWord = null
                onOpenGrammarLesson(lesson)
            },
            onToggleBookmark = { onToggleWordBookmark(w, w.id in bookmarkedWordIds) },
            onDismiss = { selectedWord = null },
        )
    }
}

@Composable
private fun DonutLegendRow(
    label: String,
    count: Int,
    color: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(color, CircleShape)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = "$count",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
