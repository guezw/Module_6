package com.example.data.datasource

import com.example.core.database.Database
import com.example.core.security.PasswordHasher
import com.example.data.entity.UserEntity
import com.example.domain.model.Role
import com.example.domain.model.User
import java.util.UUID

class PostgresUserDataSource {

    suspend fun findByUsername(username: String): UserEntity? {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "SELECT id, username, password_hash, role FROM users WHERE username = ?"
            )
            stmt.use {
                it.setString(1, username)
                val rs = it.executeQuery()
                rs.use { result ->
                    if (result.next()) {
                        return UserEntity(
                            id = result.getString("id"),
                            username = result.getString("username"),
                            passwordHash = result.getString("password_hash"),
                            role = result.getString("role")
                        )
                    }
                }
            }
        }
        return null
    }

    suspend fun findById(id: String): UserEntity? {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "SELECT id, username, password_hash, role FROM users WHERE id = ?"
            )
            stmt.use {
                it.setString(1, id)
                val rs = it.executeQuery()
                rs.use { result ->
                    if (result.next()) {
                        return UserEntity(
                            id = result.getString("id"),
                            username = result.getString("username"),
                            passwordHash = result.getString("password_hash"),
                            role = result.getString("role")
                        )
                    }
                }
            }
        }
        return null
    }

    suspend fun createDefaultUser() {
        val existing = findByUsername("user")
        if (existing != null) {
            println("Default user already exists: username=${existing.username}")
            return
        }

        val passwordHash = PasswordHasher.hash("password")
        println("Generated hash for 'password': $passwordHash")

        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "INSERT INTO users (id, username, password_hash, role) VALUES (?, ?, ?, ?)"
            )
            stmt.use {
                val userId = UUID.randomUUID().toString()
                it.setString(1, userId)
                it.setString(2, "user")
                it.setString(3, passwordHash)
                it.setString(4, Role.USER.name)
                it.executeUpdate()
                println("Created default user: id=$userId, username=user, password=password")
            }
        }
    }
}
