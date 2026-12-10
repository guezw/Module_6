package com.example.core.database

import com.zaxxer.hikari.HikariConfig
import com.zaxxer.hikari.HikariDataSource
import io.ktor.server.application.*
import org.flywaydb.core.Flyway
import java.sql.Connection

object Database {
    private var dataSource: HikariDataSource? = null

    fun init(environment: ApplicationEnvironment) {
        val config = HikariConfig().apply {
            jdbcUrl = environment.config.property("database.jdbcUrl").getString()
            username = environment.config.property("database.username").getString()
            password = environment.config.property("database.password").getString()
            maximumPoolSize = environment.config.property("database.maximumPoolSize").getString().toInt()
            driverClassName = "org.postgresql.Driver"
        }

        dataSource = HikariDataSource(config)

        runMigrations(config)
    }

    private fun runMigrations(config: HikariConfig) {
        val flyway = Flyway.configure()
            .dataSource(config.jdbcUrl, config.username, config.password)
            .locations("classpath:db/migration")
            .load()

        flyway.migrate()
    }

    fun getConnection(): Connection {
        return dataSource!!.connection
    }

    fun close() {
        dataSource?.close()
    }
}

fun Application.configureDatabase() {
    Database.init(environment)
}
