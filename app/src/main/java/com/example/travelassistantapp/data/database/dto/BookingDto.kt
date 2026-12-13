package com.example.travelassistantapp.data.database.dto

import com.example.travelassistantapp.data.database.enums.TravelType
import java.time.LocalDateTime

data class BookingDto (
    val id: Long = 0,
    val from: String,
    val to: String,
    val departureTime: LocalDateTime,
    val price: Double,
    val type: TravelType,
    val isCancelled: Boolean
)