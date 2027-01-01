package com.example.iurankomplek.payment

import com.example.iurankomplek.data.repository.TransactionRepository
import com.example.iurankomplek.transaction.Transaction
import com.example.iurankomplek.utils.WebhookSecurityUtil
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.math.BigDecimal
import java.util.Date

class WebhookReceiverTest {

    private lateinit var repository: FakeTransactionRepository
    private lateinit var receiver: WebhookReceiver

    @Before
    fun setUp() {
        WebhookSecurityUtil.setWebhookSecretForTesting("test-webhook-secret-123")
        repository = FakeTransactionRepository()
        receiver = WebhookReceiver(repository, CoroutineScope(Dispatchers.Unconfined))
    }

    @After
    fun tearDown() {
        WebhookSecurityUtil.setWebhookSecretForTesting(null)
    }

    @Test
    fun validPaymentSuccess_updatesTransactionToCompleted() {
        repository.seed(pendingTransaction())

        send(validPayload("payment.success", "txn_123"))

        assertEquals(1, repository.updates.size)
        assertEquals(PaymentStatus.COMPLETED, repository.updates.single().status)
    }

    @Test
    fun invalidSignature_doesNotUpdateTransaction() {
        repository.seed(pendingTransaction())

        val timestamp = System.currentTimeMillis() / 1000
        receiver.handleWebhookEventWithHeaders(
            payload = validPayload("payment.success", "txn_123"),
            signature = "sha256=invalid_signature",
            timestamp = timestamp.toString()
        )

        assertTrue(repository.updates.isEmpty())
    }

    @Test
    fun tamperedPayload_doesNotUpdateTransaction() {
        repository.seed(pendingTransaction())

        val timestamp = System.currentTimeMillis() / 1000
        val original = validPayload("payment.success", "txn_123")
        val signature = WebhookSecurityUtil.generateTestSignature(original, timestamp.toString())
        val tampered = validPayload("payment.failed", "txn_123")

        receiver.handleWebhookEventWithHeaders(tampered, signature, timestamp.toString())

        assertTrue(repository.updates.isEmpty())
    }

    @Test
    fun duplicateReplay_doesNotUpdateAgain() {
        repository.seed(pendingTransaction())
        val payload = validPayload("payment.success", "txn_123")
        val timestamp = System.currentTimeMillis() / 1000
        val signature = WebhookSecurityUtil.generateTestSignature(payload, timestamp.toString())

        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp.toString())
        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp.toString())

        assertEquals(1, repository.updates.size)
        assertEquals(PaymentStatus.COMPLETED, repository.updates.single().status)
    }

    @Test
    fun malformedJson_doesNotUpdateTransaction() {
        repository.seed(pendingTransaction())

        val timestamp = System.currentTimeMillis() / 1000
        val payload = "not-json"
        val signature = WebhookSecurityUtil.generateTestSignature(payload, timestamp.toString())

        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp.toString())

        assertTrue(repository.updates.isEmpty())
    }

    @Test
    fun missingTransactionId_doesNotUpdateTransaction() {
        repository.seed(pendingTransaction())

        val payload = """{"event":"payment.success"}"""
        val timestamp = System.currentTimeMillis() / 1000
        val signature = WebhookSecurityUtil.generateTestSignature(payload, timestamp.toString())

        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp.toString())

        assertTrue(repository.updates.isEmpty())
    }

    @Test
    fun failedEvent_mapsToFailedStatus() {
        repository.seed(pendingTransaction())

        send(validPayload("payment.failed", "txn_123"))

        assertEquals(1, repository.updates.size)
        assertEquals(PaymentStatus.FAILED, repository.updates.single().status)
    }

    private fun validPayload(event: String, transactionId: String) =
        """{"event":"$event","transactionId":"$transactionId"}"""

    private fun send(payload: String) {
        val timestamp = System.currentTimeMillis() / 1000
        val signature = WebhookSecurityUtil.generateTestSignature(payload, timestamp.toString())
        receiver.handleWebhookEventWithHeaders(payload, signature, timestamp.toString())
    }

    private fun pendingTransaction() = Transaction(
        id = "txn_123",
        userId = "user_1",
        amount = BigDecimal("150000"),
        currency = "IDR",
        status = PaymentStatus.PENDING,
        paymentMethod = PaymentMethod.CREDIT_CARD,
        description = "Iuran bulanan",
        createdAt = Date(),
        updatedAt = Date()
    )

    private class FakeTransactionRepository : TransactionRepository {
        val transactions = mutableMapOf<String, Transaction>()
        val updates = mutableListOf<Transaction>()

        fun seed(transaction: Transaction) {
            transactions[transaction.id] = transaction
        }

        override suspend fun initiatePaymentViaApi(
            amount: String,
            description: String,
            customerId: String,
            paymentMethod: String
        ): Result<com.example.iurankomplek.data.api.models.PaymentResponse> {
            return Result.failure(IllegalStateException("Not used in webhook tests"))
        }

        override suspend fun processPayment(request: PaymentRequest): Result<Transaction> {
            return Result.failure(IllegalStateException("Not used in webhook tests"))
        }

        override suspend fun getTransactionById(id: String): Transaction? = transactions[id]

        override fun getTransactionsByUserId(userId: String): Flow<List<Transaction>> =
            flowOf(transactions.values.filter { it.userId == userId })

        override fun getTransactionsByStatus(status: PaymentStatus): Flow<List<Transaction>> =
            flowOf(transactions.values.filter { it.status == status })

        override suspend fun updateTransaction(transaction: Transaction) {
            transactions[transaction.id] = transaction
            updates += transaction
        }

        override suspend fun refundPayment(
            transactionId: String,
            reason: String?
        ): Result<RefundResponse> {
            return Result.failure(IllegalStateException("Not used in webhook tests"))
        }

        override suspend fun deleteTransaction(transaction: Transaction) {
            transactions.remove(transaction.id)
        }
    }
}