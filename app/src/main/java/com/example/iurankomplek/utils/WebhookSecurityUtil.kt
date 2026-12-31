package com.example.iurankomplek.utils

import com.example.iurankomplek.BuildConfig
import android.util.Log
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec
import kotlin.math.abs

/**
 * WebhookSecurityUtil provides security utilities for webhook verification.
 *
 * Security properties:
 * - The HMAC key comes only from BuildConfig.WEBHOOK_SECRET (injected by CI/CD).
 *   When it is blank, verification fails closed; no fallback secret exists.
 * - Signatures are checked in constant time and the timestamp must be within the
 *   allowed tolerance window to limit replay attacks.
 * - [generateTestSignature] exists for local/integration tests only and throws when
 *   no secret is configured.
 */
object WebhookSecurityUtil {
    private val TAG = Constants.Tags.WEBHOOK_RECEIVER

    // Get webhook secret from BuildConfig (CI/CD set). There is intentionally no
    // placeholder fallback: an unconfigured webhook must be rejected, not accepted.
    private val webhookSecret: String?
        get() = BuildConfig.WEBHOOK_SECRET.takeIf { it.isNotBlank() }

    /**
     * Result of webhook verification
     */
    sealed class VerificationResult {
        object Success : VerificationResult()
        data class Error(val reason: String) : VerificationResult()
    }

    /**
     * Verifies a webhook request using the configured application secret.
     */
    fun verifyWebhook(
        payload: String,
        signature: String?,
        timestamp: String?
    ): VerificationResult =
        verifyWebhookWithSecret(payload, signature, timestamp, webhookSecret)

    /**
     * Verifies a webhook request using an explicit secret (used by unit tests to
     * exercise the fail-closed path without changing build configuration).
     */
    internal fun verifyWebhookWithSecret(
        payload: String,
        signature: String?,
        timestamp: String?,
        secret: String?
    ): VerificationResult {
        if (secret.isNullOrBlank()) {
            Log.w(TAG, "Webhook verification rejected: webhook secret not configured")
            return VerificationResult.Error("Webhook secret not configured")
        }

        // Step 1: Validate signature presence
        if (signature.isNullOrBlank()) {
            Log.w(TAG, "Webhook verification failed: Missing signature header")
            return VerificationResult.Error("Missing signature")
        }

        // Step 2: Validate timestamp presence
        if (timestamp.isNullOrBlank()) {
            Log.w(TAG, "Webhook verification failed: Missing timestamp header")
            return VerificationResult.Error("Missing timestamp")
        }

        // Step 3: Validate timestamp format and replay attack check
        val timestampResult = validateTimestamp(timestamp)
        if (timestampResult is VerificationResult.Error) {
            Log.w(TAG, "Webhook verification failed: ${timestampResult.reason}")
            return timestampResult
        }

        // Step 4: Verify HMAC signature
        val signatureResult = verifySignature(payload, timestamp, signature, secret)
        if (signatureResult is VerificationResult.Error) {
            Log.w(TAG, "Webhook verification failed: ${signatureResult.reason}")
            return signatureResult
        }

        Log.d(TAG, "Webhook signature verified successfully")
        return VerificationResult.Success
    }

    /**
     * Validates the timestamp to prevent replay attacks.
     * Checks that the timestamp is within the allowed tolerance window.
     */
    private fun validateTimestamp(timestamp: String): VerificationResult {
        return try {
            val webhookTimestamp = timestamp.toLong()
            val currentTimeMillis = System.currentTimeMillis()
            val currentTimestampSeconds = currentTimeMillis / 1000
            val timeDiffSeconds = abs(currentTimestampSeconds - webhookTimestamp)
            val toleranceSeconds = Constants.Security.WEBHOOK_TIMESTAMP_TOLERANCE_MS / 1000

            if (timeDiffSeconds > toleranceSeconds) {
                Log.w(TAG, "Webhook timestamp validation failed: Timestamp outside tolerance window. " +
                        "Difference: $timeDiffSeconds seconds, Tolerance: $toleranceSeconds seconds")
                VerificationResult.Error("Timestamp outside allowed window (replay attack suspected)")
            } else {
                VerificationResult.Success
            }
        } catch (e: NumberFormatException) {
            Log.w(TAG, "Webhook timestamp validation failed: Invalid timestamp format: $timestamp")
            VerificationResult.Error("Invalid timestamp format")
        }
    }

    /**
     * Verifies the HMAC-SHA256 signature of the payload.
     *
     * Signature format expected: sha256=<hex-encoded-hmac>
     * The signature is computed over: timestamp.payload
     */
    private fun verifySignature(
        payload: String,
        timestamp: String,
        providedSignature: String,
        secret: String
    ): VerificationResult {
        return try {
            // Expected signature format: sha256=<signature>
            val signaturePrefix = "sha256="
            val expectedPrefix = providedSignature.lowercase().startsWith(signaturePrefix)

            val providedHash = if (expectedPrefix) {
                providedSignature.substring(signaturePrefix.length)
            } else {
                providedSignature
            }

            // Compute expected signature: HMAC-SHA256(timestamp.payload, secret)
            val signedContent = "$timestamp.$payload"
            val computedHash = computeHmacSha256(signedContent, secret)

            // Constant-time comparison to prevent timing attacks
            if (constantTimeEquals(providedHash, computedHash)) {
                VerificationResult.Success
            } else {
                Log.w(TAG, "Webhook signature verification failed: Signature mismatch")
                VerificationResult.Error("Invalid signature")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Webhook signature verification error: ${e.message}", e)
            VerificationResult.Error("Signature verification error")
        }
    }

    /**
     * Computes HMAC-SHA256 signature for the given data and secret.
     *
     * @param data The signed content
     * @param secret The shared secret key
     * @return Lowercase hex-encoded HMAC-SHA256 hash
     */
    internal fun computeHmacSha256(data: String, secret: String): String {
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
     * Constant-time string comparison.
     *
     * Both inputs are SHA-256 digested first so the comparison length is fixed and
     * the common length-mismatch early return is not observable.
     */
    private fun constantTimeEquals(a: String, b: String): Boolean {
        val digest = MessageDigest.getInstance("SHA-256")
        val aHash = digest.digest(a.toByteArray(StandardCharsets.UTF_8))
        val bHash = digest.digest(b.toByteArray(StandardCharsets.UTF_8))
        var result = 0
        for (i in aHash.indices) {
            result = result or (aHash[i].toInt() xor bHash[i].toInt())
        }
        return result == 0
    }

    /**
     * Generates a test signature for a given payload (for testing purposes only).
     *
     * @param payload The raw webhook payload body
     * @param timestamp The Unix timestamp in seconds
     * @return The generated signature
     */
    fun generateTestSignature(payload: String, timestamp: String): String {
        val secret = webhookSecret
            ?: throw IllegalStateException("Webhook secret not configured; cannot generate test signature")
        val signedContent = "$timestamp.$payload"
        val hash = computeHmacSha256(signedContent, secret)
        return "sha256=$hash"
    }
}