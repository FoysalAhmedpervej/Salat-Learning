package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface TopicDao {
    @Query("SELECT * FROM topics ORDER BY orderIndex ASC")
    fun observeAllTopics(): Flow<List<TopicEntity>>

    @Query("SELECT * FROM topics WHERE id = :topicId LIMIT 1")
    suspend fun getTopicById(topicId: String): TopicEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTopics(topics: List<TopicEntity>)

    @Query("SELECT COUNT(*) FROM topics")
    suspend fun countTopics(): Int
}

@Dao
interface WordDao {
    @Query("SELECT * FROM words ORDER BY topicId ASC, orderIndex ASC")
    fun observeAllWords(): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE topicId = :topicId ORDER BY orderIndex ASC")
    fun observeWordsByTopic(topicId: String): Flow<List<WordEntity>>

    @Query("SELECT * FROM words WHERE topicId = :topicId ORDER BY orderIndex ASC")
    suspend fun getWordsByTopic(topicId: String): List<WordEntity>

    @Query("SELECT * FROM words")
    suspend fun getAllWords(): List<WordEntity>

    @Query("SELECT * FROM words WHERE id = :wordId LIMIT 1")
    suspend fun getWordById(wordId: String): WordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertWords(words: List<WordEntity>)

    @Query("SELECT * FROM words WHERE arabic LIKE '%' || :query || '%' OR meaningBn LIKE '%' || :query || '%' OR root LIKE '%' || :query || '%' OR transliterationBn LIKE '%' || :query || '%' ORDER BY orderIndex ASC")
    fun searchWords(query: String): Flow<List<WordEntity>>
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM word_progress")
    fun observeAllProgress(): Flow<List<WordProgressEntity>>

    @Query("SELECT * FROM word_progress WHERE topicId = :topicId")
    fun observeProgressByTopic(topicId: String): Flow<List<WordProgressEntity>>

    @Query("SELECT * FROM word_progress WHERE wordId = :wordId LIMIT 1")
    suspend fun getProgress(wordId: String): WordProgressEntity?

    @Query("SELECT * FROM word_progress")
    suspend fun getAllProgress(): List<WordProgressEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: WordProgressEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAllProgress(progressList: List<WordProgressEntity>)

    @Insert
    suspend fun insertAttemptLog(log: AttemptLogEntity)

    @Query("SELECT * FROM attempt_logs ORDER BY timestampMs DESC LIMIT 200")
    fun observeRecentAttempts(): Flow<List<AttemptLogEntity>>

    @Query("DELETE FROM word_progress")
    suspend fun clearAllProgress()

    @Query("DELETE FROM attempt_logs")
    suspend fun clearAllAttemptLogs()
}

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY createdAtMs DESC")
    fun observeAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE itemType = :itemType AND itemId = :itemId)")
    fun observeIsBookmarked(itemType: String, itemId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE itemType = :itemType AND itemId = :itemId")
    suspend fun removeBookmark(itemType: String, itemId: String)
}

@Dao
interface SettingsDao {
    @Query("SELECT * FROM app_settings WHERE id = 1")
    fun observeSettings(): Flow<AppSettingsEntity?>

    @Query("SELECT * FROM app_settings WHERE id = 1")
    suspend fun getSettings(): AppSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveSettings(settings: AppSettingsEntity)
}
