package com.example.presentation.controller

import com.example.core.plugins.AuthenticationException
import com.example.core.plugins.NotFoundException
import com.example.core.security.JwtTokenGenerator
import com.example.data.repository.NobelRepositoryImpl
import com.example.data.repository.UserPrizeRepositoryImpl
import com.example.data.repository.UserRepositoryImpl
import com.example.domain.model.AuthResponse
import com.example.domain.model.LoginRequest
import com.example.domain.model.PrizeDetail
import com.example.domain.model.UserProfile
import com.example.domain.model.toDetail
import com.example.domain.model.toProfile
import io.ktor.server.application.*

class PrizeController(
    private val nobelRepository: NobelRepositoryImpl = NobelRepositoryImpl(),
    private val userRepository: UserRepositoryImpl = UserRepositoryImpl(),
    private val userPrizeRepository: UserPrizeRepositoryImpl = UserPrizeRepositoryImpl()
) {

    suspend fun login(call: ApplicationCall, request: LoginRequest): AuthResponse {
        println("→ Login attempt: username=${request.username}")

        val user = userRepository.findByUsername(request.username)
            ?: throw AuthenticationException()

        if (!userRepository.verifyPassword(request.username, request.password)) {
            throw AuthenticationException()
        }

        val token = JwtTokenGenerator.generate(user.username)
        println("✓ Login successful for user: ${request.username}")
        return AuthResponse(token, user.username, user.role)
    }

    suspend fun getUserProfile(userId: String): UserProfile {
        val user = userRepository.findById(userId) ?: throw NotFoundException()
        return user.toProfile()
    }

    suspend fun getAllPrizes(call: ApplicationCall, userId: String?, limit: Int, offset: Int): List<PrizeDetail> {
        val prizes = nobelRepository.getAllPrizes(limit = limit, offset = offset)
        println("→ Returning ${prizes.size} prizes to client")
        prizes.take(3).forEach { println("  → prize: ${it.id}") }
        return prizes.map { prize ->
            val isFavorite = userId?.let { userPrizeRepository.isUserPrize(it, prize.id) } ?: false
            prize.toDetail(isFavorite = isFavorite)
        }
    }

    suspend fun getPrize(call: ApplicationCall, year: String, category: String): PrizeDetail {
        val prize = nobelRepository.getPrize(year, category)
            ?: throw NotFoundException()
        return prize.toDetail()
    }

    suspend fun getLaureates(call: ApplicationCall, year: String, category: String): List<com.example.domain.model.Laureate> {
        val laureates = nobelRepository.getLaureates(year, category)
        if (laureates.isEmpty()) {
            throw NotFoundException()
        }
        return laureates
    }

    suspend fun getUserFavoritePrizes(userId: String): List<PrizeDetail> {
        return userPrizeRepository.getUserPrizes(userId).map { prize ->
            prize.toDetail(isFavorite = true)
        }
    }

    suspend fun addUserFavoritePrize(userId: String, prizeId: String): Boolean {
        println("→ Adding favorite: userId=$userId, prizeId=$prizeId")
        val prize = nobelRepository.getPrizeById(prizeId)
        println("→ Prize found: ${prize != null}")
        if (prize == null) {
            println("✗ Prize not found: $prizeId")
            throw NotFoundException()
        }
        return userPrizeRepository.addUserPrize(userId, prizeId)
    }

    suspend fun removeUserFavoritePrize(userId: String, prizeId: String): Boolean {
        println("→ Removing favorite: userId=$userId, prizeId=$prizeId")
        return userPrizeRepository.removeUserPrize(userId, prizeId)
    }
}
