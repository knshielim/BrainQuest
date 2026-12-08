package com.example.brainquest.data

import java.security.MessageDigest
import java.security.SecureRandom

// Password hashing
object PasswordHasher {

    // New hash
    fun newHash(password: String): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        val salt = bytes.toHex()
        return salt + ":" + hash(salt, password)
    }

    // Check a password
    fun matches(password: String, saved: String): Boolean {
        val salt = saved.substringBefore(":")
        return hash(salt, password) == saved.substringAfter(":")
    }

    private fun hash(salt: String, password: String): String =
        MessageDigest.getInstance("SHA-256").digest((salt + password).toByteArray()).toHex()

    private fun ByteArray.toHex() = joinToString("") { "%02x".format(it) }
}
