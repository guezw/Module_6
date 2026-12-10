package com.example.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Laureate(
    @SerialName("id")
    val id: String,

    @SerialName("name")
    val name: String,

    @SerialName("motivation")
    val motivation: String? = null,

    @SerialName("share")
    val share: Int? = null
)
