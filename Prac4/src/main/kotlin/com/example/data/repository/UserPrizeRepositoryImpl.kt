package com.example.data.repository

import com.example.data.datasource.PostgresNobelDataSource
import com.example.data.datasource.PostgresUserPrizeDataSource
import com.example.domain.model.Category
import com.example.domain.model.Laureate
import com.example.domain.model.NobelPrize
import com.example.domain.repository.UserPrizeRepository

class UserPrizeRepositoryImpl(
    private val userPrizeDataSource: PostgresUserPrizeDataSource = PostgresUserPrizeDataSource(),
    private val nobelDataSource: PostgresNobelDataSource = PostgresNobelDataSource()
) : UserPrizeRepository {

    override suspend fun getUserPrizes(userId: String): List<NobelPrize> {
        val prizeIds = userPrizeDataSource.getUserPrizes(userId)
        return prizeIds.mapNotNull { prizeId ->
            prizeId.toNobelPrize()
        }
    }

    override suspend fun addUserPrize(userId: String, prizeId: String): Boolean {
        return userPrizeDataSource.addUserPrize(userId, prizeId)
    }

    override suspend fun removeUserPrize(userId: String, prizeId: String): Boolean {
        return userPrizeDataSource.removeUserPrize(userId, prizeId)
    }

    override suspend fun isUserPrize(userId: String, prizeId: String): Boolean {
        return userPrizeDataSource.isUserPrize(userId, prizeId)
    }

    private suspend fun String.toNobelPrize(): NobelPrize? {
        val entity = nobelDataSource.getPrizeById(this) ?: return null
        val laureates = nobelDataSource.getLaureatesByPrizeId(entity.id)

        return NobelPrize(
            id = entity.id,
            year = entity.awardYear,
            category = Category.valueOf(entity.category.uppercase()),
            laureates = laureates.map { l ->
                Laureate(
                    id = l.id,
                    name = l.fullName,
                    motivation = l.motivation,
                    share = l.portion?.toIntOrNull()
                )
            }
        )
    }
}
