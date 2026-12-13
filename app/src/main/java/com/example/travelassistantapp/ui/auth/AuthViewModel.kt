package com.example.travelassistantapp.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.travelassistantapp.data.repository.IAuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthFormState(
    val username: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isAuthenticated: Boolean = false
)

class AuthViewModel(
    private val authRepository: IAuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AuthFormState())
    val state = _state.asStateFlow()

    fun isLoggedIn(): Boolean = authRepository.isLoggedIn()

    fun onUsernameChange(value: String) =
        _state.update { it.copy(username = value, errorMessage = null) }

    fun onPasswordChange(value: String) =
        _state.update { it.copy(password = value, errorMessage = null) }

    fun onConfirmPasswordChange(value: String) =
        _state.update { it.copy(confirmPassword = value, errorMessage = null) }

    fun resetForm() {
        _state.value = AuthFormState()
    }

    fun login() {
        val current = _state.value
        if (current.username.isBlank() || current.password.isEmpty()) {
            _state.update { it.copy(errorMessage = "Enter your username and password") }
            return
        }
        submit { authRepository.login(current.username, current.password) }
    }

    fun register() {
        val current = _state.value
        if (current.password != current.confirmPassword) {
            _state.update { it.copy(errorMessage = "Passwords don't match") }
            return
        }
        submit { authRepository.register(current.username, current.password) }
    }

    fun consumeAuthenticated() {
        _state.value = AuthFormState()
    }

    private fun submit(action: suspend () -> Result<Unit>) {
        if (_state.value.isLoading) return
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            action()
                .onSuccess {
                    _state.update { it.copy(isLoading = false, isAuthenticated = true) }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(isLoading = false, errorMessage = error.message ?: "Something went wrong")
                    }
                }
        }
    }
}
