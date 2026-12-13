package com.example.travelassistantapp.data.repository.impl

import com.example.travelassistantapp.data.database.dao.BookingDao
import com.example.travelassistantapp.data.database.dto.BookingDto
import com.example.travelassistantapp.data.database.entity.BookingEntity
import com.example.travelassistantapp.data.repository.IBookingRepository
import com.example.travelassistantapp.service.auth.SessionManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn

/** Bookings are scoped to the logged-in user; switching account switches the list. */
@OptIn(ExperimentalCoroutinesApi::class)
class RoomBookingRepository(
    private val bookingDao: BookingDao,
    private val session: SessionManager,
    private val applicationScope: CoroutineScope
): IBookingRepository {

    private val bookings: StateFlow<List<BookingEntity>> =
        session.currentUserId
            .flatMapLatest { userId ->
                if (userId == null) flowOf(emptyList()) else bookingDao.getAllBookings(userId)
            }
            .stateIn(
                scope = applicationScope,
                started = SharingStarted.WhileSubscribed(5000),
                initialValue = emptyList()
            )

    override fun getAllBookings(): StateFlow<List<BookingEntity>> {
        return bookings
    }

    override fun getBookingById(id: Long): BookingEntity? {
        return bookings.value.find { it.id == id }
    }

    override suspend fun insertBooking(bookingDto: BookingDto) {

        val bookingEntity = BookingEntity(
            userId = session.requireUserId(),
            from = bookingDto.from,
            to = bookingDto.to,
            departureTime = bookingDto.departureTime,
            price = bookingDto.price,
            type = bookingDto.type,
            isCancelled = bookingDto.isCancelled
        )

        bookingDao.insertBooking(bookingEntity)
    }

    override suspend fun updateBooking(bookingEntity: BookingEntity) {
        // Only allow updating a booking that belongs to the current user
        val userId = session.requireUserId()
        if (bookingEntity.userId != userId) return
        bookingDao.updateBooking(bookingEntity)
    }

    override suspend fun deleteBookingById(id: Long) {
        bookingDao.deleteBookingById(id, session.requireUserId())
    }
}
