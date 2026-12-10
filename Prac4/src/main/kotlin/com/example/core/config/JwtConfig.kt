package com.example.core.config

import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

fun Application.jwtConfig() : JwtConfig {
    val secret = environment.config.property("jwt.secret").getString()
    val issuer = environment.config.property("jwt.issuer").getString()
    val audience = environment.config.property("jwt.audience").getString()
    val realm = environment.config.property("jwt.realm").getString()

    return JwtConfig(secret, issuer, audience, realm)
}

data class JwtConfig(
    val secret: String,
    val issuer: String,
    val audience: String,
    val realm: String,
    val tokenLifetime: Duration = 30.minutes
) {
    fun verify(credential: JWTCredential): JWTPrincipal? {
        return if (credential.payload.audience.contains(audience)) {
            JWTPrincipal(credential.payload)
        } else null
    }
}
