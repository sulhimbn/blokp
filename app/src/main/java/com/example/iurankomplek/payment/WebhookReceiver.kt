package com.example.iurankomplek.payment

import android.util.Log
import com.google.gson.JsonParser
import com.example.iurankomplek.data.repository.TransactionRepository
import com.example.iurankomplek.utils.Constants
import com.example.iurankomplek.utils.WebhookSecurityUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient

/**
 * Webhook receiver for handling payment events.
 *
 * @param transactionRepository Repository for transaction operations
 * @param externalScope CoroutineScope for coroutine operations - must be lifecycle-aware.
 *                      This parameter is REQUIRED - callers MUST provide a proper scope to avoid memory leaks.
 */
class WebhookReceiver(
    private val transactionRepository: TransactionRepository,
    private val externalScope: CoroutineScope
) {
    private val client = OkHttpClient()
    private val scope: CoroutineScope = externalScope

    companion object {
        private val TAG = Constants.Tags.WEBHOOK_RECEIVER
    }

    suspend fun setupWebhookListener(webhookUrl: String) {
        // In a real implementation, this would register for webhook events
        // For now, we'll just log that we're ready to receive webhooks
        Log.d(TAG, "Webhook listener setup for URL: $webhookUrl")
    }

    /**
     * Handle webhook event with security verification.
     * This is the secure entry point that validates signature and timestamp.
     * 
     * @param payload The raw webhook payload body
     * @param signature The signature from X-Webhook-Signature header
     * @param timestamp The timestamp from X-Webhook-Timestamp header (Unix timestamp in seconds)
     */
    fun handleWebhookEventWithHeaders(
        payload: String,
        signature: String?,
        timestamp: String?
    ) {
        // First, verify the webhook signature and timestamp
        val verificationResult = WebhookSecurityUtil.verifyWebhook(
            payload = payload,
            signature = signature,
            timestamp = timestamp
        )

        when (verificationResult) {
            is WebhookSecurityUtil.VerificationResult.Success -> {
                // Signature verified - process the webhook
                processWebhookEvent(payload)
            }
            is WebhookSecurityUtil.VerificationResult.Error -> {
                // Verification failed - reject the webhook
                Log.w(TAG, "Webhook rejected: ${verificationResult.reason}")
            }
        }
    }

    /**
     * Internal method to process webhook event after verification.
     */
    private fun processWebhookEvent(payload: String) {
        scope.launch {
            try {
                // Parse the webhook payload (simplified for this example)
                val event = parseWebhookPayload(payload)

                when (event.eventType) {
                    "payment.success" -> {
                        updateTransactionStatus(event.transactionId, PaymentStatus.COMPLETED)
                    }
                    "payment.failed" -> {
                        updateTransactionStatus(event.transactionId, PaymentStatus.FAILED)
                    }
                    "payment.refunded" -> {
                        updateTransactionStatus(event.transactionId, PaymentStatus.REFUNDED)
                    }
                    else -> {
                        Log.d(TAG, "Unknown webhook event: ${event.eventType}")
                    }
                }
            } catch (e: Exception) {
                Log.e(TAG, "Error handling webhook: ${e.message}", e)
            }
        }
    }

    private suspend fun updateTransactionStatus(transactionId: String, status: PaymentStatus) {
        try {
            val transaction = transactionRepository.getTransactionById(transactionId)
            if (transaction != null) {
                val updatedTransaction = transaction.copy(
                    status = status,
                    // In a real implementation, updatedAt would be current timestamp
                )
                transactionRepository.updateTransaction(updatedTransaction)
                Log.d(TAG, "Transaction $transactionId updated to status: $status")
            } else {
                Log.e(TAG, "Transaction not found: $transactionId")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error updating transaction status: ${e.message}", e)
        }
    }

    private fun parseWebhookPayload(payload: String): WebhookEvent {
        return try {
            val root = JsonParser.parseString(payload).asJsonObject
            val eventType = root.get("event")?.takeIf { !it.isJsonNull }?.asString
                ?: root.get("type")?.takeIf { !it.isJsonNull }?.asString
                ?: "unknown"
            val transactionId = root.get("transactionId")?.takeIf { !it.isJsonNull }?.asString
                ?: root.get("transaction_id")?.takeIf { !it.isJsonNull }?.asString
                ?: root.getAsJsonObject("data")?.get("transactionId")?.takeIf { !it.isJsonNull }?.asString
                ?: ""
            WebhookEvent(eventType = eventType, transactionId = transactionId)
        } catch (e: Exception) {
            Log.w(TAG, "Malformed webhook payload: ${e.message}")
            WebhookEvent(eventType = "unknown", transactionId = "")
        }
    }
}

data class WebhookEvent(
    val eventType: String,
    val transactionId: String
)
