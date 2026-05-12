package com.sujian.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sentences")
data class SentenceEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val stableId: String = java.util.UUID.randomUUID().toString(),
    val body: String,
    val tags: String = "",
    val tagCategories: String = "",
    val source: String = "",
    val sourceCategory: String = "",
    val note: String = "",
    val isFavorite: Boolean = false,
    val isDraft: Boolean = false,
    val isAutoDraft: Boolean = false,
    val isDeleted: Boolean = false,
    val deletedAt: Long = 0L,
    val imageUri: String = "",
    val textAlign: String = "start",
    val textIndent: Int = 0,
    val textColor: String = "#24211E",
    val textSize: Int = 18,
    val isBold: Boolean = false,
    val isItalic: Boolean = false,
    val isUnderline: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
