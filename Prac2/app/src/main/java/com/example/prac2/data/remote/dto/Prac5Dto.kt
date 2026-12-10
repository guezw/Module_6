package com.example.prac2.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class LoginRequest(
    val username: String,
    val password: String
)

@Serializable
data class AuthResponse(
    val token: String,
    val username: String,
    val role: String
)

@Serializable
data class UserProfileDto(
    val id: String,
    val username: String,
    val role: String
)

@Serializable
data class PrizeDetail(
    val id: String,
    val year: String,
    val category: String,
    val laureates: List<LaureateDetail>,
    val isFavorite: Boolean? = null
)

@Serializable
data class LaureateDetail(
    val id: String,
    val name: String,
    val motivation: String?,
    val share: Int? = null
)

@Serializable
data class MapDto(
    val message: String? = null
)
