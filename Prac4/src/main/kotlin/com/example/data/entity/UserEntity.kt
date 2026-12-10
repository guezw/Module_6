package com.example.data.entity

data class UserEntity(
    val id: String,
    val username: String,
    val passwordHash: String,
    val role: String
)
