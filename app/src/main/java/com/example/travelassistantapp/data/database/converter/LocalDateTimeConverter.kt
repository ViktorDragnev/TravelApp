package com.example.travelassistantapp.data.database.converter

import androidx.room.TypeConverter
import java.time.LocalDateTime

class LocalDateTimeConverter {
    @TypeConverter
    fun fromTimestamp(value: String?): LocalDateTime? =
        value?.let { LocalDateTime.parse(it) }

    @TypeConverter
    fun dateTimeToTimestamp(dateTime: LocalDateTime?): String? =
        dateTime?.toString()
}