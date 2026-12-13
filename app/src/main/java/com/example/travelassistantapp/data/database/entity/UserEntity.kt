package com.example.travelassistantapp.data.database.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["username"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    // NOCASE so "Viktor" and "viktor" count as the same username
    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val username: String,
    val passwordHash: String,
    val salt: String
)
