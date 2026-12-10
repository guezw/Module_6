package com.example.prac3.data.remote

import com.example.prac3.data.remote.dto.AuthRequest
import com.example.prac3.data.remote.dto.LoginResponse
import com.example.prac3.data.remote.dto.UserDetailResponse
import com.example.prac3.data.remote.dto.UsersResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class KtorApi {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val client = HttpClient(Android) {
        install(ContentNegotiation) {
            json(json)
        }

        defaultRequest {
            url("https://dummyjson.com")
        }
    }

    fun getClientWithToken(token: String?): HttpClient {
        return HttpClient(Android) {
            install(ContentNegotiation) {
                json(json)
            }

            defaultRequest {
                url("https://dummyjson.com")
                if (token != null) {
                    headers.append("Authorization", "Bearer $token")
                }
            }
        }
    }

    suspend fun login(username: String, password: String): LoginResponse {
        return client.post("/auth/login") {
            contentType(ContentType.Application.Json)
            setBody(AuthRequest(username, password))
        }.body()
    }

    suspend fun getUsers(token: String): UsersResponse {
        return getClientWithToken(token).get("/users").body()
    }

    suspend fun getUserDetail(token: String, userId: Int): UserDetailResponse {
        return getClientWithToken(token).get("/users/$userId").body()
    }

    fun close() {
        client.close()
    }
}
