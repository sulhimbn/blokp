package com.example.iurankomplek.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WebhookCryptoTest {

    private val crypto = WebhookCrypto
    private val secret = "whsec_test_secret_12345"

    private fun currentTimestampSeconds(): String {
        return (System.currentTimeMillis() / 1000).toString()
    }

    @Test
    fun computeHmacSha256ProducesValidHex() {
        val hash = crypto.computeHmacSha256("1700000000.{\"test\":true}", secret)
        assertEquals(64, hash.length)
        assertTrue(hash.matches(Regex("[0-9a-f]{64}")))
    }

    @Test
    fun computeHmacSha256IsDeterministic() {
        val data = "1700000000.{\"test\":true}"
        assertEquals(
            crypto.computeHmacSha256(data, secret),
            crypto.computeHmacSha256(data, secret)
        )
    }

    @Test
    fun computeHmacSha256ChangesWithDifferentSecret() {
        val data = "1700000000.{\"test\":true}"
        assertNotEquals(crypto.computeHmacSha256(data, secret), crypto.computeHmacSha256(data, "other-secret"))
    }

    @Test
    fun constantTimeEqualsReturnsTrueForEqualStrings() {
        assertTrue(crypto.constantTimeEquals("abc", "abc"))
        assertTrue(crypto.constantTimeEquals("", ""))
    }

    @Test
    fun constantTimeEqualsReturnsFalseForDifferentStrings() {
        assertFalse(crypto.constantTimeEquals("abc", "abd"))
        assertFalse(crypto.constantTimeEquals("abc", "abcd"))
        assertFalse(crypto.constantTimeEquals("abc", ""))
    }

    @Test
    fun constantTimeEqualsIsTimingSafeDifferentLengthReturnsFalseEarly() {
        assertFalse(crypto.constantTimeEquals("short", "muchlongerstring"))
    }

    @Test
    fun signedContentFormatsTimestampAndPayload() {
        assertEquals("123.{\"a\":1}", crypto.signedContent("123", "{\"a\":1}"))
    }

    @Test
    fun extractHashStripsSha256Prefix() {
        assertEquals("deadbeef", crypto.extractHash("sha256=deadbeef"))
        assertEquals("raw", crypto.extractHash("raw"))
        assertEquals("abc", crypto.extractHash("SHA256=abc"))
    }

    @Test
    fun isTimestampWithinToleranceAcceptsCurrentTimestamp() {
        val now = currentTimestampSeconds()
        assertTrue(crypto.isTimestampWithinTolerance(now, 300))
    }

    @Test
    fun isTimestampWithinToleranceRejectsOldTimestamp() {
        val old = (System.currentTimeMillis() / 1000 - 600).toString() // 10 min ago
        assertFalse(crypto.isTimestampWithinTolerance(old, 300)) // 5 min tolerance
    }

    @Test
    fun isTimestampWithinToleranceRejectsInvalidFormat() {
        assertFalse(crypto.isTimestampWithinTolerance("not-a-number", 300))
    }

    @Test
    fun fullWebhookVerificationFlowAcceptsValidRequest() {
        val payload = "{\"event\":\"payment_completed\",\"amount\":100000}"
        val timestamp = currentTimestampSeconds()
        val hash = crypto.computeHmacSha256(crypto.signedContent(timestamp, payload), secret)
        val signature = "sha256=$hash"

        val providedHash = crypto.extractHash(signature)
        val computedHash = crypto.computeHmacSha256(crypto.signedContent(timestamp, payload), secret)
        val fresh = crypto.isTimestampWithinTolerance(timestamp, 300)

        assertTrue(fresh)
        assertTrue(crypto.constantTimeEquals(providedHash, computedHash))
    }

    @Test
    fun fullWebhookVerificationFlowRejectsTamperedPayload() {
        val originalPayload = "{\"amount\":100000}"
        val tamperedPayload = "{\"amount\":999999}"
        val timestamp = currentTimestampSeconds()
        val validSig = "sha256=${crypto.computeHmacSha256(crypto.signedContent(timestamp, originalPayload), secret)}"

        val providedHash = crypto.extractHash(validSig)
        val computedHash = crypto.computeHmacSha256(crypto.signedContent(timestamp, tamperedPayload), secret)

        assertFalse(crypto.constantTimeEquals(providedHash, computedHash))
    }

    private fun assertNotEquals(a: String, b: String) {
        org.junit.Assert.assertNotEquals(a, b)
    }
}
