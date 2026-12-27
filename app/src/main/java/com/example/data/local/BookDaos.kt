package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {
    @Query("SELECT * FROM book_reading_state WHERE id = 1")
    fun observeReadingState(): Flow<BookReadingStateEntity?>

    @Query("SELECT * FROM book_reading_state WHERE id = 1")
    suspend fun getReadingState(): BookReadingStateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveReadingState(state: BookReadingStateEntity)

    @Query("SELECT * FROM book_bookmarks ORDER BY createdAtMs DESC")
    fun observeBookmarks(): Flow<List<BookBookmarkEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addBookmark(bookmark: BookBookmarkEntity)

    @Query("DELETE FROM book_bookmarks WHERE anchorId = :anchorId")
    suspend fun removeBookmark(anchorId: String)

    @Query("SELECT * FROM book_annotations ORDER BY updatedAtMs DESC")
    fun observeAnnotations(): Flow<List<BookAnnotationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAnnotation(annotation: BookAnnotationEntity): Long

    @Query("DELETE FROM book_annotations WHERE id = :id")
    suspend fun deleteAnnotationById(id: Long)

    @Query("DELETE FROM book_annotations WHERE anchorId = :anchorId")
    suspend fun deleteAnnotationsForAnchor(anchorId: String)
}
