package com.example.travelassistantapp.data.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.travelassistantapp.data.database.enums.MediaType

@Entity(
    tableName = "media",
    foreignKeys = [
        ForeignKey(
            entity = LocationEntity::class,
            parentColumns = ["id"],
            childColumns = ["locationId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["id"],
            childColumns = ["userId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index("locationId"),
        Index("capturedAt"),
        Index("userId")
    ]
)
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // Filled in by the repository from the logged-in session
    val userId: Long = 0,
    val locationId: Long? = null,
    val uri: String,
    val type: MediaType = MediaType.IMAGE,
    val fileName: String,
    val capturedAt: Long = System.currentTimeMillis(),
)
