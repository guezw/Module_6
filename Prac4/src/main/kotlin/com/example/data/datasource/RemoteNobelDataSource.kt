package com.example.data.datasource

import com.example.data.api.LaureateDto
import com.example.data.api.NobelApi
import com.example.data.api.NobelPrizeDto
import com.example.domain.model.Category
import com.example.domain.model.Laureate
import com.example.domain.model.NobelPrize
import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.logging.LogLevel
import io.ktor.client.plugins.logging.Logging
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import java.util.concurrent.TimeUnit

object NetworkModule {

    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
    }

    fun provideHttpClient(): HttpClient {
        return HttpClient(OkHttp) {
            engine {
                preconfigured = okhttp3.OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()
            }

            install(ContentNegotiation) {
                json(json)
            }

            install(Logging) {
                level = LogLevel.INFO
            }
        }
    }

    fun provideNobelApi(client: HttpClient): NobelApi {
        return NobelApi(client)
    }
}

class RemoteNobelDataSource(
    private val api: NobelApi = NetworkModule.provideNobelApi(NetworkModule.provideHttpClient())
) {

    suspend fun getPrizes(limit: Int = 25, offset: Int = 0): List<NobelPrize> {
        println("→ Fetching from API: limit=$limit, offset=$offset")

        val response = api.getNobelPrizes(limit = limit, offset = offset)
        return response.getOrNull()?.nobelPrizes?.map { it.toDomain() } ?: emptyList()
    }

    suspend fun getPrize(categoryCode: String, year: Int): NobelPrize? {
        println("→ Fetching from API: /nobelPrize/$categoryCode/$year")

        val response = api.getNobelPrize(category = categoryCode, year = year)
        return response.getOrNull()?.nobelPrizes?.firstOrNull()?.toDomain()
    }

    suspend fun getAllPrizes(): List<NobelPrize> {
        val allPrizes = mutableListOf<NobelPrize>()
        var offset = 0
        val limit = 100

        do {
            val batch = api.getNobelPrizes(limit = limit, offset = offset)
                .getOrNull()
                ?.nobelPrizes
                ?.map { it.toDomain() }
                ?: emptyList()

            allPrizes.addAll(batch)
            println("→ Fetched batch: ${batch.size} prizes (offset: $offset)")
            offset += limit
        } while (batch.size == limit)

        println("✓ Total prizes fetched from API: ${allPrizes.size}")
        return allPrizes
    }

    private fun NobelPrizeDto.toDomain(): NobelPrize {
        val categoryName = categoryFromApi(category.en)
        val categoryCode = toApiCategoryCode(category.en)

        return NobelPrize(
            id = "${awardYear}-$categoryCode",
            year = awardYear,
            category = categoryName,
            laureates = laureates?.map { it.toDomain() } ?: emptyList()
        )
    }

    private fun categoryFromApi(apiCategory: String): Category {
        return when (apiCategory.lowercase()) {
            "chemistry" -> Category.CHEMISTRY
            "physics" -> Category.PHYSICS
            "medicine", "physiology or medicine" -> Category.MEDICINE
            "literature" -> Category.LITERATURE
            "peace" -> Category.PEACE
            "economics", "economic sciences" -> Category.ECONOMICS
            else -> Category.OTHER
        }
    }

    private fun toApiCategoryCode(apiCategory: String): String {
        return when (apiCategory.lowercase()) {
            "chemistry" -> "che"
            "physics" -> "phy"
            "medicine", "physiology or medicine" -> "med"
            "literature" -> "lit"
            "peace" -> "pea"
            "economics", "economic sciences" -> "eco"
            else -> apiCategory.lowercase().take(3)
        }
    }

    private fun LaureateDto.toDomain(): Laureate {
        val name = fullName?.en ?: knownName?.en ?: "Unknown"
        println("  → Laureate: id=$id, name=$name")
        return Laureate(
            id = id,
            name = name,
            motivation = motivation?.en,
            share = portion?.toIntOrNull()
        )
    }
}
