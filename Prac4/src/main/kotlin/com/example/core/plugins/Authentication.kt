package com.example.core.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.JWTVerifier
import com.auth0.jwt.algorithms.Algorithm
import com.example.core.config.jwtConfig
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*

fun Application.configureAuthentication() {
    val jwtConfig = jwtConfig()

    install(Authentication) {
        jwt("auth-jwt") {
            realm = jwtConfig.realm
            verifier(makeJwtVerifier(jwtConfig.secret, jwtConfig.issuer, jwtConfig.audience))

            validate { credential ->
                jwtConfig.verify(credential)
            }

            challenge { _, _ ->
                call.respond(HttpStatusCode.Unauthorized, mapOf("error" to "Token is invalid or expired"))
            }
        }
    }
}

fun makeJwtVerifier(secret: String, issuer: String, audience: String): JWTVerifier {
    val algorithm = Algorithm.HMAC256(secret)
    return JWT.require(algorithm)
        .withIssuer(issuer)
        .withAudience(audience)
        .build()
}
