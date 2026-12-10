package com.example.prac2.domain.repository

import com.example.prac2.domain.model.NobelPrize

interface NobelRepository {
    suspend fun getPrizes(
        limit: Int = 25,
        offset: Int = 0
    ): Result<List<NobelPrize>>

    suspend fun getFavoritePrizes(): Result<List<NobelPrize>>

    suspend fun addPrizeToFavorites(prizeId: String): Result<Unit>

    suspend fun removePrizeFromFavorites(prizeId: String): Result<Unit>
}
