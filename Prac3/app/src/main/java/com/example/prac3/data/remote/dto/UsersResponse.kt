package com.example.prac3.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UsersResponse(
    val users: List<UserDto>,
    val total: Int,
    val skip: Int,
    val limit: Int
)
