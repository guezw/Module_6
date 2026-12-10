package com.example.domain.repository

import com.example.domain.model.NobelPrize

interface NobelRepository {
    suspend fun getAllPrizes(limit: Int = 25, offset: Int = 0): List<NobelPrize>
    suspend fun getPrize(year: String, category: String): NobelPrize?
    suspend fun getLaureates(year: String, category: String): List<com.example.domain.model.Laureate>
    suspend fun getPrizeById(id: String): NobelPrize?
}
