package com.example.domain

import com.example.data.local.WordEntity
import com.example.data.model.VerseJson
import kotlin.random.Random

enum class QuestionType(val labelBn: String) {
    ARABIC_TO_BANGLA("আরবি থেকে বাংলা"),
    BANGLA_TO_ARABIC("বাংলা থেকে আরবি"),
    ROOT("মূল অক্ষর (Root)"),
    FILL_MISSING_WORD("শূন্যস্থান পূরণ"),
}

data class QuizOption(
    val id: String,
    val text: String,
    val isArabic: Boolean,
)

data class QuizQuestion(
    val id: String,
    val word: WordEntity,
    val type: QuestionType,
    val promptTitleBn: String,
    val promptMain: String,
    val promptMainIsArabic: Boolean,
    val promptSubtitle: String? = null,
    val options: List<QuizOption>,
    val correctOptionId: String,
)

object QuizEngine {

    /**
     * Generates a balanced set of questions covering all 4 question types:
     * Arabic -> Bangla, Bangla -> Arabic, Root, and Fill missing word in an ayah/dua.
     */
    fun generateQuestions(
        targetWords: List<WordEntity>,
        distractorPool: List<WordEntity>,
        versesByWordId: Map<String, VerseJson> = emptyMap(),
        random: Random = Random.Default,
    ): List<QuizQuestion> {
        if (targetWords.isEmpty()) return emptyList()
        val allPool = if (distractorPool.size >= 4) distractorPool else targetWords

        return targetWords.mapIndexed { idx, word ->
            val preferredTypes = buildList {
                add(QuestionType.ARABIC_TO_BANGLA)
                add(QuestionType.BANGLA_TO_ARABIC)
                if (word.root.isNotBlank() && word.root != "—" && word.root != "-") {
                    add(QuestionType.ROOT)
                }
                if (versesByWordId.containsKey(word.id)) {
                    add(QuestionType.FILL_MISSING_WORD)
                }
            }
            val chosenType = preferredTypes[idx % preferredTypes.size]
            buildQuestionForType(word, chosenType, allPool, versesByWordId[word.id], random)
        }
    }

    private fun buildQuestionForType(
        word: WordEntity,
        type: QuestionType,
        pool: List<WordEntity>,
        verse: VerseJson?,
        random: Random,
    ): QuizQuestion {
        val others = pool.filter { it.id != word.id }.shuffled(random)
        return when (type) {
            QuestionType.ARABIC_TO_BANGLA -> {
                val distractors = others.distinctBy { it.meaningBn }
                    .filter { it.meaningBn != word.meaningBn }
                    .take(3)
                val options = (listOf(word) + distractors)
                    .map { QuizOption(it.id, it.meaningBn, isArabic = false) }
                    .shuffled(random)
                QuizQuestion(
                    id = "q_${word.id}_a2b",
                    word = word,
                    type = type,
                    promptTitleBn = "এই আরবি শব্দের বাংলা অর্থ কী?",
                    promptMain = word.arabic,
                    promptMainIsArabic = true,
                    promptSubtitle = word.transliterationBn,
                    options = options,
                    correctOptionId = word.id,
                )
            }

            QuestionType.BANGLA_TO_ARABIC -> {
                val distractors = others.distinctBy { it.arabic }
                    .filter { it.arabic != word.arabic }
                    .take(3)
                val options = (listOf(word) + distractors)
                    .map { QuizOption(it.id, it.arabic, isArabic = true) }
                    .shuffled(random)
                QuizQuestion(
                    id = "q_${word.id}_b2a",
                    word = word,
                    type = type,
                    promptTitleBn = "নিচের অর্থের সঠিক আরবি শব্দটি বেছে নিন",
                    promptMain = word.meaningBn,
                    promptMainIsArabic = false,
                    promptSubtitle = word.partOfSpeechBn,
                    options = options,
                    correctOptionId = word.id,
                )
            }

            QuestionType.ROOT -> {
                val rootDistractors = others
                    .map { it.root }
                    .filter { it.isNotBlank() && it != "—" && it != "-" && it != word.root }
                    .distinct()
                    .take(3)
                val fallbackRoots = listOf("ر ح م", "ع ب د", "س م ع", "ك ت ب", "ع ل م", "ق و ل")
                    .filter { it != word.root && it !in rootDistractors }
                val finalDistractors = (rootDistractors + fallbackRoots).take(3)
                val options = (listOf(QuizOption("correct_${word.id}", word.root, isArabic = true)) +
                    finalDistractors.mapIndexed { i, r -> QuizOption("d_${i}_$r", r, isArabic = true) })
                    .shuffled(random)
                QuizQuestion(
                    id = "q_${word.id}_root",
                    word = word,
                    type = type,
                    promptTitleBn = "এই শব্দের আরবি মূল অক্ষর (Root) কোনটি?",
                    promptMain = word.arabic,
                    promptMainIsArabic = true,
                    promptSubtitle = word.meaningBn,
                    options = options,
                    correctOptionId = "correct_${word.id}",
                )
            }

            QuestionType.FILL_MISSING_WORD -> {
                val verseText = verse?.arabic ?: word.otherQuranExampleAr
                val blanked = if (verseText.contains(word.arabic)) {
                    verseText.replaceFirst(word.arabic, "______")
                } else {
                    val tokens = verseText.split(" ")
                    if (tokens.size >= 2) {
                        val pos = (word.orderIndex % tokens.size).coerceIn(0, tokens.lastIndex)
                        tokens.toMutableList().apply { set(pos, "______") }.joinToString(" ")
                    } else {
                        "______"
                    }
                }
                val distractors = others.distinctBy { it.arabic }
                    .filter { it.arabic != word.arabic }
                    .take(3)
                val options = (listOf(word) + distractors)
                    .map { QuizOption(it.id, it.arabic, isArabic = true) }
                    .shuffled(random)
                QuizQuestion(
                    id = "q_${word.id}_fill",
                    word = word,
                    type = type,
                    promptTitleBn = "আয়াত বা দোয়ার শূন্যস্থানে সঠিক শব্দ বসান",
                    promptMain = blanked,
                    promptMainIsArabic = true,
                    promptSubtitle = verse?.meaningBn ?: word.meaningBn,
                    options = options,
                    correctOptionId = word.id,
                )
            }
        }
    }
}
