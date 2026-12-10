package com.example.data.datasource

import com.example.core.database.Database
import com.example.data.entity.UserPrizeEntity
import java.sql.Timestamp
import java.time.Instant

class PostgresUserPrizeDataSource {

    suspend fun getUserPrizes(userId: String): List<String> {
        val prizeIds = mutableListOf<String>()
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "SELECT prize_id FROM user_prizes WHERE user_id = ? ORDER BY added_at DESC"
            )
            stmt.use {
                it.setString(1, userId)
                val rs = it.executeQuery()
                rs.use { result ->
                    while (result.next()) {
                        prizeIds.add(result.getString("prize_id"))
                    }
                }
            }
        }
        return prizeIds
    }

    suspend fun addUserPrize(userId: String, prizeId: String): Boolean {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "INSERT INTO user_prizes (user_id, prize_id, added_at) VALUES (?, ?, ?) ON CONFLICT DO NOTHING"
            )
            stmt.use {
                it.setString(1, userId)
                it.setString(2, prizeId)
                it.setTimestamp(3, Timestamp.from(Instant.now()))
                val rows = it.executeUpdate()
                return rows > 0
            }
        }
    }

    suspend fun removeUserPrize(userId: String, prizeId: String): Boolean {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "DELETE FROM user_prizes WHERE user_id = ? AND prize_id = ?"
            )
            stmt.use {
                it.setString(1, userId)
                it.setString(2, prizeId)
                val rows = it.executeUpdate()
                return rows > 0
            }
        }
    }

    suspend fun isUserPrize(userId: String, prizeId: String): Boolean {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "SELECT 1 FROM user_prizes WHERE user_id = ? AND prize_id = ?"
            )
            stmt.use {
                it.setString(1, userId)
                it.setString(2, prizeId)
                val rs = it.executeQuery()
                rs.use { result ->
                    return result.next()
                }
            }
        }
    }
}
