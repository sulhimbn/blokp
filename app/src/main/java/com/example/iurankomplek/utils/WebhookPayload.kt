package com.example.iurankomplek.utils

import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser

/**
 * Parses and validates an incoming payment webhook payload.
 *
 * The parser is intentionally strict: it rejects malformed JSON, non-object JSON,
 * missing/blank identifiers, and unknown event types. WebhookReceiver ignores
 * payloads it cannot validate instead of guessing at their contents.
 */
data class WebhookPayload(
    val eventType: String,
    val transactionId: String
)

object WebhookPayloadParser {
    private val validEvents = setOf(
        "payment.success",
        "payment.failed",
        "payment.refunded"
    )

    fun parse(payload: String): WebhookPayload? {
        if (payload.isBlank()) return null
        return try {
            val root: JsonElement = JsonParser.parseString(payload)
            if (!root.isJsonObject) return null
            val obj: JsonObject = root.asJsonObject

            val event = obj.optionalString("event") ?: obj.optionalString("type")
            val transactionId = obj.optionalString("transactionId") ?: obj.optionalString("transaction_id")

            if (event.isNullOrBlank() || transactionId.isNullOrBlank()) return null
            if (event !in validEvents) return null

            WebhookPayload(
                eventType = event,
                transactionId = transactionId
            )
        } catch (e: Exception) {
            null
        }
    }

    private fun JsonObject.optionalString(field: String): String? {
        val element = get(field) ?: return null
        if (element.isJsonNull) return null
        if (!element.isJsonPrimitive) return null
        return element.asString.trim().takeIf { it.isNotBlank() }
    }
}