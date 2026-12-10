package com.example.data.datasource

import com.example.core.security.PasswordHasher
import com.example.domain.model.Role
import com.example.domain.model.User

object UserDataSource {
    private val defaultPassword = "password"
    private val defaultPasswordHash = PasswordHasher.hash(defaultPassword)

    fun getUsers(): List<User> = listOf(
        User(
            id = "1",
            username = "user",
            passwordHash = defaultPasswordHash,
            role = Role.USER
        )
    )
}
