package com.imd.tripsplit.presentation.screens.login.cadastro

import androidx.lifecycle.ViewModel
import com.imd.tripsplit.domain.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.datetime.LocalDate

class RegisterViewModel(
    private val repository: UserRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegisterUiState())
    val uiState: StateFlow<RegisterUiState> = _uiState.asStateFlow()

    fun onNameChange(name: String) {
        _uiState.update { it.copy(nome = name, errorMessage = null) }
    }

    fun onBirthDateChange(
        date: LocalDate?,
        input: String,
    ) {
        _uiState.update { it.copy(birthDate = date, birthDateInput = input, errorMessage = null) }
    }

    fun onEmailChange(email: String) {
        _uiState.update { it.copy(email = email, errorMessage = null) }
    }

    fun onPasswordChange(password: String) {
        _uiState.update { it.copy(password = password, errorMessage = null) }
    }

    fun onConfirmPasswordChange(confirmPassword: String) {
        _uiState.update { it.copy(confirmPassword = confirmPassword, errorMessage = null) }
    }

    fun onTogglePasswordVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun onToggleConfirmPasswordVisibility() {
        _uiState.update { it.copy(isConfirmPasswordVisible = !it.isConfirmPasswordVisible) }
    }

    fun register(onSuccess: () -> Unit) {
        val state = _uiState.value
        if (state.password != state.confirmPassword) {
            _uiState.update { it.copy(errorMessage = "As senhas não coincidem.") }
            return
        }
        val result =
            repository.register(
                name = state.nome,
                email = state.email,
                password = state.password,
                birthDate = state.birthDate?.toString(),
            )
        if (result.isSuccess) {
            onSuccess()
        } else {
            _uiState.update {
                it.copy(errorMessage = result.exceptionOrNull()?.message ?: "Erro ao cadastrar usuário.")
            }
        }
    }
}
