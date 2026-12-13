package com.example.travelassistantapp.service.auth

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Remembers which user is logged in (survives app restarts).
 * Repositories observe [currentUserId] so every screen automatically
 * switches to the logged-in user's data.
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("session", Context.MODE_PRIVATE)

    private val _currentUserId = MutableStateFlow(
        prefs.getLong(KEY_USER_ID, NO_USER).takeIf { it != NO_USER }
    )
    val currentUserId: StateFlow<Long?> = _currentUserId.asStateFlow()

    val isLoggedIn: Boolean get() = _currentUserId.value != null

    fun login(userId: Long) {
        prefs.edit().putLong(KEY_USER_ID, userId).apply()
        _currentUserId.value = userId
    }

    fun logout() {
        prefs.edit().remove(KEY_USER_ID).apply()
        _currentUserId.value = null
    }

    fun requireUserId(): Long =
        _currentUserId.value ?: throw IllegalStateException("No user is logged in")

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val NO_USER = -1L

        @Volatile
        private var INSTANCE: SessionManager? = null

        fun getInstance(context: Context): SessionManager =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: SessionManager(context).also { INSTANCE = it }
            }
    }
}
