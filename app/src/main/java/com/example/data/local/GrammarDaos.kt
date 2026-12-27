package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GrammarDao {
    @Query("SELECT * FROM grammar_lessons ORDER BY orderIndex ASC")
    fun observeAllLessons(): Flow<List<GrammarLessonEntity>>

    @Query("SELECT * FROM grammar_lessons WHERE id = :lessonId LIMIT 1")
    suspend fun getLessonById(lessonId: String): GrammarLessonEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLessons(lessons: List<GrammarLessonEntity>)

    @Query("SELECT * FROM grammar_progress")
    fun observeAllGrammarProgress(): Flow<List<GrammarProgressEntity>>

    @Query("SELECT * FROM grammar_progress WHERE lessonId = :lessonId LIMIT 1")
    suspend fun getGrammarProgress(lessonId: String): GrammarProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGrammarProgress(progress: GrammarProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllGrammarProgress(list: List<GrammarProgressEntity>)

    @Query("DELETE FROM grammar_progress")
    suspend fun clearAllGrammarProgress()

    @Query("SELECT * FROM word_grammar_links")
    fun observeAllLinks(): Flow<List<WordGrammarLinkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertLinks(links: List<WordGrammarLinkEntity>)
}
