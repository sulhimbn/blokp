package com.example.iurankomplek.payment

import android.util.Log
import com.example.iurankomplek.data.repository.TransactionRepository
import com.example.iurankomplek.utils.Constants
import com.example.iurankomplek.utils.WebhookSecurityUtil
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.util.Date

/**
 * Handles payment webhooks after verifying the HMAC signature and timestamp.
 *
 * Security notes:
 * - Only [handleWebhookEventWithHeaders] is exposed. There is intentionally no
 *   unverified entry point.
 * - Payloads are parsed as JSON and the transaction ID must be present.
 * - Status transitions are idempotent: an already-terminal/ matching transaction
 *   is not updated again, which blocks simple replays from changing state twice.
 * - A durable processed-event ledger is still recommended for strict replay
 *   protection across processes; see the security audit notes.
 */
class WebhookReceiver(
    private val transactionRepository: TransactionRepository,
    private val externalScope: CoroutineScope
) {
    private val client = OkHttpClient()
    private val scope: CoroutineScope = externalScope
    private val gson = Gson()

    companion object {
        private val TAG = Constants.Tags.WEBHOOK_RECEIVER
    }

    suspend fun setupWebhookListener(webhookUrl: String) {
        // In a real implementation, this would register for webhook events.
        // Deliberately do not log the full URL (may contain tokens).
        Log.d(TAG, "Webhook listener configured")
    }

    /**
     * Secure entry point: verifies the HMAC-SHA256 signature and timestamp,
     * then processes the event.
     */
    fun handleWebhookEventWithHeaders(
        payload: String,
        signature: String?,
        timestamp: String?
    ) {
        val verificationResult = WebhookSecurityUtil.verifyWebhook(
            payload = payload,
            signature = signature,
            timestamp = timestamp
        )

        when (verificationResult) {
            is WebhookSecurityUtil.VerificationResult.Success -> processWebhookEvent(payload)
            is WebhookSecurityUtil.VerificationResult.Error -> {
                Log.w(TAG, "Webhook rejected: ${verificationResult.reason}")
            }
        }
    }

    private fun processWebhookEvent(payload: String) {
        scope.launch {
            try {
                val event = parseWebhookPayload(payload)
                val targetStatus = when (event.eventType) {
                    "payment.success" -> PaymentStatus.COMPLETED
                    "payment.failed" -> PaymentStatus.FAILED
                    "payment.refunded" -> PaymentStatus.REFUNDED
                    else -> {
                        Log.w(TAG, "Unknown webhook event: ${event.eventType}")
                        return@launch
                    }
                }

                val transactionId = event.resolvedTransactionId
                if (transactionId.isNullOrBlank()) {
                    Log.w(TAG, "Webhook event missing transaction ID")
                    return@launch
                }

                val existing = transactionRepository.getTransactionById(transactionId)
                if (existing == null) {
                    Log.e(TAG, "Transaction not found for webhook: $transactionId")
                    return@launch
                }
                if (existing.status == targetStatus) {
                    Log.d(TAG, "Transaction $transactionId already $targetStatus; skipping replay")
                    return@launch
                }

                transactionRepository.updateTransaction(
                    existing.copy(status = targetStatus, updatedAt = Date())
                )
                Log.d(TAG, "Transaction $transactionId updated to $targetStatus")
            } catch (e: Exception) {
                Log.e(TAG, "Error handling webhook: ${e.message}", e)
            }
        }
    }

    private fun parseWebhookPayload(payload: String): WebhookPayload {
        return try {
            gson.fromJson(payload, WebhookPayload::class.java) ?: WebhookPayload()
        } catch (e: JsonSyntaxException) {
            Log.w(TAG, "Malformed webhook payload: ${e.message}")
            WebhookPayload()
        }
    }
}

data class WebhookPayload(
    val event: String? = null,
    val type: String? = null,
    val transactionId: String? = null,
    val id: String? = null
) {
    val eventType: String
        get() = event ?: type ?: ""
    val resolvedTransactionId: String
        get() = transactionId ?: id ?: ""
}