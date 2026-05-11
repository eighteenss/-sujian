package com.sujian.app.data

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "album_sentence_refs",
    primaryKeys = ["albumId", "sentenceId"],
    indices = [Index("albumId"), Index("sentenceId")]
)
data class AlbumSentenceCrossRef(
    val albumId: Long,
    val sentenceId: Long,
    val createdAt: Long = System.currentTimeMillis()
)
