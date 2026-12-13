package com.example.travelassistantapp.data.repository

import com.example.travelassistantapp.data.database.dto.BookingDto
import com.example.travelassistantapp.data.database.entity.BookingEntity
import kotlinx.coroutines.flow.StateFlow

interface IBookingRepository {
    fun getAllBookings(): StateFlow<List<BookingEntity>>
    fun getBookingById(id: Long): BookingEntity?
    suspend fun insertBooking(bookingDto: BookingDto)
    suspend fun updateBooking(bookingEntity: BookingEntity)
    suspend fun deleteBookingById(id: Long)
}
