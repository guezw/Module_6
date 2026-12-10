package com.example.prac2.data.di

import com.example.prac2.data.remote.api.NobelApi
import com.example.prac2.data.remote.api.Prac5Api
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

object NetworkModule {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun provideHttpClient(tokenProvider: () -> String? = { null }): HttpClient {
        return HttpClient(OkHttp) {
            engine {
                preconfigured = OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()
            }

            install(ContentNegotiation) {
                json(json)
            }

            defaultRequest {
                contentType(ContentType.Application.Json)
                val token = tokenProvider()
                if (token != null) {
                    headers.append("Authorization", "Bearer $token")
                }
            }

            install(Logging) {
                level = LogLevel.BODY
            }
        }
    }

    fun provideNobelApi(client: HttpClient): NobelApi {
        return NobelApi(client)
    }

    fun providePrac5Api(client: HttpClient): Prac5Api {
        return Prac5Api(client)
    }
}
