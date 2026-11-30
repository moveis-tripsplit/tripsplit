package com.imd.tripsplit.domain.repository

import com.imd.tripsplit.domain.model.User
import kotlinx.coroutines.flow.StateFlow

/**
 * Contrato de acesso aos usuários e à sessão atual.
 * A implementação fica na camada de dados.
 */
interface UserRepository {
    val currentUser: StateFlow<User?>

    fun register(
        name: String,
        email: String,
        password: String,
        birthDate: String?,
    ): Result<User>

    fun login(
        email: String,
        password: String,
    ): Result<User>

    fun logout()

    fun isLoggedIn(): Boolean
}
