package com.example.core.security

import at.favre.lib.crypto.bcrypt.BCrypt

object PasswordHasher {
    private const val WORK_FACTOR = 12

    fun hash(password: String): String {
        return BCrypt.withDefaults().hashToString(WORK_FACTOR, password.toCharArray())
    }

    fun verify(password: String, hash: String): Boolean {
        return try {
            BCrypt.verifyer().verify(password.toCharArray(), hash).verified
        } catch (e: Exception) {
            false
        }
    }
}
