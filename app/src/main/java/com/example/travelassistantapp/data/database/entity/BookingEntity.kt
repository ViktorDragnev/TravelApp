package com.example.travelassistantapp.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.travelassistantapp.data.database.enums.TravelType
import java.time.LocalDateTime

@Entity(
    tableName = "booking",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("userId")]
)
data class BookingEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // Filled in by the repository from the logged-in session
    val userId: Long = 0,
    val from: String,
    val to: String,
    val departureTime: LocalDateTime,
    val price: Double,
    val type: TravelType,
    val isCancelled: Boolean = false
)
