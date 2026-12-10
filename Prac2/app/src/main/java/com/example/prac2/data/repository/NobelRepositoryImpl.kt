package com.example.prac2.data.repository

import com.example.prac2.data.remote.api.Prac5Api
import com.example.prac2.data.remote.dto.toDomain
import com.example.prac2.domain.model.NobelPrize
import com.example.prac2.domain.repository.NobelRepository

class NobelRepositoryImpl(
    private val api: Prac5Api
) : NobelRepository {

    override suspend fun getPrizes(
        limit: Int,
        offset: Int
    ): Result<List<NobelPrize>> {
        return api.getPrizes(limit, offset).map { prizes ->
            prizes.map { it.toDomain() }
        }
    }

    override suspend fun getFavoritePrizes(): Result<List<NobelPrize>> {
        return api.getUserPrizes().map { prizes ->
            prizes.map { it.toDomain() }
        }
    }

    override suspend fun addPrizeToFavorites(prizeId: String): Result<Unit> {
        return api.addPrizeToFavorites(prizeId).map { }
    }

    override suspend fun removePrizeFromFavorites(prizeId: String): Result<Unit> {
        return api.removePrizeFromFavorites(prizeId).map { }
    }
}
