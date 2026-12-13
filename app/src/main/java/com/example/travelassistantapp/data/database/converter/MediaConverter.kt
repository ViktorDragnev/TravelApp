package com.example.travelassistantapp.data.database.converter

import androidx.room.TypeConverter
import com.example.travelassistantapp.data.database.enums.MediaType
import com.example.travelassistantapp.data.database.enums.TravelType

class MediaConverter {

    @TypeConverter
    fun fromMediaType(value: MediaType): String {
        return value.name
    }

    @TypeConverter
    fun toMediaType(value: String): MediaType {
        return MediaType.valueOf(value)
    }

    @TypeConverter
    fun fromTravelType(value: TravelType): String {
        return value.name
    }

    @TypeConverter
    fun toTravelType(value: String): TravelType {
        return TravelType.valueOf(value)
    }
}
