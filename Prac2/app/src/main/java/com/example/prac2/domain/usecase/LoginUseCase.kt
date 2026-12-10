package com.example.prac2.domain.usecase

import com.example.prac2.data.repository.AuthRepository
import com.example.prac2.domain.model.UserProfile

class LoginUseCase(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(username: String, password: String): Result<UserProfile> {
        return authRepository.login(username, password)
    }
}
