package com.example.travelassistantapp.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.travelassistantapp.data.database.entity.MediaEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface MediaDao {

    @Query("SELECT * FROM media WHERE userId = :userId ORDER BY capturedAt DESC")
    fun getAllMedia(userId: Long): Flow<List<MediaEntity>>

    @Query("""
        SELECT * FROM media
        WHERE locationId = :locationId AND userId = :userId
        ORDER BY capturedAt DESC
    """)
    fun getMediaByLocation(locationId: Long, userId: Long): Flow<List<MediaEntity>>

    @Query("SELECT * FROM media WHERE id = :id AND userId = :userId")
    fun getMediaById(id: Long, userId: Long): Flow<MediaEntity?>

    @Insert
    suspend fun insertMedia(mediaEntity: MediaEntity): Long

    @Update
    suspend fun updateMedia(mediaEntity: MediaEntity)

    @Query("DELETE FROM media WHERE id = :id AND userId = :userId")
    suspend fun deleteMediaById(id: Long, userId: Long): Int

    @Query("""
        SELECT COUNT(*) FROM media
        WHERE locationId = :locationId AND userId = :userId
    """)
    fun getMediaCount(locationId: Long, userId: Long): Flow<Int>
}
