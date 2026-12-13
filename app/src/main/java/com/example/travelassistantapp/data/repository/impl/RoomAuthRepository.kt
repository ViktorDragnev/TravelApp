package com.example.travelassistantapp.data.repository.impl

import android.database.sqlite.SQLiteConstraintException
import com.example.travelassistantapp.data.database.dao.UserDao
import com.example.travelassistantapp.data.database.entity.UserEntity
import com.example.travelassistantapp.data.repository.IAuthRepository
import com.example.travelassistantapp.service.auth.PasswordHasher
import com.example.travelassistantapp.service.auth.SessionManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.withContext

class RoomAuthRepository(
    private val userDao: UserDao,
    private val session: SessionManager
) : IAuthRepository {

    @OptIn(ExperimentalCoroutinesApi::class)
    override val currentUser: Flow<UserEntity?> =
        session.currentUserId.flatMapLatest { id ->
            if (id == null) flowOf(null) else userDao.observeUserById(id)
        }

    override fun isLoggedIn(): Boolean = session.isLoggedIn

    override suspend fun register(username: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val name = username.trim()
            validateUsername(name)?.let { return@withContext failure(it) }
            validatePassword(password)?.let { return@withContext failure(it) }

            if (userDao.getUserByUsername(name) != null) {
                return@withContext failure("Username is already taken")
            }

            val salt = PasswordHasher.newSalt()
            try {
                val id = userDao.insertUser(
                    UserEntity(
                        username = name,
                        passwordHash = PasswordHasher.hash(password, salt),
                        salt = salt
                    )
                )
                session.login(id)
                Result.success(Unit)
            } catch (_: SQLiteConstraintException) {
                failure("Username is already taken")
            }
        }

    override suspend fun login(username: String, password: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val user = userDao.getUserByUsername(username.trim())
            if (user == null || !PasswordHasher.verify(password, user.salt, user.passwordHash)) {
                // Same message for both cases so usernames can't be probed
                return@withContext failure("Wrong username or password")
            }
            session.login(user.id)
            Result.success(Unit)
        }

    override suspend fun changeUsername(newUsername: String, currentPassword: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val user = currentUserOrNull() ?: return@withContext failure("Not logged in")
            if (!PasswordHasher.verify(currentPassword, user.salt, user.passwordHash)) {
                return@withContext failure("Current password is incorrect")
            }

            val name = newUsername.trim()
            validateUsername(name)?.let { return@withContext failure(it) }

            val existing = userDao.getUserByUsername(name)
            if (existing != null && existing.id != user.id) {
                return@withContext failure("Username is already taken")
            }

            try {
                userDao.updateUsername(user.id, name)
                Result.success(Unit)
            } catch (_: SQLiteConstraintException) {
                failure("Username is already taken")
            }
        }

    override suspend fun changePassword(currentPassword: String, newPassword: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            val user = currentUserOrNull() ?: return@withContext failure("Not logged in")
            if (!PasswordHasher.verify(currentPassword, user.salt, user.passwordHash)) {
                return@withContext failure("Current password is incorrect")
            }
            validatePassword(newPassword)?.let { return@withContext failure(it) }

            val salt = PasswordHasher.newSalt()
            userDao.updatePassword(user.id, PasswordHasher.hash(newPassword, salt), salt)
            Result.success(Unit)
        }

    override fun logout() = session.logout()

    private suspend fun currentUserOrNull(): UserEntity? =
        session.currentUserId.value?.let { userDao.getUserById(it) }

    private fun failure(message: String): Result<Unit> =
        Result.failure(IllegalArgumentException(message))

    companion object {
        private val USERNAME_REGEX = Regex("^[A-Za-z0-9_.]+$")

        fun validateUsername(name: String): String? = when {
            name.length < 3 -> "Username must be at least 3 characters"
            name.length > 20 -> "Username must be at most 20 characters"
            !USERNAME_REGEX.matches(name) -> "Username can only contain letters, numbers, _ and ."
            else -> null
        }

        fun validatePassword(password: String): String? = when {
            password.length < 6 -> "Password must be at least 6 characters"
            password.isBlank() -> "Password can't be blank"
            else -> null
        }
    }
}
