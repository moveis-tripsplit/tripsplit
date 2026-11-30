package com.imd.tripsplit.data.repository

import com.imd.tripsplit.data.local.LocalDataManager
import com.imd.tripsplit.domain.model.User
import com.imd.tripsplit.domain.repository.UserRepository
import kotlinx.coroutines.flow.StateFlow

class UserRepositoryImpl : UserRepository {
    override val currentUser: StateFlow<User?> = LocalDataManager.currentUser

    override fun register(
        name: String,
        email: String,
        password: String,
        birthDate: String?,
    ): Result<User> {
        val user =
            User(
                id = "user-${kotlin.random.Random.nextInt(1000, 99999)}",
                name = name.trim(),
                email = email.trim(),
                password = password,
                birthDate = birthDate,
            )
        return LocalDataManager.registerUser(user)
    }

    override fun login(
        email: String,
        password: String
    ): Result<User> {
        return LocalDataManager.login(email = email, password = password)
    }

    override fun logout() {
        LocalDataManager.logout()
    }

    override fun isLoggedIn(): Boolean = currentUser.value != null
}
