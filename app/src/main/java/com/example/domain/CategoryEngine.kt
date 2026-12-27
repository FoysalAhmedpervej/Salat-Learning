package com.example.domain

enum class WordCategory(val labelBn: String, val sortOrder: Int) {
    HARD("কঠিন", 0),
    NEW("নতুন", 1),
    MEDIUM("মধ্যম", 2),
    MASTERED("আয়ত্ত", 3);

    companion object {
        fun fromName(raw: String): WordCategory =
            entries.firstOrNull { it.name == raw } ?: NEW
    }
}

data class ThresholdConfig(
    val minAttempts: Int = 3,
    val masteredAccuracyPct: Int = 90,
    val masteredMaxMedianMs: Long = 4_000L,
    val mediumAccuracyPct: Int = 60,
) {
    fun normalized(): ThresholdConfig = copy(
        minAttempts = minAttempts.coerceIn(1, 5),
        masteredAccuracyPct = masteredAccuracyPct.coerceIn(50, 100),
        masteredMaxMedianMs = masteredMaxMedianMs.coerceIn(1_000L, 15_000L),
        mediumAccuracyPct = mediumAccuracyPct.coerceIn(10, masteredAccuracyPct.coerceAtLeast(10))
    )
}

data class SpacedRepetitionResult(
    val intervalDays: Int,
    val easeFactor: Double,
    val repetitions: Int,
    val nextReviewAtMs: Long,
)

data class ReviewCandidate(
    val wordId: String,
    val topicId: String,
    val category: WordCategory,
    val nextReviewAtMs: Long,
    val accuracyPct: Double,
)

object CategoryEngine {
    const val MAX_WINDOW_SIZE = 5
    private const val DAY_MS = 86_400_000L

    /**
     * Classifies a word from its last up-to-5 attempts.
     * Rules:
     * - Fewer than [ThresholdConfig.minAttempts] attempts -> NEW
     * - Wrong answer on a previously MASTERED word -> immediately moves to MEDIUM
     *   (or stays within non-mastered demotion rule even if accuracy remains >= 90%).
     * - minAttempts+ attempts, accuracy >= masteredAccuracyPct AND median time < masteredMaxMedianMs -> MASTERED
     * - minAttempts+ attempts, accuracy >= mediumAccuracyPct -> MEDIUM
     * - minAttempts+ attempts, accuracy < mediumAccuracyPct -> HARD
     */
    fun classify(
        previousCategory: WordCategory,
        last5Results: List<Boolean>,
        last5TimesMs: List<Long>,
        config: ThresholdConfig = ThresholdConfig(),
        lastAnswerCorrect: Boolean? = last5Results.lastOrNull(),
    ): WordCategory {
        val cfg = config.normalized()
        val windowResults = last5Results.takeLast(MAX_WINDOW_SIZE)
        val windowTimes = last5TimesMs.takeLast(MAX_WINDOW_SIZE)

        if (previousCategory == WordCategory.MASTERED && lastAnswerCorrect == false) {
            return WordCategory.MEDIUM
        }

        if (windowResults.size < cfg.minAttempts) {
            return WordCategory.NEW
        }

        val accuracy = accuracyPct(windowResults)
        val median = medianMs(windowTimes)

        return when {
            accuracy >= cfg.masteredAccuracyPct && median < cfg.masteredMaxMedianMs ->
                WordCategory.MASTERED
            accuracy >= cfg.mediumAccuracyPct ->
                WordCategory.MEDIUM
            else ->
                WordCategory.HARD
        }
    }

    fun appendResult(existing: List<Boolean>, isCorrect: Boolean): List<Boolean> =
        (existing + isCorrect).takeLast(MAX_WINDOW_SIZE)

    fun appendTime(existing: List<Long>, responseTimeMs: Long): List<Long> =
        (existing + responseTimeMs.coerceAtLeast(100L)).takeLast(MAX_WINDOW_SIZE)

    fun accuracyPct(results: List<Boolean>): Double {
        if (results.isEmpty()) return 0.0
        val correct = results.count { it }
        return (correct.toDouble() / results.size.toDouble()) * 100.0
    }

    fun medianMs(timesMs: List<Long>): Long {
        if (timesMs.isEmpty()) return Long.MAX_VALUE
        val sorted = timesMs.sorted()
        val mid = sorted.size / 2
        return if (sorted.size % 2 == 1) {
            sorted[mid]
        } else {
            (sorted[mid - 1] + sorted[mid]) / 2L
        }
    }

