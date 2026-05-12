package com.sujian.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SentenceDao {
    @Query("SELECT * FROM sentences WHERE isDraft = 0 AND isDeleted = 0 ORDER BY isFavorite DESC, createdAt DESC")
    fun observeAll(): Flow<List<SentenceEntry>>

    @Query("SELECT * FROM sentences WHERE isDraft = 1 AND isDeleted = 0 ORDER BY updatedAt DESC, createdAt DESC")
    fun observeDrafts(): Flow<List<SentenceEntry>>

    @Query("SELECT * FROM sentences WHERE isDeleted = 1 ORDER BY deletedAt DESC, updatedAt DESC")
    fun observeTrash(): Flow<List<SentenceEntry>>

    @Insert
    suspend fun insert(entry: SentenceEntry): Long

    @Query("SELECT COUNT(*) FROM sentences WHERE stableId = :stableId")
    suspend fun countByStableId(stableId: String): Int

    @Query("SELECT * FROM sentences WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): SentenceEntry?

    @Update
    suspend fun update(entry: SentenceEntry)

    @Delete
    suspend fun delete(entry: SentenceEntry)

    @Query("DELETE FROM sentences WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM sentences WHERE isDeleted = 1 AND deletedAt < :cutoff")
    suspend fun deleteTrashOlderThan(cutoff: Long)
}
