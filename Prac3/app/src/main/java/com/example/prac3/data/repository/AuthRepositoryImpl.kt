package com.example.prac3.data.repository

import com.example.prac3.data.local.DataStoreManager
import com.example.prac3.data.remote.KtorApi
import com.example.prac3.data.remote.dto.UserDto
import com.example.prac3.domain.model.User
import com.example.prac3.domain.repository.AuthRepository
import kotlinx.coroutines.flow.first

class AuthRepositoryImpl(
    private val api: KtorApi,
    private val dataStore: DataStoreManager
) : AuthRepository {

    override suspend fun login(username: String, password: String): Result<Pair<String, User>> {
        return try {
            val response = api.login(username, password)
            val user = User(
                id = response.id,
                username = response.username,
                email = response.email,
                firstName = response.firstName,
                lastName = response.lastName,
                gender = response.gender,
                image = response.image
            )
            Result.success(response.accessToken to user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUsers(token: String): Result<List<User>> {
        return try {
            val response = api.getUsers(token)
            val users = response.users.map { it.toDomain() }
            Result.success(users)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getUserDetail(token: String, userId: Int): Result<User> {
        return try {
            val response = api.getUserDetail(token, userId)
            val user = User(
                id = response.id,
                username = response.username,
                email = response.email,
                firstName = response.firstName,
                lastName = response.lastName,
                gender = response.gender,
                image = response.image,
                phone = response.phone,
                age = response.age
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun saveToken(token: String) {
        dataStore.saveToken(token)
    }

    override suspend fun saveUserId(userId: String) {
        dataStore.saveUserId(userId)
    }

    override suspend fun getToken(): String? {
        return dataStore.token.first()
    }

    override suspend fun clearToken() {
        dataStore.clearToken()
    }

    private fun UserDto.toDomain(): User {
        return User(
            id = id,
            username = username,
            email = email,
            firstName = firstName,
            lastName = lastName,
            gender = gender,
            image = image
        )
    }
}
