package com.example.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class UserProfile(
    val id: String,
    val username: String,
    val role: Role
)

fun User.toProfile(): UserProfile = UserProfile(
    id = id,
    username = username,
    role = role
)
