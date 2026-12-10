package com.example.data.repository

import com.example.core.security.PasswordHasher
import com.example.data.datasource.PostgresUserDataSource
import com.example.data.entity.UserEntity
import com.example.domain.model.Role
import com.example.domain.model.User
import com.example.domain.repository.UserRepository
import kotlinx.coroutines.runBlocking

class UserRepositoryImpl(
    private val dataSource: PostgresUserDataSource = PostgresUserDataSource()
) : UserRepository {

    init {
        runBlocking {
            runCatching {
                dataSource.createDefaultUser()
            }.onFailure {
                println("Failed to create default user: ${it.message}")
                it.printStackTrace()
            }
        }
    }

    override suspend fun findByUsername(username: String): User? {
        val entity = dataSource.findByUsername(username) ?: return null
        return entity.toDomain()
    }

    override suspend fun findById(id: String): User? {
        val entity = dataSource.findById(id) ?: return null
        return entity.toDomain()
    }

    override suspend fun verifyPassword(username: String, plainPassword: String): Boolean {
        val user = dataSource.findByUsername(username) ?: return false
        return PasswordHasher.verify(plainPassword, user.passwordHash)
    }
}

fun UserEntity.toDomain(): User {
    return User(
        id = id,
        username = username,
        passwordHash = passwordHash,
        role = Role.valueOf(role)
    )
}
