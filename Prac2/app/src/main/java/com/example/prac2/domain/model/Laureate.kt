package com.example.prac2.domain.model

enum class NobelCategory(val displayName: String) {
    PHYSICS("Физика"),
    CHEMISTRY("Химия"),
    MEDICINE("Медицина"),
    LITERATURE("Литература"),
    PEACE("Мир"),
    ECONOMICS("Экономика");

    companion object {
        fun fromString(value: String?): NobelCategory {
            return entries.find {
                it.name.equals(value, ignoreCase = true)
            } ?: PHYSICS
        }
    }
}

data class NobelPrize(
    val id: String,
    val year: String,
    val category: NobelCategory,
    val laureates: List<Laureate>,
    val isFavorite: Boolean = false
)

data class Laureate(
    val id: String,
    val name: String,
    val motivation: String?,
    val share: Int?
)

data class UserProfile(
    val id: String,
    val username: String,
    val role: UserRole
)

enum class UserRole {
    USER
}
