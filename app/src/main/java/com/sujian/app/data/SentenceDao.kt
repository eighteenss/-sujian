package com.sujian.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SentenceDao {
    @Query("SELECT * FROM sentences WHERE isDraft = 0 ORDER BY isFavorite DESC, createdAt DESC")
    fun observeAll(): Flow<List<SentenceEntry>>

    @Query("SELECT * FROM sentences WHERE isDraft = 1 ORDER BY updatedAt DESC, createdAt DESC")
    fun observeDrafts(): Flow<List<SentenceEntry>>

    @Insert
    suspend fun insert(entry: SentenceEntry): Long

    @Update
    suspend fun update(entry: SentenceEntry)

    @Delete
    suspend fun delete(entry: SentenceEntry)
}
