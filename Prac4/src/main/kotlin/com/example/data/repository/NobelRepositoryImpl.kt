package com.example.data.repository

import com.example.data.datasource.PostgresNobelDataSource
import com.example.data.datasource.RemoteNobelDataSource
import com.example.domain.model.Category
import com.example.domain.model.Laureate
import com.example.domain.model.NobelPrize
import com.example.domain.repository.NobelRepository

class NobelRepositoryImpl(
    private val postgresDataSource: PostgresNobelDataSource = PostgresNobelDataSource(),
    private val remoteDataSource: RemoteNobelDataSource = RemoteNobelDataSource()
) : NobelRepository {

    override suspend fun getAllPrizes(limit: Int, offset: Int): List<NobelPrize> {
        val count = postgresDataSource.prizesCount()
        println("→ getAllPrizes: DB has $count prizes, offset=$offset, limit=$limit")

        // Если база пуста и это первый запрос - загружаем все данные из API
        if (count == 0 && offset == 0) {
            println("→ Database empty, fetching all from Nobel API...")
            populateFromApi()
        }

        val prizes = postgresDataSource.getAllPrizes()
        println("→ Returning ${prizes.size} prizes from DB")

        return prizes
            .drop(offset)
            .take(limit)
            .map { entity ->
                val laureates = postgresDataSource.getLaureatesByPrizeId(entity.id)
                NobelPrize(
                    id = entity.id,
                    year = entity.awardYear,
                    category = try {
                        Category.valueOf(entity.category.uppercase())
                    } catch (e: IllegalArgumentException) {
                        Category.OTHER
                    },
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

    override suspend fun getPrize(year: String, category: String): NobelPrize? {
        var entity = postgresDataSource.getPrizeByYearAndCategory(year, category)

        if (entity == null) {
            println("→ Prize not in cache, fetching from API: $year/$category")
            val categoryCode = toApiCategoryCode(category)
            val prize = remoteDataSource.getPrize(categoryCode, year.toIntOrNull() ?: 0)

            if (prize != null) {
                postgresDataSource.savePrize(prize)
                entity = postgresDataSource.getPrizeByYearAndCategory(year, category)
            }
        }

        if (entity == null) return null

        val laureates = postgresDataSource.getLaureatesByPrizeId(entity.id)

        return NobelPrize(
            id = entity.id,
            year = entity.awardYear,
            category = try {
                Category.valueOf(entity.category.uppercase())
            } catch (e: IllegalArgumentException) {
                Category.OTHER
            },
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

    override suspend fun getLaureates(year: String, category: String): List<Laureate> {
        val prize = getPrize(year, category) ?: return emptyList()
        return prize.laureates
    }

    override suspend fun getPrizeById(id: String): NobelPrize? {
        val entity = postgresDataSource.getPrizeById(id) ?: return null
        val laureates = postgresDataSource.getLaureatesByPrizeId(entity.id)

        return NobelPrize(
            id = entity.id,
            year = entity.awardYear,
            category = try {
                Category.valueOf(entity.category.uppercase())
            } catch (e: IllegalArgumentException) {
                Category.OTHER
            },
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

    private suspend fun populateFromApi() {
        println("→ Starting population from API...")
        val apiPrizes = remoteDataSource.getAllPrizes()
        println("→ Fetched ${apiPrizes.size} prizes from Nobel API")

        var saved = 0
        var failed = 0

        apiPrizes.forEach { prize ->
            try {
                postgresDataSource.savePrize(prize)
                saved++
            } catch (e: Exception) {
                println("✗ Failed to save prize ${prize.id}: ${e.message}")
                e.printStackTrace()
                failed++
            }
        }

        println("✓ Cached: $saved, Failed: $failed, Total: ${apiPrizes.size}")
    }

    private fun toApiCategoryCode(category: String): String {
        return when (category.lowercase()) {
            "chemistry" -> "che"
            "physics" -> "phy"
            "medicine" -> "med"
            "literature" -> "lit"
            "peace" -> "pea"
            "economics" -> "eco"
            else -> category.lowercase()
        }
    }
}
