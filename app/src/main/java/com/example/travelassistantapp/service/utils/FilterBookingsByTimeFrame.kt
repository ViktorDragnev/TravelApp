package com.example.travelassistantapp.service.utils

import com.example.travelassistantapp.data.database.entity.BookingEntity
import com.example.travelassistantapp.data.database.enums.FilterForTimeFrame
import java.time.LocalDateTime
import kotlin.collections.filter

fun filterBookingsByTimeFrame(
    filterForTimeFrameOptionsFilter: FilterForTimeFrame,
    list: List<BookingEntity>,
    fistDate: LocalDateTime?,
    lastDate: LocalDateTime?
): List<BookingEntity>{

    val currentDate = LocalDateTime.now()
    val startOfWeek = currentDate.minusDays(currentDate.dayOfWeek.value.toLong() - 1)
    val endOfWeek = startOfWeek.plusDays(6)

    return when (filterForTimeFrameOptionsFilter) {

        FilterForTimeFrame.THIS_WEEK -> list.filter { booking ->
            booking.departureTime in startOfWeek..endOfWeek
        }

        FilterForTimeFrame.THIS_MONTH -> list.filter { currentDate.monthValue == it.departureTime.monthValue }

        FilterForTimeFrame.THIS_YEAR -> list.filter { currentDate.year == it.departureTime.year }

        FilterForTimeFrame.CUSTOM -> {
            if (fistDate != null && lastDate != null)
                list.filter { it.departureTime in fistDate..lastDate }
            else list
        }
    }
}