    /**
     * SM-2 inspired spaced repetition scheduling tailored to Salat Arabic.
     */
    fun nextSpacedRepetition(
        prevIntervalDays: Int,
        prevEaseFactor: Double,
        prevRepetitions: Int,
        isCorrect: Boolean,
        responseTimeMs: Long,
        nowMs: Long,
    ): SpacedRepetitionResult {
        if (!isCorrect) {
            val newEase = (prevEaseFactor - 0.20).coerceAtLeast(1.30)
            return SpacedRepetitionResult(
                intervalDays = 0,
                easeFactor = newEase,
                repetitions = 0,
                nextReviewAtMs = nowMs + (10L * 60L * 1000L) // review again in ~10 minutes
            )
        }

        val quality = if (responseTimeMs < 4_000L) 5 else 4
        val easeDelta = 0.1 - (5 - quality) * (0.08 + (5 - quality) * 0.02)
        val newEase = (prevEaseFactor + easeDelta).coerceAtLeast(1.30)
        val newReps = prevRepetitions + 1
        val newInterval = when (newReps) {
            1 -> 1
            2 -> 3
            else -> (prevIntervalDays.coerceAtLeast(1) * newEase).toInt().coerceIn(4, 180)
        }

        return SpacedRepetitionResult(
            intervalDays = newInterval,
            easeFactor = newEase,
            repetitions = newReps,
            nextReviewAtMs = nowMs + newInterval * DAY_MS
        )
    }

    /**
     * Builds a weighted review session (~50% Hard, ~30% Medium or New, ~20% Mastered),
     * prioritizing overdue items and filling gaps from other categories if a bucket is short.
     */
    fun buildWeightedReviewMix(
        pool: List<ReviewCandidate>,
        targetCount: Int,
        hardWeight: Double = 0.50,
        midNewWeight: Double = 0.30,
        masteredWeight: Double = 0.20,
        nowMs: Long = System.currentTimeMillis(),
    ): List<ReviewCandidate> {
        if (pool.isEmpty() || targetCount <= 0) return emptyList()
        val effectiveTarget = targetCount.coerceAtMost(pool.size)

        fun sortByDue(items: List<ReviewCandidate>): List<ReviewCandidate> =
            items.sortedWith(
                compareBy<ReviewCandidate>(
                    { if (it.nextReviewAtMs <= nowMs) 0 else 1 },
                    { it.nextReviewAtMs },
                    { it.accuracyPct }
                )
            )

        val hardBucket = sortByDue(pool.filter { it.category == WordCategory.HARD }).toMutableList()
        val midNewBucket = sortByDue(
            pool.filter { it.category == WordCategory.MEDIUM || it.category == WordCategory.NEW }
        ).toMutableList()
        val masteredBucket = sortByDue(pool.filter { it.category == WordCategory.MASTERED }).toMutableList()

        val hardQuota = (effectiveTarget * hardWeight).toInt()
        val midNewQuota = (effectiveTarget * midNewWeight).toInt()
        val masteredQuota = (effectiveTarget - hardQuota - midNewQuota).coerceAtLeast(0)

        val selected = mutableListOf<ReviewCandidate>()
        val selectedIds = mutableSetOf<String>()

        fun takeFrom(bucket: MutableList<ReviewCandidate>, count: Int) {
            var taken = 0
            val iter = bucket.iterator()
            while (iter.hasNext() && taken < count) {
                val item = iter.next()
                if (selectedIds.add(item.wordId)) {
                    selected.add(item)
                    iter.remove()
                    taken++
                }
            }
        }

        takeFrom(hardBucket, hardQuota)
        takeFrom(midNewBucket, midNewQuota)
        takeFrom(masteredBucket, masteredQuota)

        // Fill remaining gaps prioritizing Hard -> Medium/New -> Mastered
        if (selected.size < effectiveTarget) {
            val remainingNeeded = effectiveTarget - selected.size
            val fallback = hardBucket + midNewBucket + masteredBucket
            for (item in fallback) {
                if (selected.size >= effectiveTarget) break
                if (selectedIds.add(item.wordId)) {
                    selected.add(item)
                }
            }
        }

        // Preserve fair interleaving without strictly clumping one category
        return selected.take(effectiveTarget)
    }

    fun parseBoolCsv(csv: String): List<Boolean> {
        if (csv.isBlank()) return emptyList()
        return csv.split(",").mapNotNull {
            when (it.trim()) {
                "1", "true" -> true
                "0", "false" -> false
                else -> null
            }
        }
    }

    fun toBoolCsv(values: List<Boolean>): String =
        values.takeLast(MAX_WINDOW_SIZE).joinToString(",") { if (it) "1" else "0" }

    fun parseLongCsv(csv: String): List<Long> {
        if (csv.isBlank()) return emptyList()
        return csv.split(",").mapNotNull { it.trim().toLongOrNull() }
    }

    fun toLongCsv(values: List<Long>): String =
        values.takeLast(MAX_WINDOW_SIZE).joinToString(",")
}
