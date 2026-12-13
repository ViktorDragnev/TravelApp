package com.example.travelassistantapp.service.utils

import com.example.travelassistantapp.data.database.entity.BookingEntity
import kotlin.collections.filter

fun filterBookingByCategory(list: List<BookingEntity>, filter: Int?): List<BookingEntity> {
    return filter?.let {
            id -> list.filter {
        it.type.ordinal == id
    }
    } ?: list
}