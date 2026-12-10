package com.example.prac3.domain.usecase

import com.example.prac3.domain.model.User
import com.example.prac3.domain.repository.AuthRepository

class LoginUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<Pair<String, User>> {
        return repository.login(username, password)
    }
}
