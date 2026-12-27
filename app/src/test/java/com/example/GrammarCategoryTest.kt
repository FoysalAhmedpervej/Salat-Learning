package com.example

import com.example.domain.GrammarCategoryEngine
import com.example.domain.WordCategory
import org.junit.Assert.assertEquals
import org.junit.Test

class GrammarCategoryTest {

    @Test
    fun classifyFromResults_emptyIsNew() {
        assertEquals(WordCategory.NEW, GrammarCategoryEngine.classifyFromResults(emptyList()))
    }

    @Test
    fun classifyFromResults_masteredRequires85Plus() {
        assertEquals(
            WordCategory.MASTERED,
            GrammarCategoryEngine.classifyFromResults(listOf(true, true, true)),
        )
        assertEquals(
            WordCategory.MEDIUM,
            GrammarCategoryEngine.classifyFromResults(listOf(true, true, true, true, false)),
        )
    }

    @Test
    fun classifyFromResults_usesOnlyLast5() {
        // First 3 wrong, last 5 all right -> MASTERED
        val results = listOf(false, false, false, true, true, true, true, true)
        assertEquals(WordCategory.MASTERED, GrammarCategoryEngine.classifyFromResults(results))
    }

    @Test
    fun classifyFromResults_mediumAndHardBoundaries() {
        // 3 of 5 = 60% -> MEDIUM
        assertEquals(
            WordCategory.MEDIUM,
            GrammarCategoryEngine.classifyFromResults(listOf(true, true, true, false, false)),
        )
        // 2 of 5 = 40% -> HARD
        assertEquals(
            WordCategory.HARD,
            GrammarCategoryEngine.classifyFromResults(listOf(true, true, false, false, false)),
        )
    }

    @Test
    fun classifyQuizScore_matchesThresholds() {
        assertEquals(WordCategory.NEW, GrammarCategoryEngine.classifyQuizScore(0, 0))
        assertEquals(WordCategory.MASTERED, GrammarCategoryEngine.classifyQuizScore(3, 3))
        assertEquals(WordCategory.MEDIUM, GrammarCategoryEngine.classifyQuizScore(2, 3))
        assertEquals(WordCategory.HARD, GrammarCategoryEngine.classifyQuizScore(1, 3))
    }
}
