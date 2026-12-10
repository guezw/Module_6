package com.example.prac3.domain.repository

import com.example.prac3.domain.model.User

interface AuthRepository {

    suspend fun login(username: String, password: String): Result<Pair<String, User>>

    suspend fun getUsers(token: String): Result<List<User>>

    suspend fun getUserDetail(token: String, userId: Int): Result<User>

    suspend fun saveToken(token: String)

    suspend fun saveUserId(userId: String)

    suspend fun getToken(): String?

    suspend fun clearToken()
}
