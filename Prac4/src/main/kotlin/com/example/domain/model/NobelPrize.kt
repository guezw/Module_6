package com.example.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class NobelPrize(
    @SerialName("id")
    val id: String = UUID.randomUUID().toString(),

    @SerialName("year")
    val year: String,

    @SerialName("category")
    val category: Category,

    @SerialName("laureates")
    val laureates: List<Laureate>
)
