package com.example.travelassistantapp.service.utils

import com.example.travelassistantapp.data.database.entity.BookingEntity
import com.example.travelassistantapp.data.database.enums.SortingOptions


fun sortBookingByValueOrDate(list: List<BookingEntity>, sort: SortingOptions): List<BookingEntity> {
    return when (sort) {
        SortingOptions.AMOUNT_DESCENDING -> list.sortedByDescending { it.price }
        SortingOptions.DATE_DESCENDING -> list.sortedByDescending { it.departureTime }
        SortingOptions.AMOUNT_ASCENDING -> list.sortedBy { it.price }
        SortingOptions.DATE_ASCENDING -> list.sortedBy { it.departureTime }
    }
}