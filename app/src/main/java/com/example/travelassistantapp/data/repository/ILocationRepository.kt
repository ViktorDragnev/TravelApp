package com.example.travelassistantapp.data.repository

import com.example.travelassistantapp.data.database.entity.LocationEntity
import kotlinx.coroutines.flow.Flow

interface ILocationRepository {
    fun getAllLocations(): Flow<List<LocationEntity>>
    suspend fun getLocationById(id: Long): LocationEntity?
    suspend fun insertLocation(locationEntity: LocationEntity)
    suspend fun updateLocation(locationEntity: LocationEntity)
    suspend fun deleteLocation(locationEntity: LocationEntity)
    suspend fun deleteLocationById(id: Long)
}