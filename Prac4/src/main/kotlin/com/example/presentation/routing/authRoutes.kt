package com.example.presentation.routing

import com.example.domain.model.LoginRequest
import com.example.presentation.controller.PrizeController
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.configureAuthRoutes(controller: PrizeController = PrizeController()) {
    route("/auth") {
        post("/login") {
            val request = call.receive<LoginRequest>()
            val response = controller.login(call, request)
            call.respond(response)
        }
    }
}
