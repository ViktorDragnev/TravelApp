package com.example.travelassistantapp.data.repository.impl

import com.example.travelassistantapp.data.database.dao.LocationDao
import com.example.travelassistantapp.data.database.entity.LocationEntity
import com.example.travelassistantapp.data.repository.ILocationRepository
import com.example.travelassistantapp.service.auth.SessionManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/** Every query is scoped to the logged-in user; switching account switches the data. */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomLocationRepository(
    private val locationDao: LocationDao,
    private val session: SessionManager
) : ILocationRepository {

    override fun getAllLocations(): Flow<List<LocationEntity>> =
        session.currentUserId.flatMapLatest { userId ->
            if (userId == null) flowOf(emptyList()) else locationDao.getAllLocations(userId)
        }

    override suspend fun getLocationById(id: Long): LocationEntity? {
        val userId = session.currentUserId.value ?: return null
        return locationDao.getLocationById(id, userId)
    }

    override suspend fun insertLocation(locationEntity: LocationEntity) {
        locationDao.insertLocation(locationEntity.copy(userId = session.requireUserId()))
    }

    override suspend fun updateLocation(locationEntity: LocationEntity) {
        locationDao.updateLocation(locationEntity.copy(userId = session.requireUserId()))
    }

    override suspend fun deleteLocation(locationEntity: LocationEntity) {
        locationDao.deleteLocationById(locationEntity.id, session.requireUserId())
    }

    override suspend fun deleteLocationById(id: Long) {
        locationDao.deleteLocationById(id, session.requireUserId())
    }
}
