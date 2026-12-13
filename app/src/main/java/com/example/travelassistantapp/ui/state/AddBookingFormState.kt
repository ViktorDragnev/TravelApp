package com.example.travelassistantapp.ui.state

import com.example.travelassistantapp.data.database.enums.TravelType
import java.time.LocalDateTime

data class AddBookingFormState(
    val from: String = "",
    val to: String = "",
    val departureTime: LocalDateTime = LocalDateTime.now().plusDays(1),
    val priceInput: String = "",
    val type: TravelType = TravelType.PLANE,
    val notified: Boolean = false,
    val isCancelled: Boolean = false,
    val isSaving: Boolean = false,
    val errorMessage: String? = null,
    val isSaved: Boolean = false,
    val hasReturnBooking: Boolean = false,
    val returnDepartureTime: LocalDateTime? = null,
)