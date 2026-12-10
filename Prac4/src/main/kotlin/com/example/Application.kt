package com.example

import com.example.core.plugins.*
import com.example.core.database.configureDatabase
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.routing.*
import com.example.presentation.routing.configureAuthRoutes
import com.example.presentation.routing.configurePrizeRoutes
import com.example.presentation.routing.configureUserRoutes

fun main(args: Array<String>): Unit = EngineMain.main(args)

fun Application.module() {
    configureDatabase()

    configureCORS()
    configureCallLogging()
    configureStatusPages()
    configureContentNegotiation()
    configureAuthentication()
    configureOpenAPI()

    configureRouting()
}

fun Application.configureRouting() {
    routing {
        configureAuthRoutes()
        configurePrizeRoutes()
        configureUserRoutes()
    }
}
