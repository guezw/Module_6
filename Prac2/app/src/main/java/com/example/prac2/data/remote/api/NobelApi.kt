package com.example.prac2.data.remote.api

import com.example.prac2.data.remote.dto.NobelPrizeResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter

class NobelApi(
    private val client: HttpClient
) {
    companion object {
        private const val BASE_URL = "https://api.nobelprize.org/2.1"
        private const val NOBEL_PRIZES_ENDPOINT = "$BASE_URL/nobelPrizes"
    }

    suspend fun getNobelPrizes(
        year: Int? = null,
        category: String? = null,
        limit: Int = 25,
        offset: Int = 0
    ): Result<NobelPrizeResponse> {
        return try {
            val response: NobelPrizeResponse = client.get(NOBEL_PRIZES_ENDPOINT) {
                parameter("limit", limit)
                parameter("offset", offset)
                year?.let { parameter("nobelPrizeYear", it) }
                category?.let { parameter("nobelPrizeCategory", it) }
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

@kotlinx.serialization.Serializable
data class LaureateResponse(
    val laureate: LaureateData
)

@kotlinx.serialization.Serializable
data class LaureateData(
    val id: String,
    val knownName: NameData?,
    val fullName: NameData?,
    val motivation: MotivationData?,
    val birth: BirthData?,
    val death: DeathData?,
    val links: List<LinkData>?
)

@kotlinx.serialization.Serializable
data class NameData(
    val en: String? = null
)

@kotlinx.serialization.Serializable
data class MotivationData(
    val en: String? = null
)

@kotlinx.serialization.Serializable
data class BirthData(
    val date: String? = null,
    val place: PlaceData? = null
)

@kotlinx.serialization.Serializable
data class DeathData(
    val date: String? = null
)

@kotlinx.serialization.Serializable
data class PlaceData(
    val country: CountryData?,
    val city: CityData?
)

@kotlinx.serialization.Serializable
data class CountryData(
    val en: String? = null
)

@kotlinx.serialization.Serializable
data class CityData(
    val en: String? = null
)

@kotlinx.serialization.Serializable
data class LinkData(
    val href: String
)
