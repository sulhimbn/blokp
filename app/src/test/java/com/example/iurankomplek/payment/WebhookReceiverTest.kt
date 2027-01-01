package com.example.iurankomplek.payment

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.repository.TransactionRepository
import com.example.iurankomplek.transaction.Transaction
import com.example.iurankomplek.utils.WebhookSecurityUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.math.BigDecimal
import java.util.Date

/**
 * Pen-test regression tests for the webhook receiver:
 *  - valid HMAC signatures are processed and the transaction status updated
 *  - tampered/unsigned payloads are rejected without side effects
 *  - malformed JSON does not crash the receiver
 *  - nested transaction ids inside the data object are extracted
 */
class WebhookReceiverTest {

    private val dispatcher = UnconfinedTestDispatcher()
    private val scope = CoroutineScope(dispatcher)

    private class FakeTransactionRepository(
        private val existing: Transaction?
    ) : TransactionRepository {
        var updated: Transaction? = null
        var updateCount = 0

        override suspend fun initiatePaymentViaApi(
            amount: String,
            description: String,
            customerId: String,
            paymentMethod: String
        ): Result<PaymentResponse> = Result.failure(Exception("not used"))

        override suspend fun processPayment(request: PaymentRequest): Result<Transaction> =
            Result.failure(Exception("not used"))

        override suspend fun getTransactionById(id: String): Transaction? = existing

        override fun getTransactionsByUserId(userId: String): Flow<List<Transaction>> = flowOf(emptyList())

        override fun getTransactionsByStatus(status: PaymentStatus): Flow<List<Transaction>> = flowOf(emptyList())

        override suspend fun updateTransaction(transaction: Transaction) {
            updated = transaction
            updateCount++
        }

        override suspend fun refundPayment(transactionId: String, reason: String?): Result<RefundResponse> =
            Result.failure(Exception("not used"))

        override suspend fun deleteTransaction(transaction: Transaction) = Unit
    }

    private fun pendingTransaction(id: String) = Transaction(
        id = id,
        userId = "user-1",
        amount = BigDecimal("10000"),
        currency = "IDR",
        status = PaymentStatus.PENDING,
        paymentMethod = PaymentMethod.CREDIT_CARD,
        description = "Iuran test",
        createdAt = Date(0),
        updatedAt = Date(0)
    )

    private fun signedRequest(payload: String): Pair<String, String> {
        val timestamp = (System.currentTimeMillis() / 1000).toString()
        val signature = WebhookSecurityUtil.generateTestSignature(payload, timestamp)
        return signature to timestamp
    }

    @Test
    fun `valid payment success signature updates transaction to completed`() {
        val repo = FakeTransactionRepository(pendingTransaction("txn_123"))
        val receiver = WebhookReceiver(repo, scope)
        val payload = """{"event":"payment.success","transactionId":"txn_123"}"""
        val (signature, timestamp) = signedRequest(payload)

        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, repo.updateCount)
        assertEquals(PaymentStatus.COMPLETED, repo.updated?.status)
        assertEquals("txn_123", repo.updated?.id)
    }

    @Test
    fun `tampered payload with valid signature is rejected`() {
        val repo = FakeTransactionRepository(pendingTransaction("txn_123"))
        val receiver = WebhookReceiver(repo, scope)
        val payload = """{"event":"payment.success","transactionId":"txn_123"}"""
        val (signature, timestamp) = signedRequest(payload)

        // Flip a character in the payload; the HMAC no longer matches.
        val tampered = payload.replace("txn_123", "txn_999")
        receiver.handleWebhookEventWithHeaders(tampered, signature, timestamp)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, repo.updateCount)
        assertNull(repo.updated)
    }

    @Test
    fun `missing signature is rejected`() {
        val repo = FakeTransactionRepository(pendingTransaction("txn_123"))
        val receiver = WebhookReceiver(repo, scope)
        val payload = """{"event":"payment.success","transactionId":"txn_123"}"""

        receiver.handleWebhookEventWithHeaders(payload, null, "1700000000")
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, repo.updateCount)
        assertNull(repo.updated)
    }

    @Test
    fun `malformed payload with valid signature does not crash and updates nothing`() {
        val repo = FakeTransactionRepository(pendingTransaction("txn_123"))
        val receiver = WebhookReceiver(repo, scope)
        val payload = """not json at all"""
        val (signature, timestamp) = signedRequest(payload)

        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(0, repo.updateCount)
        assertNull(repo.updated)
    }

    @Test
    fun `transaction id nested in data object is extracted`() {
        val repo = FakeTransactionRepository(pendingTransaction("txn_456"))
        val receiver = WebhookReceiver(repo, scope)
        val payload = """{"event":"payment.failed","data":{"transactionId":"txn_456"}}"""
        val (signature, timestamp) = signedRequest(payload)

        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp)
        dispatcher.scheduler.advanceUntilIdle()

        assertEquals(1, repo.updateCount)
        assertEquals(PaymentStatus.FAILED, repo.updated?.status)
        assertTrue(repo.updated?.id == "txn_456")
    }
}