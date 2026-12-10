package com.example.prac3.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class UserDetailResponse(
    val id: Int,
    val username: String,
    val email: String,
    val firstName: String,
    val lastName: String,
    val gender: String,
    val image: String,
    val phone: String? = null,
    val age: Int? = null
)
