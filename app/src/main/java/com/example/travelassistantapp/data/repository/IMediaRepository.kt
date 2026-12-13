package com.example.travelassistantapp.data.repository

import com.example.travelassistantapp.data.database.entity.MediaEntity
import kotlinx.coroutines.flow.Flow

interface IMediaRepository {
    fun getAllMedia(): Flow<List<MediaEntity>>
    fun getMediaByLocation(locationId: Long): Flow<List<MediaEntity>>
    fun getMediaById(id: Long): Flow<MediaEntity?>
    fun getMediaCount(locationId: Long): Flow<Int>
    suspend fun insertMedia(mediaEntity: MediaEntity): Long
    suspend fun updateMedia(mediaEntity: MediaEntity)
    suspend fun deleteMedia(mediaEntity: MediaEntity)
}
