package com.example.domain.model

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
data class PrizeDetail(
    val id: String,
    val year: String,
    val category: String,
    val laureates: List<LaureateDetail>,
    val isFavorite: Boolean = false
)

@Serializable
data class LaureateDetail(
    val id: String,
    val name: String,
    val motivation: String? = null,
    val share: Int? = null
)

fun NobelPrize.toDetail(prizeId: String? = null, isFavorite: Boolean = false): PrizeDetail {
    return PrizeDetail(
        id = prizeId ?: id,
        year = year,
        category = category.name.lowercase().replaceFirstChar { c -> c.uppercase() },
        laureates = laureates.map {
            LaureateDetail(
                id = it.id,
                name = it.name,
                motivation = it.motivation,
                share = it.share
            )
        },
        isFavorite = isFavorite
    )
}
