package com.example.iurankomplek.utils

import java.nio.charset.StandardCharsets
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs

/**
 * Pure cryptographic primitives for webhook verification.
 * Contains no Android framework dependencies so it can be unit-tested on the JVM.
 */
object WebhookCrypto {
    private const val SIGNATURE_PREFIX = "sha256="

    /**
     * Computes HMAC-SHA256 signature for the given data and secret.
     * Returns lowercase hex-encoded HMAC-SHA256 hash.
     */
    fun computeHmacSha256(data: String, secret: String): String {
        val mac = Mac.getInstance("HmacSHA256")
        val secretKeySpec = SecretKeySpec(
            secret.toByteArray(StandardCharsets.UTF_8),
            "HmacSHA256"
        )
        mac.init(secretKeySpec)
        val hmacBytes = mac.doFinal(data.toByteArray(StandardCharsets.UTF_8))
        return hmacBytes.joinToString("") { "%02x".format(it) }
    }

    /**
     * Constant-time string comparison to prevent timing attacks.
     */
    fun constantTimeEquals(a: String, b: String): Boolean {
        if (a.length != b.length) {
            return false
        }
        var result = 0
        for (i in a.indices) {
            result = result or (a[i].code xor b[i].code)
        }
        return result == 0
    }

    /**
     * Builds the signed content string: timestamp.payload
     */
    fun signedContent(timestamp: String, payload: String): String {
        return "$timestamp.$payload"
    }

    /**
     * Extracts the hex hash from a "sha256=<hex>" signature, or returns the raw string if no prefix.
     */
    fun extractHash(providedSignature: String): String {
        return if (providedSignature.lowercase().startsWith(SIGNATURE_PREFIX)) {
            providedSignature.substring(SIGNATURE_PREFIX.length)
        } else {
            providedSignature
        }
    }

    /**
     * Validates that a webhook timestamp is within the allowed tolerance window (seconds).
     */
    fun isTimestampWithinTolerance(timestamp: String, toleranceSeconds: Long): Boolean {
        return try {
            val webhookTimestamp = timestamp.toLong()
            val currentTimestampSeconds = System.currentTimeMillis() / 1000
            val timeDiffSeconds = abs(currentTimestampSeconds - webhookTimestamp)
            timeDiffSeconds <= toleranceSeconds
        } catch (e: NumberFormatException) {
            false
        }
    }
}
