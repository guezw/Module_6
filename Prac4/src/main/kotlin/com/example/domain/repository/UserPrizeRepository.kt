package com.example.domain.repository

import com.example.domain.model.NobelPrize

interface UserPrizeRepository {
    suspend fun getUserPrizes(userId: String): List<NobelPrize>
    suspend fun addUserPrize(userId: String, prizeId: String): Boolean
    suspend fun removeUserPrize(userId: String, prizeId: String): Boolean
    suspend fun isUserPrize(userId: String, prizeId: String): Boolean
}
