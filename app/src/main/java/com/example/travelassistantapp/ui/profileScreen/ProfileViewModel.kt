package com.example.travelassistantapp.ui.profileScreen

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelassistantapp.data.database.entity.UserEntity
import com.example.travelassistantapp.data.repository.IAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileState(
    val isSaving: Boolean = false,
    val dialogError: String? = null,
    /** Set when a change succeeded; the open dialog closes and a message is shown. */
    val successMessage: String? = null
)

class ProfileViewModel(
    private val authRepository: IAuthRepository
) : ViewModel() {

    val currentUser: StateFlow<UserEntity?> =
        authRepository.currentUser.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            null
        )

    private val _state = MutableStateFlow(ProfileState())
    val state = _state.asStateFlow()

    fun changeUsername(newUsername: String, currentPassword: String) =
        submit("Username updated") { authRepository.changeUsername(newUsername, currentPassword) }

    fun changePassword(currentPassword: String, newPassword: String, confirmPassword: String) {
        if (newPassword != confirmPassword) {
            _state.update { it.copy(dialogError = "New passwords don't match") }
            return
        }
        submit("Password updated") { authRepository.changePassword(currentPassword, newPassword) }
    }

    fun clearDialogError() = _state.update { it.copy(dialogError = null) }

    fun consumeSuccess() = _state.update { it.copy(successMessage = null) }

    fun logout() {
        _state.value = ProfileState()
        authRepository.logout()
    }

    private fun submit(successText: String, action: suspend () -> Result<Unit>) {
        if (_state.value.isSaving) return
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true, dialogError = null) }
            action()
                .onSuccess {
                    _state.update { it.copy(isSaving = false, successMessage = successText) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(isSaving = false, dialogError = error.message ?: "Something went wrong")
                    }
                }
        }
    }
}
