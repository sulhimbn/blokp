package com.example.iurankomplek.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class WebhookPayloadParserTest {

    @Test
    fun `parse valid payment success payload`() {
        val payload = """{"event":"payment.success","transactionId":"txn_123"}"""
        val parsed = WebhookPayloadParser.parse(payload)

        assertNotNull(parsed)
        assertEquals("payment.success", parsed?.eventType)
        assertEquals("txn_123", parsed?.transactionId)
    }

    @Test
    fun `parse valid payment failed and refunded payloads`() {
        val failed = WebhookPayloadParser.parse("""{"event":"payment.failed","transactionId":"txn_456"}""")
        assertEquals("payment.failed", failed?.eventType)
        assertEquals("txn_456", failed?.transactionId)

        val refunded = WebhookPayloadParser.parse("""{"event":"payment.refunded","transactionId":"txn_789"}""")
        assertEquals("payment.refunded", refunded?.eventType)
        assertEquals("txn_789", refunded?.transactionId)
    }

    @Test
    fun `parse accepts snake_case transaction id and type aliases`() {
        val parsed = WebhookPayloadParser.parse("""{"type":"payment.success","transaction_id":"txn_alias"}""")
        assertNotNull(parsed)
        assertEquals("payment.success", parsed?.eventType)
        assertEquals("txn_alias", parsed?.transactionId)
    }

    @Test
    fun `parse rejects missing event`() {
        assertNull(WebhookPayloadParser.parse("""{"transactionId":"txn_123"}"""))
    }

    @Test
    fun `parse rejects missing transaction id`() {
        assertNull(WebhookPayloadParser.parse("""{"event":"payment.success"}"""))
    }

    @Test
    fun `parse rejects blank identifiers`() {
        assertNull(WebhookPayloadParser.parse("""{"event":"payment.success","transactionId":"   "}"""))
        assertNull(WebhookPayloadParser.parse("""{"event":"   ","transactionId":"txn_123"}"""))
    }

    @Test
    fun `parse rejects unknown event types`() {
        assertNull(WebhookPayloadParser.parse("""{"event":"payment.refund","transactionId":"txn_123"}"""))
        assertNull(WebhookPayloadParser.parse("""{"event":"unrelated.event","transactionId":"txn_123"}"""))
    }

    @Test
    fun `parse rejects malformed and non-object json`() {
        assertNull(WebhookPayloadParser.parse("""not json"""))
        assertNull(WebhookPayloadParser.parse("""["payment.success"]"""))
        assertNull(WebhookPayloadParser.parse("""null"""))
        assertNull(WebhookPayloadParser.parse(""))
        assertNull(WebhookPayloadParser.parse("   "))
    }

    @Test
    fun `parse rejects non-string identifier values`() {
        assertNull(WebhookPayloadParser.parse("""{"event":"payment.success","transactionId":12345}"""))
        assertNull(WebhookPayloadParser.parse("""{"event":"payment.success","transactionId":{"id":"txn_123"}}"""))
    }
}