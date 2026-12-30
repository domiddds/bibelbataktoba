package com.example.auth

import com.example.BuildConfig
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * Handles local Admin Preview passcode authentication strictly without hardcoding credentials.
 * Checks AI Studio Secrets (`BuildConfig.ADMIN_PREVIEW_PASSCODE`) first, and otherwise
 * supports a one-time local passcode claim stored as a random-salted SHA-256 hash in DataStore.
 *
 * Note: Firestore cloud writes remain strictly gated behind verified Google Sign-In.
 */
object AdminPreviewAuth {
    fun configuredSecretPasscode(): String {
        return runCatching {
            val field = BuildConfig::class.java.getDeclaredField("ADMIN_PREVIEW_PASSCODE")
            (field.get(null) as? String).orEmpty().trim()
        }.getOrDefault("")
    }

    fun isSecretConfigured(): Boolean = configuredSecretPasscode().isNotEmpty()

    fun verifyAgainstSecret(input: String): Boolean {
        val secret = configuredSecretPasscode()
        if (secret.isEmpty() || input.isEmpty()) return false
        val digestA = sha256(secret.toByteArray(Charsets.UTF_8))
        val digestB = sha256(input.trim().toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(digestA, digestB)
    }

    fun createSaltedHash(passcode: String): String {
        val salt = ByteArray(16).also { SecureRandom().nextBytes(it) }
        val hash = sha256(salt + passcode.trim().toByteArray(Charsets.UTF_8))
        return "${salt.toHex()}:${hash.toHex()}"
    }

    fun verifySaltedHash(input: String, storedSaltedHash: String): Boolean {
        val parts = storedSaltedHash.split(":")
        if (parts.size != 2 || input.isBlank()) return false
        val salt = parts[0].hexToBytes() ?: return false
        val expectedHash = parts[1].hexToBytes() ?: return false
        val actualHash = sha256(salt + input.trim().toByteArray(Charsets.UTF_8))
        return MessageDigest.isEqual(expectedHash, actualHash)
    }

    private fun sha256(bytes: ByteArray): ByteArray =
        MessageDigest.getInstance("SHA-256").digest(bytes)

    private fun ByteArray.toHex(): String =
        joinToString("") { "%02x".format(it) }

    private fun String.hexToBytes(): ByteArray? {
        if (length % 2 != 0) return null
        return runCatching {
            ByteArray(length / 2) { i ->
                substring(i * 2, i * 2 + 2).toInt(16).toByte()
            }
        }.getOrNull()
    }
}
