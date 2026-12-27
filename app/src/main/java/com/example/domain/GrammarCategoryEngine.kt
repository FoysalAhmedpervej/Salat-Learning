package com.example.domain

/**
 * Classifies grammar quiz mastery separately from vocabulary words.
 * Uses the last up-to-5 grammar quiz answers (or the completed short quiz score):
 * - 0 answers -> NEW
 * - 85%+ correct -> MASTERED
 * - 55%+ correct -> MEDIUM
 * - <55% correct -> HARD
 */
object GrammarCategoryEngine {
    fun classifyFromResults(results: List<Boolean>): WordCategory {
        val window = results.takeLast(5)
        if (window.isEmpty()) return WordCategory.NEW
        val pct = CategoryEngine.accuracyPct(window)
        return when {
            pct >= 85.0 -> WordCategory.MASTERED
            pct >= 55.0 -> WordCategory.MEDIUM
            else -> WordCategory.HARD
        }
    }

    fun classifyQuizScore(correct: Int, total: Int): WordCategory {
        if (total <= 0) return WordCategory.NEW
        val pct = (correct.toDouble() / total.toDouble()) * 100.0
        return when {
            pct >= 85.0 -> WordCategory.MASTERED
            pct >= 55.0 -> WordCategory.MEDIUM
            else -> WordCategory.HARD
        }
    }
}
