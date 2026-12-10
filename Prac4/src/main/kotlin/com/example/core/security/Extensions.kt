package com.example.core.security

import com.example.data.repository.UserRepositoryImpl
import io.ktor.server.application.*

suspend fun ApplicationCall.getUserId(): String? {
    val username = JwtTokenGenerator.getUsername(this) ?: return null
    val user = UserRepositoryImpl().findByUsername(username) ?: return null
    return user.id
}
