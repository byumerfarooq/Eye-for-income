package com.example.data.local

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

object PasswordHasher {
    private const val ALGORITHM = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH_BITS = 256
    private const val SALT_BYTES = 16

    data class HashedPassword(
        val saltBase64: String,
        val hashBase64: String
    )

    fun hashPassword(password: String): HashedPassword {
        val salt = ByteArray(SALT_BYTES)
        SecureRandom().nextBytes(salt)
        val chars = password.toCharArray()
        return try {
            val hash = deriveKey(chars, salt)
            HashedPassword(
                saltBase64 = Base64.encodeToString(salt, Base64.NO_WRAP),
                hashBase64 = Base64.encodeToString(hash, Base64.NO_WRAP)
            )
        } finally {
            chars.fill('\u0000')
        }
    }

    fun verifyPassword(password: String, saltBase64: String, expectedHashBase64: String): Boolean {
        val salt = try {
            Base64.decode(saltBase64, Base64.NO_WRAP)
        } catch (_: Exception) {
            return false
        }
        val expectedHash = try {
            Base64.decode(expectedHashBase64, Base64.NO_WRAP)
        } catch (_: Exception) {
            return false
        }
        val chars = password.toCharArray()
        return try {
            val actualHash = deriveKey(chars, salt)
            MessageDigest.isEqual(actualHash, expectedHash)
        } finally {
            chars.fill('\u0000')
        }
    }

    private fun deriveKey(passwordChars: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(passwordChars, salt, ITERATIONS, KEY_LENGTH_BITS)
        return try {
            SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }
}
