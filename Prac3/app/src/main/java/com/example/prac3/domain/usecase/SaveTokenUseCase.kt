package com.example.prac3.domain.usecase

import com.example.prac3.domain.repository.AuthRepository

class SaveTokenUseCase(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(token: String) {
        repository.saveToken(token)
    }
}
