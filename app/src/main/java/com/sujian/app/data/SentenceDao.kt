package com.sujian.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SentenceDao {
    @Query("SELECT * FROM sentences ORDER BY isFavorite DESC, createdAt DESC")
    fun observeAll(): Flow<List<SentenceEntry>>

    @Insert
    suspend fun insert(entry: SentenceEntry)

    @Update
    suspend fun update(entry: SentenceEntry)

    @Delete
    suspend fun delete(entry: SentenceEntry)
}
