package com.example.prac3.domain.usecase

import com.example.prac3.domain.model.User
import com.example.prac3.domain.repository.AuthRepository

class GetUserDetailUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(token: String, userId: Int): Result<User> {
        return repository.getUserDetail(token, userId)
    }
}
