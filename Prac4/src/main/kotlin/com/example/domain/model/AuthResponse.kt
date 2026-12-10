package com.example.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AuthResponse(
    @SerialName("token")
    val token: String,

    @SerialName("username")
    val username: String,

    @SerialName("role")
    val role: Role
)
