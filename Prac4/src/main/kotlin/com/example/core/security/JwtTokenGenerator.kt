package com.example.core.security

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.ktor.server.application.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.auth.principal
import java.util.*

object JwtTokenGenerator {
    private const val SECRET = "my-super-secret-key-at-least-32-chars-long-for-nobel-prize-api"
    private const val ISSUER = "nobel-prize-api"
    private const val AUDIENCE = "nobel-users"
    private const val TOKEN_LIFETIME_MS = 30 * 60 * 1000L // 30 минут

    fun generate(username: String): String {
        val algorithm = Algorithm.HMAC256(SECRET)
        return JWT.create()
            .withSubject(username)
            .withIssuer(ISSUER)
            .withAudience(AUDIENCE)
            .withExpiresAt(Date(System.currentTimeMillis() + TOKEN_LIFETIME_MS))
            .withClaim("username", username)
            .sign(algorithm)
    }

    fun getUsername(call: ApplicationCall): String? {
        val principal = call.principal<JWTPrincipal>() ?: return null
        return principal.payload.getClaim("username").asString()
    }
}
