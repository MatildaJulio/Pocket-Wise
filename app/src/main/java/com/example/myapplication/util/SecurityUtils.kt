package com.example.myapplication.util

import java.security.MessageDigest
import java.util.UUID

object SecurityUtils {
    fun generateSalt(): String {
        return UUID.randomUUID().toString().replace("-", "").take(16)
    }

    fun hashPassword(password: String, salt: String): String {
        val input = password + salt
        val digest = MessageDigest.getInstance("SHA-256")
        val hashBytes = digest.digest(input.toByteArray(Charsets.UTF_8))
        return hashBytes.joinToString("") { "%02x".format(it) }
    }

    fun verifyPassword(password: String, salt: String, storedHash: String): Boolean {
        val hashOfInput = hashPassword(password, salt)
        return hashOfInput.equals(storedHash, ignoreCase = true)
    }

    fun isValidEmail(email: String): Boolean {
        if (email.isBlank()) return false
        val emailRegex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,6}\$")
        return emailRegex.matches(email.trim())
    }
}
