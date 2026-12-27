package com.example

import com.example.domain.CategoryEngine
import com.example.domain.ReviewCandidate
import com.example.domain.ThresholdConfig
import com.example.domain.WordCategory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoryEngineTest {

    @Test
    fun fewerThanThreeAttempts_isNew() {
        assertEquals(
            WordCategory.NEW,
            CategoryEngine.classify(
                previousCategory = WordCategory.NEW,
                last5Results = listOf(true, true),
                last5TimesMs = listOf(1_200L, 1_500L),
            )
        )
    }

    @Test
    fun threeCorrectFastAttempts_isMastered() {
        assertEquals(
            WordCategory.MASTERED,
            CategoryEngine.classify(
                previousCategory = WordCategory.NEW,
                last5Results = listOf(true, true, true),
                last5TimesMs = listOf(2_100L, 3_200L, 1_900L),
            )
        )
    }

    @Test
    fun threeCorrectButSlowMedian_isMediumNotMastered() {
        // Median is 4_500ms (>= 4_000ms limit)
        assertEquals(
            WordCategory.MEDIUM,
            CategoryEngine.classify(
                previousCategory = WordCategory.NEW,
                last5Results = listOf(true, true, true),
                last5TimesMs = listOf(3_000L, 4_500L, 5_100L),
            )
        )
    }

    @Test
    fun accuracyAtLeast60Below90_isMedium() {
        // 4/5 = 80%
        assertEquals(
            WordCategory.MEDIUM,
            CategoryEngine.classify(
                previousCategory = WordCategory.NEW,
                last5Results = listOf(true, true, false, true, true),
                last5TimesMs = listOf(2_000L, 2_000L, 2_000L, 2_000L, 2_000L),
            )
        )
    }

    @Test
    fun accuracyBelow60_isHard() {
        // 2/5 = 40%
        assertEquals(
            WordCategory.HARD,
            CategoryEngine.classify(
                previousCategory = WordCategory.MEDIUM,
                last5Results = listOf(true, false, false, true, false),
                last5TimesMs = listOf(2_000L, 3_000L, 2_500L, 3_100L, 2_900L),
            )
        )
    }

    @Test
    fun wrongAnswerOnMastered_movesToMediumImmediately() {
        // Even if thresholds are lowered so 4/5 (80%) would still qualify as Mastered,
        // a wrong answer on a MASTERED word MUST demote it to MEDIUM immediately.
        val relaxedConfig = ThresholdConfig(
            minAttempts = 3,
            masteredAccuracyPct = 75,
            masteredMaxMedianMs = 5_000L,
            mediumAccuracyPct = 50,
        )
        assertEquals(
            WordCategory.MEDIUM,
            CategoryEngine.classify(
                previousCategory = WordCategory.MASTERED,
                last5Results = listOf(true, true, true, true, false),
                last5TimesMs = listOf(1_500L, 1_800L, 1_900L, 2_000L, 2_100L),
                config = relaxedConfig,
                lastAnswerCorrect = false,
            )
        )
    }

    @Test
    fun editableThresholds_changeClassification() {
        val strict = ThresholdConfig(
            minAttempts = 4,
            masteredAccuracyPct = 95,
            masteredMaxMedianMs = 2_500L,
            mediumAccuracyPct = 70,
        )
        // Only 3 attempts -> NEW under minAttempts = 4
        assertEquals(
            WordCategory.NEW,
            CategoryEngine.classify(
                previousCategory = WordCategory.NEW,
                last5Results = listOf(true, true, true),
                last5TimesMs = listOf(1_500L, 1_800L, 2_000L),
                config = strict,
            )
        )
        // 3/5 = 60% -> HARD under mediumAccuracyPct = 70
        assertEquals(
            WordCategory.HARD,
            CategoryEngine.classify(
                previousCategory = WordCategory.NEW,
                last5Results = listOf(true, true, true, false, false),
                last5TimesMs = listOf(1_500L, 1_800L, 2_000L, 2_100L, 2_200L),
                config = strict,
            )
        )
    }

    @Test
    fun medianMs_handlesOddAndEvenLists() {
        assertEquals(3_000L, CategoryEngine.medianMs(listOf(5_000L, 1_000L, 3_000L)))
        assertEquals(2_500L, CategoryEngine.medianMs(listOf(1_000L, 2_000L, 3_000L, 8_000L)))
    }

    @Test
    fun spacedRepetition_resetsOnWrongAndGrowsOnCorrect() {
        val now = 1_000_000L
        val first = CategoryEngine.nextSpacedRepetition(0, 2.5, 0, true, 2_000L, now)
        assertEquals(1, first.intervalDays)
        assertEquals(1, first.repetitions)

        val second = CategoryEngine.nextSpacedRepetition(first.intervalDays, first.easeFactor, first.repetitions, true, 2_000L, now)
        assertEquals(3, second.intervalDays)
        assertEquals(2, second.repetitions)

        val wrong = CategoryEngine.nextSpacedRepetition(second.intervalDays, second.easeFactor, second.repetitions, false, 3_000L, now)
        assertEquals(0, wrong.intervalDays)
        assertEquals(0, wrong.repetitions)
        assertTrue(wrong.nextReviewAtMs > now)
    }

    @Test
    fun weightedReviewMix_targets50_30_20_andFillsGaps() {
        val now = 10_000L
        val pool = buildList {
            repeat(8) { i -> add(ReviewCandidate("h$i", "t1", WordCategory.HARD, now - 100, 30.0)) }
            repeat(6) { i -> add(ReviewCandidate("m$i", "t1", WordCategory.MEDIUM, now - 50, 70.0)) }
            repeat(6) { i -> add(ReviewCandidate("k$i", "t1", WordCategory.MASTERED, now - 10, 100.0)) }
        }
        val mix = CategoryEngine.buildWeightedReviewMix(pool, targetCount = 10, nowMs = now)
        assertEquals(10, mix.size)
        assertEquals(5, mix.count { it.category == WordCategory.HARD })
        assertEquals(3, mix.count { it.category == WordCategory.MEDIUM || it.category == WordCategory.NEW })
        assertEquals(2, mix.count { it.category == WordCategory.MASTERED })

        // Gap filling when HARD only has 2 words
        val shortHardPool = buildList {
            repeat(2) { i -> add(ReviewCandidate("h$i", "t1", WordCategory.HARD, now - 100, 30.0)) }
            repeat(5) { i -> add(ReviewCandidate("n$i", "t1", WordCategory.NEW, now - 50, 0.0)) }
            repeat(5) { i -> add(ReviewCandidate("k$i", "t1", WordCategory.MASTERED, now - 10, 100.0)) }
        }
        val gapFilled = CategoryEngine.buildWeightedReviewMix(shortHardPool, targetCount = 10, nowMs = now)
        assertEquals(10, gapFilled.size)
        assertEquals(2, gapFilled.count { it.category == WordCategory.HARD })
    }
}
