package com.example.travelassistantapp.data.repository

import com.example.travelassistantapp.data.database.entity.UserEntity
import kotlinx.coroutines.flow.Flow

interface IAuthRepository {
    val currentUser: Flow<UserEntity?>
    fun isLoggedIn(): Boolean
    suspend fun register(username: String, password: String): Result<Unit>
    suspend fun login(username: String, password: String): Result<Unit>
    suspend fun changeUsername(newUsername: String, currentPassword: String): Result<Unit>
    suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit>
    fun logout()
}
