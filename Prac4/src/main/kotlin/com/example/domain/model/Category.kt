package com.example.domain.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
enum class Category {
    @SerialName("chemistry")
    CHEMISTRY,

    @SerialName("physics")
    PHYSICS,

    @SerialName("medicine")
    MEDICINE,

    @SerialName("literature")
    LITERATURE,

    @SerialName("peace")
    PEACE,

    @SerialName("economics")
    ECONOMICS,

    OTHER
}
