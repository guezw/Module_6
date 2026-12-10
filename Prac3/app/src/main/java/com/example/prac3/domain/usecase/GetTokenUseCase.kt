package com.example.prac3.domain.usecase

import com.example.prac3.domain.repository.AuthRepository

class GetTokenUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(): String? {
        return repository.getToken()
    }
}
