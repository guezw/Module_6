package com.example.data.entity

data class PrizeEntity(
    val id: String,
    val awardYear: String,
    val category: String,
    val fullName: String?,
    val motivation: String?,
    val detailLink: String?
)
