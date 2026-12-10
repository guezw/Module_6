package com.example.prac2.data.remote.dto

import com.example.prac2.domain.model.NobelCategory
import com.example.prac2.domain.model.NobelPrize
import com.example.prac2.domain.model.Laureate
import com.example.prac2.domain.model.UserProfile
import com.example.prac2.domain.model.UserRole

fun UserProfileDto.toDomain(): UserProfile {
    return UserProfile(
        id = id,
        username = username,
        role = when (role) {
            "USER" -> UserRole.USER
            else -> UserRole.USER
        }
    )
}

fun PrizeDetail.toDomain(): NobelPrize {
    return NobelPrize(
        id = id,
        year = year,
        category = NobelCategory.fromString(category),
        laureates = laureates.map { it.toDomain() },
        isFavorite = isFavorite ?: false
    )
}

fun LaureateDetail.toDomain(): Laureate {
    return Laureate(
        id = id,
        name = name,
        motivation = motivation,
        share = share
    )
}
