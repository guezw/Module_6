package com.example.prac3.domain.usecase

import com.example.prac3.domain.model.User
import com.example.prac3.domain.repository.AuthRepository

class GetUsersUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(token: String): Result<List<User>> {
        return repository.getUsers(token)
    }
}
