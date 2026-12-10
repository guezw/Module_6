package com.example.presentation.routing

import com.example.presentation.controller.PrizeController
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.configurePrizeRoutes(controller: PrizeController = PrizeController()) {
    route("/prizes") {
        // GET /prizes?limit=25&offset=0
        get {
            val limit = call.request.queryParameters["limit"]?.toIntOrNull() ?: 25
            val offset = call.request.queryParameters["offset"]?.toIntOrNull() ?: 0

            val prizes = controller.getAllPrizes(call, null, limit, offset)
            call.respond(prizes)
        }
    }
}
