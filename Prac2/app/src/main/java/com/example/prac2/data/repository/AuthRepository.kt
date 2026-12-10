package com.example.prac2.data.repository

import com.example.prac2.data.local.TokenManager
import com.example.prac2.data.remote.api.Prac5Api
import com.example.prac2.data.remote.dto.toDomain
import com.example.prac2.domain.model.UserProfile
import com.example.prac2.domain.model.UserRole

class AuthRepository(
    private val api: Prac5Api,
    private val tokenManager: TokenManager
) {
    suspend fun login(username: String, password: String): Result<UserProfile> {
        return try {
            val response = api.login(username, password)
            response.onSuccess { authResponse ->
                tokenManager.saveToken(authResponse.token)
                tokenManager.saveUsername(authResponse.username)
            }
            response.map { authResponse ->
                UserProfile(
                    id = "", // ID будет получен при необходимости
                    username = authResponse.username,
                    role = when (authResponse.role) {
                        "USER" -> UserRole.USER
                        else -> UserRole.USER
                    }
                )
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun isLoggedIn(): Boolean {
        return tokenManager.isLoggedIn()
    }

    fun getToken(): String? {
        return tokenManager.getToken()
    }

    fun getUsername(): String? {
        return tokenManager.getUsername()
    }

    suspend fun logout() {
        tokenManager.clearAll()
    }

    suspend fun getUserProfile(): Result<UserProfile> {
        return try {
            api.getUserProfile().map { it.toDomain() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
