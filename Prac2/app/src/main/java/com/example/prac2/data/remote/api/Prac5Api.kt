package com.example.prac2.data.remote.api

import com.example.prac2.data.remote.dto.*
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.delete
import io.ktor.client.request.setBody

class Prac5Api(
    private val client: HttpClient
) {
    companion object {
        private const val BASE_URL = "http://10.0.2.2:8080"
        private const val AUTH_ENDPOINT = "$BASE_URL/auth/login"
        private const val PRIZES_ENDPOINT = "$BASE_URL/prizes"
        private const val USER_PROFILE_ENDPOINT = "$BASE_URL/users/me"
        private const val USER_PRIZES_ENDPOINT = "$BASE_URL/users/me/prizes"
    }

    suspend fun login(username: String, password: String): Result<AuthResponse> {
        return try {
            val response: AuthResponse = client.post(AUTH_ENDPOINT) {
                setBody(LoginRequest(username, password))
            }.body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPrizes(
        limit: Int = 25,
        offset: Int = 0
    ): Result<List<PrizeDetail>> {
        return try {
            val response: List<PrizeDetail> = client.get(PRIZES_ENDPOINT) {
                parameter("limit", limit)
                parameter("offset", offset)
            }.body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserProfile(): Result<UserProfileDto> {
        return try {
            val response: UserProfileDto = client.get(USER_PROFILE_ENDPOINT).body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getUserPrizes(): Result<List<PrizeDetail>> {
        return try {
            val response: List<PrizeDetail> = client.get(USER_PRIZES_ENDPOINT).body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun addPrizeToFavorites(prizeId: String): Result<MapDto> {
        return try {
            val response: MapDto = client.post("$USER_PRIZES_ENDPOINT/$prizeId").body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun removePrizeFromFavorites(prizeId: String): Result<MapDto> {
        return try {
            val response: MapDto = client.delete("$USER_PRIZES_ENDPOINT/$prizeId").body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
