package com.example.travelassistantapp.data.mapper

import com.example.travelassistantapp.data.database.dto.BookingDto
import com.example.travelassistantapp.data.database.entity.BookingEntity

object BookingMapper {

    fun BookingDto.toEntity(): BookingEntity = BookingEntity(
        from = from,
        to = to,
        departureTime = departureTime,
        price = price,
        type = type,
        isCancelled = isCancelled
    )

    fun BookingEntity.toDto(): BookingDto = BookingDto(
        id = id,
        from = from,
        to = to,
        departureTime = departureTime,
        price = price,
        type = type,
        isCancelled = isCancelled
    )

    fun List<BookingDto>.toEntityList(): List<BookingEntity> = map { it.toEntity() }
    fun List<BookingEntity>.toDtoList(): List<BookingDto> = map { it.toDto() }
}