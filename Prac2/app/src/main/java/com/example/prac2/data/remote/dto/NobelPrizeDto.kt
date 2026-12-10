package com.example.prac2.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NobelPrizeResponse(
    @SerialName("nobelPrizes")
    val nobelPrizes: List<NobelPrizeDto>
)

@Serializable
data class NobelPrizeDto(
    @SerialName("awardYear")
    val awardYear: String,
    @SerialName("category")
    val category: CategoryDto,
    @SerialName("laureates")
    val laureates: List<LaureateDto>? = emptyList(),
    @SerialName("dateAwarded")
    val dateAwarded: String? = null
)

@Serializable
data class CategoryDto(
    @SerialName("en")
    val en: String
)

@Serializable
data class LaureateDto(
    @SerialName("id")
    val id: String,
    @SerialName("knownName")
    val knownName: LaureateNameDto? = null,
    @SerialName("fullName")
    val fullName: LaureateNameDto? = null,
    @SerialName("motivation")
    val motivation: LaureateMotivationDto? = null,
    @SerialName("birth")
    val birth: BirthDto? = null,
    @SerialName("death")
    val death: DeathDto? = null,
    @SerialName("links")
    val links: List<LinkDto>? = null
)

@Serializable
data class LaureateNameDto(
    @SerialName("en")
    val en: String? = null
)

@Serializable
data class LaureateMotivationDto(
    @SerialName("en")
    val en: String? = null
)

@Serializable
data class BirthDto(
    @SerialName("date")
    val date: String? = null,
    @SerialName("place")
    val place: PlaceDto? = null
)

@Serializable
data class DeathDto(
    @SerialName("date")
    val date: String? = null
)

@Serializable
data class PlaceDto(
    @SerialName("country")
    val country: CountryDto?,
    @SerialName("city")
    val city: CityDto?
)

@Serializable
data class CountryDto(
    @SerialName("en")
    val en: String? = null
)

@Serializable
data class CityDto(
    @SerialName("en")
    val en: String? = null
)

@Serializable
data class LinkDto(
    @SerialName("href")
    val href: String
)
