package com.example.prac2.domain.usecase

import com.example.prac2.domain.model.NobelPrize
import com.example.prac2.domain.repository.NobelRepository

class GetNobelPrizesUseCase(
    private val repository: NobelRepository
) {
    suspend operator fun invoke(
        limit: Int = 25,
        offset: Int = 0
    ): Result<List<NobelPrize>> {
        return repository.getPrizes(limit, offset)
    }
}

class GetFavoritePrizesUseCase(
    private val repository: NobelRepository
) {
    suspend operator fun invoke(): Result<List<NobelPrize>> {
        return repository.getFavoritePrizes()
    }
}

class ToggleFavoritePrizeUseCase(
    private val repository: NobelRepository
) {
    suspend operator fun invoke(prizeId: String, isFavorite: Boolean): Result<Unit> {
        return if (isFavorite) {
            repository.removePrizeFromFavorites(prizeId)
        } else {
            repository.addPrizeToFavorites(prizeId)
        }
    }
}
