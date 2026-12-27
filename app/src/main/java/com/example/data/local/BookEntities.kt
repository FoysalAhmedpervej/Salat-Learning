package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "book_reading_state")
data class BookReadingStateEntity(
    @PrimaryKey val id: Int = 1,
    val lastAnchorId: String = "front:cover",
    val lastScrollOffsetPx: Int = 0,
    val readingMode: String = "PAGE", // "PAGE" | "SCROLL"
    val hideMeanings: Boolean = false,
    val fontScale: Float = 1.0f,
    val arabicScale: Float = 1.0f,
    val lineSpacing: Float = 1.50f,
    val updatedAtMs: Long = 0L,
)

@Entity(
    tableName = "book_bookmarks",
    indices = [Index("chapterId"), Index("createdAtMs")]
)
data class BookBookmarkEntity(
    @PrimaryKey val anchorId: String,
    val chapterId: String,
    val labelBn: String,
    val createdAtMs: Long,
)

@Entity(
    tableName = "book_annotations",
    indices = [Index("anchorId"), Index("chapterId"), Index("updatedAtMs")]
)
data class BookAnnotationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val anchorId: String,
    val chapterId: String,
    val highlightColorKey: String = "GOLD", // "NONE" | "GOLD" | "SAGE" | "SKY"
    val excerptBn: String = "",
    val noteText: String = "",
    val updatedAtMs: Long = 0L,
)
