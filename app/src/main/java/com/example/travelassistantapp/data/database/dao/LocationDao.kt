package com.example.travelassistantapp.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.travelassistantapp.data.database.entity.LocationEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface LocationDao {

    @Query("SELECT * FROM locations WHERE userId = :userId ORDER BY name ASC")
    fun getAllLocations(userId: Long): Flow<List<LocationEntity>>

    @Query("SELECT * FROM locations WHERE id = :id AND userId = :userId")
    suspend fun getLocationById(id: Long, userId: Long): LocationEntity?

    @Insert
    suspend fun insertLocation(locationEntity: LocationEntity): Long

    @Update
    suspend fun updateLocation(locationEntity: LocationEntity)

    @Query("DELETE FROM locations WHERE id = :id AND userId = :userId")
    suspend fun deleteLocationById(id: Long, userId: Long)
}
