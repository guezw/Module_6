package com.example.data.entity

import java.time.Instant

data class UserPrizeEntity(
    val userId: String,
    val prizeId: String,
    val addedAt: Instant
)
