package com.sujian.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {
    @Query("SELECT * FROM albums ORDER BY updatedAt DESC, createdAt DESC")
    fun observeAlbums(): Flow<List<AlbumEntry>>

    @Query("SELECT * FROM album_sentence_refs")
    fun observeAlbumRefs(): Flow<List<AlbumSentenceCrossRef>>

    @Insert
    suspend fun insertAlbum(album: AlbumEntry): Long

    @Update
    suspend fun updateAlbum(album: AlbumEntry)

    @Query("DELETE FROM albums WHERE id = :albumId")
    suspend fun deleteAlbum(albumId: Long)

    @Query("DELETE FROM album_sentence_refs WHERE albumId = :albumId")
    suspend fun deleteRefsForAlbum(albumId: Long)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addSentenceToAlbum(ref: AlbumSentenceCrossRef)

    @Query("DELETE FROM album_sentence_refs WHERE albumId = :albumId AND sentenceId = :sentenceId")
    suspend fun removeSentenceFromAlbum(albumId: Long, sentenceId: Long)

    @Query("DELETE FROM album_sentence_refs WHERE sentenceId = :sentenceId")
    suspend fun removeSentenceFromAllAlbums(sentenceId: Long)
}
