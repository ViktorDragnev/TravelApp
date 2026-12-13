package com.example.travelassistantapp.data.database.dto

import com.example.travelassistantapp.data.database.enums.MediaType

data class MediaDto(
    val id: Long,
    val uri: String,
    val type: MediaType,
    val fileName: String,
    val capturedAt: Long,
    val latitude: Double,
    val longitude: Double
)