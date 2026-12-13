package com.example.travelassistantapp.data.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.travelassistantapp.data.database.entity.BookingEntity
import kotlinx.coroutines.flow.Flow


@Dao
interface BookingDao {

    @Query("SELECT * FROM booking WHERE userId = :userId ORDER BY departureTime ASC")
    fun getAllBookings(userId: Long): Flow<List<BookingEntity>>

    @Query("SELECT * FROM booking WHERE id = :id AND userId = :userId")
    fun getBookingById(id: Long, userId: Long): Flow<BookingEntity?>

    @Insert
    suspend fun insertBooking(bookingEntity: BookingEntity)

    @Update
    suspend fun updateBooking(bookingEntity: BookingEntity)

    @Query("DELETE FROM booking WHERE id = :id AND userId = :userId")
    suspend fun deleteBookingById(id: Long, userId: Long)
}
