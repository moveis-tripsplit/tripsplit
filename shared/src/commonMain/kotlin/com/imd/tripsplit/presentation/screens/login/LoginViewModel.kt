package com.imd.tripsplit.presentation.screens.login

import androidx.lifecycle.ViewModel
import com.imd.tripsplit.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel(
    private val repository: UserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onRememberMeChange(rememberMe: Boolean) {
        _uiState.update { it.copy(rememberMe = rememberMe) }
    }

    fun login(onSuccess: () -> Unit) {
        val state = _uiState.value
        val result = repository.login(state.email, state.password)
        if (result.isSuccess) {
            onSuccess()
        } else {
            _uiState.update {
                it.copy(errorMessage = result.exceptionOrNull()?.message ?: "Erro ao realizar login.")
            }
        }
    }
}
