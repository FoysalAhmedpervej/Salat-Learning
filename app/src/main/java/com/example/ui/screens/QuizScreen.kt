package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.ui.QuizSessionState
import com.example.ui.components.ArabicText
import com.example.ui.components.BanglaScaledText
import com.example.ui.components.CategoryBadge
import com.example.ui.theme.SalatThemeExtras
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    state: QuizSessionState,
    onAnswer: (String) -> Unit,
    onNext: () -> Unit,
    onAppPaused: () -> Unit,
    onClose: () -> Unit,
) {
    BackHandler(onBack = onClose)

    // Pause-aware timer observation: ignores attempts where the app was paused
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                onAppPaused()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    var liveElapsedMs by remember(state.currentIndex, state.completed) { mutableLongStateOf(0L) }
    LaunchedEffect(state.currentIndex, state.isAnswered, state.completed) {
        val start = System.currentTimeMillis()
        while (!state.isAnswered && !state.completed) {
            liveElapsedMs = System.currentTimeMillis() - start
            delay(100L)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.titleBn,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                        maxLines = 1,
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("quiz_close_button"),
                    ) {
                        Icon(Icons.Rounded.Close, contentDescription = "কুইজ বন্ধ করুন")
                    }
                },
                actions = {
                    if (!state.completed) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.padding(end = 12.dp),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Timer,
                                    contentDescription = null,
                                    modifier = Modifier.size(14.dp),
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                                val shownSec = if (state.isAnswered) {
                                    state.lastResponseTimeMs / 1000.0
                                } else {
                                    liveElapsedMs / 1000.0
                                }
                                Text(
                                    text = "${String.format("%.1f", shownSec)} সে.",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        if (state.completed) {
            QuizSummaryView(
                state = state,
                onDone = onClose,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
            return@Scaffold
        }

        val question = state.currentQuestion ?: return@Scaffold
        val progressFraction = (state.currentIndex + if (state.isAnswered) 1 else 0).toFloat() /
            state.questions.size.coerceAtLeast(1).toFloat()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Progress row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "প্রশ্ন ${state.currentIndex + 1} / ${state.questions.size}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.tertiaryContainer,
                ) {
                    Text(
                        text = question.type.labelBn,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(99.dp)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant,
            )

            // Pause warning notice
            if (state.wasPausedDuringQuestion && !state.isAnswered) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = SalatThemeExtras.colors.mediumBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = SalatThemeExtras.colors.mediumFg,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = "অ্যাপ বিরতিতে গিয়েছিল — এই উত্তরটি সময় ও ক্যাটাগরি হিসাবে বাদ থাকবে।",
                            style = MaterialTheme.typography.bodySmall,
                            color = SalatThemeExtras.colors.mediumFg,
                        )
                    }
                }
            }

            // Question Prompt Card
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = question.promptTitleBn,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    if (question.promptMainIsArabic) {
                        ArabicText(
                            text = question.promptMain,
                            baseSize = if (question.promptMain.length > 26) 24.sp else 36.sp,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth(),
                        )
                    } else {
                        BanglaScaledText(
                            text = question.promptMain,
                            baseSize = 22.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary,
                            textAlign = TextAlign.Center,
                        )
                    }
                    question.promptSubtitle?.let { sub ->
                        Text(
                            text = sub,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }

            // Options
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                question.options.forEach { opt ->
                    val isSelected = state.selectedOptionId == opt.id
                    val isCorrectOption = opt.id == question.correctOptionId

                    val bgColor = when {
                        !state.isAnswered -> MaterialTheme.colorScheme.surface
                        isCorrectOption -> SalatThemeExtras.colors.masteredBg
                        isSelected && !isCorrectOption -> SalatThemeExtras.colors.hardBg
                        else -> MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)
                    }
                    val borderColor = when {
                        !state.isAnswered -> MaterialTheme.colorScheme.outline.copy(alpha = 0.65f)
                        isCorrectOption -> SalatThemeExtras.colors.masteredFg
                        isSelected && !isCorrectOption -> SalatThemeExtras.colors.hardFg
                        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
                    }

                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(enabled = !state.isAnswered) { onAnswer(opt.id) }
                            .testTag("quiz_option_${opt.id}"),
                        shape = RoundedCornerShape(16.dp),
                        color = bgColor,
                        border = BorderStroke(if (isSelected || (state.isAnswered && isCorrectOption)) 1.5.dp else 1.dp, borderColor),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            if (opt.isArabic) {
                                ArabicText(
                                    text = opt.text,
                                    baseSize = 23.sp,
                                    lineHeightMultiplier = 1.4f,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Text(
                                    text = opt.text,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (state.isAnswered && isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "সঠিক",
                                    tint = SalatThemeExtras.colors.masteredFg,
                                    modifier = Modifier.size(22.dp),
                                )
                            } else if (state.isAnswered && isSelected && !isCorrectOption) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "ভুল",
                                    tint = SalatThemeExtras.colors.hardFg,
                                    modifier = Modifier.size(22.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Immediate feedback & next button
            AnimatedVisibility(visible = state.isAnswered) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        color = if (state.isCorrect) SalatThemeExtras.colors.masteredBg else SalatThemeExtras.colors.hardBg,
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = when {
                                        state.lastAttemptIgnoredPaused -> "বিরতির কারণে এই চেষ্টা গণনা হয়নি"
                                        state.isCorrect -> "সঠিক উত্তর!"
                                        else -> "সঠিক অর্থ: ${question.word.meaningBn}"
                                    },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = if (state.isCorrect) SalatThemeExtras.colors.masteredFg else SalatThemeExtras.colors.hardFg,
                                )
                                Text(
                                    text = "মূল: ${question.word.root} • ${question.word.partOfSpeechBn}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                                )
                            }
                            state.lastNewCategory?.let { CategoryBadge(category = it) }
                        }
                    }

                    Button(
                        onClick = onNext,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("quiz_next_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    ) {
                        Text(
                            text = if (state.currentIndex + 1 >= state.questions.size) "ফলাফল দেখুন" else "পরবর্তী প্রশ্ন",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                        )
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

@Composable
private fun QuizSummaryView(
    state: QuizSessionState,
    onDone: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val counted = state.results.filter { !it.ignoredBecausePaused }
    val correctCount = counted.count { it.isCorrect }
    val pct = if (counted.isEmpty()) 0 else ((correctCount * 100f) / counted.size).toInt()

    LazyColumn(
        modifier = modifier.padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(30.dp),
                        )
                    }
                    Text(
                        text = "অনুশীলন সম্পন্ন",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "$correctCount / ${counted.size} সঠিক ($pct%)",
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.primary,
                    )
                    val pausedCount = state.results.count { it.ignoredBecausePaused }
                    if (pausedCount > 0) {
                        Text(
                            text = "বিরতির কারণে ${pausedCount}টি চেষ্টা গণনা করা হয়নি",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        items(state.results) { item ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        ArabicText(
                            text = item.word.arabic,
                            baseSize = 20.sp,
                            lineHeightMultiplier = 1.35f,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Text(
                            text = item.word.meaningBn,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                    Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        CategoryBadge(category = item.newCategory)
                        Text(
                            text = if (item.ignoredBecausePaused) "বিরতি — বাদ" else "${String.format("%.1f", item.responseTimeMs / 1000.0)} সে.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Button(
                onClick = onDone,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("quiz_done_button"),
                shape = RoundedCornerShape(16.dp),
            ) {
                Text(
                    text = "ফিরে যান",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
            }
        }
    }
}
