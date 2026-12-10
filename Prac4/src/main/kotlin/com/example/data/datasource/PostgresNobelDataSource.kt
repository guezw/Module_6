package com.example.data.datasource

import com.example.core.database.Database
import com.example.data.entity.LaureateEntity
import com.example.data.entity.PrizeEntity
import com.example.domain.model.Category
import com.example.domain.model.Laureate
import com.example.domain.model.NobelPrize
import java.util.*

class PostgresNobelDataSource {

    suspend fun getAllPrizes(): List<PrizeEntity> {
        val prizes = mutableListOf<PrizeEntity>()
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement("SELECT id, award_year, category, full_name, motivation, detail_link FROM prizes ORDER BY award_year DESC")
            stmt.use {
                val rs = it.executeQuery()
                rs.use { result ->
                    while (result.next()) {
                        prizes.add(
                            PrizeEntity(
                                id = result.getString("id"),
                                awardYear = result.getString("award_year"),
                                category = result.getString("category"),
                                fullName = result.getString("full_name"),
                                motivation = result.getString("motivation"),
                                detailLink = result.getString("detail_link")
                            )
                        )
                    }
                }
            }
        }
        return prizes
    }

    suspend fun getPrizeById(id: String): PrizeEntity? {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "SELECT id, award_year, category, full_name, motivation, detail_link FROM prizes WHERE id = ?"
            )
            stmt.use {
                it.setString(1, id)
                val rs = it.executeQuery()
                rs.use { result ->
                    if (result.next()) {
                        return PrizeEntity(
                            id = result.getString("id"),
                            awardYear = result.getString("award_year"),
                            category = result.getString("category"),
                            fullName = result.getString("full_name"),
                            motivation = result.getString("motivation"),
                            detailLink = result.getString("detail_link")
                        )
                    }
                }
            }
        }
        return null
    }

    suspend fun getPrizeByYearAndCategory(year: String, category: String): PrizeEntity? {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "SELECT id, award_year, category, full_name, motivation, detail_link FROM prizes WHERE award_year = ? AND category = ?"
            )
            stmt.use {
                it.setString(1, year)
                it.setString(2, category)
                val rs = it.executeQuery()
                rs.use { result ->
                    if (result.next()) {
                        return PrizeEntity(
                            id = result.getString("id"),
                            awardYear = result.getString("award_year"),
                            category = result.getString("category"),
                            fullName = result.getString("full_name"),
                            motivation = result.getString("motivation"),
                            detailLink = result.getString("detail_link")
                        )
                    }
                }
            }
        }
        return null
    }

    suspend fun getLaureatesByPrizeId(prizeId: String): List<LaureateEntity> {
        val laureates = mutableListOf<LaureateEntity>()
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement(
                "SELECT id, prize_id, full_name, portion, motivation, portrait_url FROM laureates WHERE prize_id = ?"
            )
            stmt.use {
                it.setString(1, prizeId)
                val rs = it.executeQuery()
                rs.use { result ->
                    while (result.next()) {
                        laureates.add(
                            LaureateEntity(
                                id = result.getString("id"),
                                prizeId = result.getString("prize_id"),
                                fullName = result.getString("full_name"),
                                portion = result.getString("portion"),
                                motivation = result.getString("motivation"),
                                portraitUrl = result.getString("portrait_url")
                            )
                        )
                    }
                }
            }
        }
        return laureates
    }

    suspend fun savePrize(prize: NobelPrize): String {
        println("→ Saving prize: id=${prize.id}, year=${prize.year}, category=${prize.category}")
        val connection = Database.getConnection()
        connection.use { conn ->
            conn.autoCommit = false

            try {
                val prizeStmt = conn.prepareStatement(
                    """INSERT INTO prizes (id, award_year, category, full_name, motivation, detail_link)
                       VALUES (?, ?, ?, ?, ?, ?)
                       ON CONFLICT (id) DO NOTHING"""
                )
                prizeStmt.use {
                    it.setString(1, prize.id)
                    it.setString(2, prize.year)
                    it.setString(3, prize.category.name.lowercase())
                    it.setString(4, null)
                    it.setString(5, null)
                    it.setString(6, null)
                    val rows = it.executeUpdate()
                    println("  → Prize inserted: $rows rows")
                }

                prize.laureates.forEach { laureate ->
                    val laureateStmt = conn.prepareStatement(
                        """INSERT INTO laureates (id, prize_id, full_name, portion, motivation, portrait_url)
                           VALUES (?, ?, ?, ?, ?, ?)
                           ON CONFLICT (id) DO NOTHING"""
                    )
                    laureateStmt.use {
                        it.setString(1, laureate.id)
                        it.setString(2, prize.id)
                        it.setString(3, laureate.name)
                        it.setString(4, laureate.share?.toString())
                        it.setString(5, laureate.motivation)
                        it.setString(6, null)
                        val rows = it.executeUpdate()
                        println("  → Laureate ${laureate.id} inserted: $rows rows")
                    }
                }

                conn.commit()
                println("✓ Prize ${prize.id} saved successfully")
            } catch (e: Exception) {
                println("✗ Error saving prize ${prize.id}: ${e.message}")
                conn.rollback()
                throw e
            }
        }
        return prize.id
    }

    suspend fun prizesCount(): Int {
        val connection = Database.getConnection()
        connection.use { conn ->
            val stmt = conn.prepareStatement("SELECT COUNT(*) FROM prizes")
            stmt.use {
                val rs = it.executeQuery()
                rs.use { result ->
                    if (result.next()) {
                        return result.getInt(1)
                    }
                }
            }
        }
        return 0
    }
}
