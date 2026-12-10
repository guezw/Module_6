package com.example.presentation.routing

import com.example.core.security.getUserId
import com.example.presentation.controller.PrizeController
import io.ktor.http.*
import io.ktor.server.auth.*
import io.ktor.server.response.*
import io.ktor.server.routing.*

fun Route.configureUserRoutes(controller: PrizeController = PrizeController()) {
    route("/users") {
        authenticate("auth-jwt") {
            get("/me") {
                val userId = call.getUserId() ?: return@get call.respond(
                    HttpStatusCode.Unauthorized,
                    mapOf("error" to "Invalid token")
                )
                val profile = controller.getUserProfile(userId)
                call.respond(profile)
            }

            route("/me/prizes") {
                get {
                    val userId = call.getUserId() ?: return@get call.respond(
                        HttpStatusCode.Unauthorized,
                        mapOf("error" to "Invalid token")
                    )
                    val prizes = controller.getUserFavoritePrizes(userId)
                    call.respond(prizes)
                }

                post("/{prizeId}") {
                    val userId = call.getUserId() ?: return@post call.respond(
                        HttpStatusCode.Unauthorized,
                        mapOf("error" to "Invalid token")
                    )
                    val prizeId = call.parameters["prizeId"] ?: return@post call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Prize ID is required")
                    )
                    val success = controller.addUserFavoritePrize(userId, prizeId)
                    if (success) {
                        call.respond(HttpStatusCode.Created, mapOf("message" to "Prize added to favorites"))
                    } else {
                        call.respond(
                            HttpStatusCode.Conflict,
                            mapOf("error" to "Prize already in favorites")
                        )
                    }
                }

                delete("/{prizeId}") {
                    val userId = call.getUserId() ?: return@delete call.respond(
                        HttpStatusCode.Unauthorized,
                        mapOf("error" to "Invalid token")
                    )
                    val prizeId = call.parameters["prizeId"] ?: return@delete call.respond(
                        HttpStatusCode.BadRequest,
                        mapOf("error" to "Prize ID is required")
                    )
                    val success = controller.removeUserFavoritePrize(userId, prizeId)
                    if (success) {
                        call.respond(HttpStatusCode.OK, mapOf("message" to "Prize removed from favorites"))
                    } else {
                        call.respond(
                            HttpStatusCode.NotFound,
                            mapOf("error" to "Prize not in favorites")
                        )
                    }
                }
            }
        }
    }
}
