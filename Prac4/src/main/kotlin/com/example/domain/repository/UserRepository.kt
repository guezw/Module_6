package com.example.domain.repository

import com.example.domain.model.User

interface UserRepository {
    suspend fun findByUsername(username: String): User?
    suspend fun findById(id: String): User?
    suspend fun verifyPassword(username: String, plainPassword: String): Boolean
}
