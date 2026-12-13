package com.example.travelassistantapp.data.repository.impl

import com.example.travelassistantapp.data.database.dao.MediaDao
import com.example.travelassistantapp.data.database.entity.MediaEntity
import com.example.travelassistantapp.data.repository.IMediaRepository
import com.example.travelassistantapp.service.auth.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** Every query is scoped to the logged-in user; switching account switches the gallery. */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomMediaRepository(
    private val mediaDao: MediaDao,
    private val session: SessionManager
): IMediaRepository {

    override fun getAllMedia(): Flow<List<MediaEntity>> =
        session.currentUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else mediaDao.getAllMedia(userId)
        }

    override fun getMediaByLocation(locationId: Long): Flow<List<MediaEntity>> =
        session.currentUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList())
            else mediaDao.getMediaByLocation(locationId, userId)
        }

    override fun getMediaById(id: Long): Flow<MediaEntity?> =
        session.currentUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(null) else mediaDao.getMediaById(id, userId)
        }

    override fun getMediaCount(locationId: Long): Flow<Int> =
        session.currentUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(0) else mediaDao.getMediaCount(locationId, userId)
        }

    override suspend fun insertMedia(mediaEntity: MediaEntity): Long =
        mediaDao.insertMedia(mediaEntity.copy(userId = session.requireUserId()))

    override suspend fun updateMedia(mediaEntity: MediaEntity) {
        mediaDao.updateMedia(mediaEntity.copy(userId = session.requireUserId()))
    }

    override suspend fun deleteMedia(mediaEntity: MediaEntity) {
        mediaDao.deleteMediaById(mediaEntity.id, session.requireUserId())
    }
}
