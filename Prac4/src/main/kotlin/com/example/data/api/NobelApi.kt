package com.example.data.api

import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.request.*
import kotlinx.serialization.Serializable

class NobelApi(
    private val client: HttpClient
) {
    companion object {
        private const val BASE_URL = "https://api.nobelprize.org/2.1"
        private const val NOBEL_PRIZE_ENDPOINT = "$BASE_URL/nobelPrize"
        private const val NOBEL_PRIZES_ENDPOINT = "$BASE_URL/nobelPrizes"
    }

    // Получить конкретную премию
    suspend fun getNobelPrize(
        category: String,
        year: Int
    ): Result<NobelPrizeResponse> {
        return try {
            val response: NobelPrizeResponse = client.get("$NOBEL_PRIZE_ENDPOINT/$category/$year").body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Получить все премии с пагинацией
    suspend fun getNobelPrizes(
        limit: Int = 25,
        offset: Int = 0
    ): Result<NobelPrizeResponse> {
        return try {
            val response: NobelPrizeResponse = client.get(NOBEL_PRIZES_ENDPOINT) {
                parameter("limit", limit)
                parameter("offset", offset)
            }.body()
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getLaureateById(id: String): Result<LaureateData> {
        return try {
            val response: LaureateResponse = client.get("$BASE_URL/laureate/$id").body()
            Result.success(response.laureate)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

@Serializable
data class NobelPrizeResponse(
    val nobelPrizes: List<NobelPrizeDto>
)

@Serializable
data class NobelPrizeDto(
    val awardYear: String,
    val category: CategoryDto,
    val laureates: List<LaureateDto>? = null,
    val links: List<LinkDto>? = null
)

@Serializable
data class CategoryDto(
    val en: String
)

@Serializable
data class LaureateDto(
    val id: String,
    val knownName: NameData? = null,
    val fullName: NameData? = null,
    val motivation: MotivationData? = null,
    val portion: String? = null
)

@Serializable
data class NameData(
    val en: String? = null
)

@Serializable
data class MotivationData(
    val en: String? = null
)

@Serializable
data class LinkDto(
    val rel: String,
    val href: String,
    val action: String? = null,
    val types: String? = null
)

@Serializable
data class LaureateResponse(
    val laureate: LaureateData
)

@Serializable
data class LaureateData(
    val id: String,
    val knownName: NameData?,
    val fullName: NameData?,
    val motivation: MotivationData?,
    val birth: BirthData?,
    val death: DeathData?,
    val links: List<LinkData>?
)

@Serializable
data class BirthData(
    val date: String? = null,
    val place: PlaceData? = null
)

@Serializable
data class DeathData(
    val date: String? = null
)

@Serializable
data class PlaceData(
    val country: CountryData?,
    val city: CityData?
)

@Serializable
data class CountryData(
    val en: String? = null
)

@Serializable
data class CityData(
    val en: String? = null
)

@Serializable
data class LinkData(
    val href: String
)
