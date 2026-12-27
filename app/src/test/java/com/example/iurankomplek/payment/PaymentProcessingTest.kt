package com.example.iurankomplek.payment

import com.example.iurankomplek.receipt.ReceiptGenerator
import com.example.iurankomplek.transaction.Transaction
import com.example.iurankomplek.transaction.TransactionDao
import com.example.iurankomplek.transaction.TransactionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import java.math.BigDecimal
import java.util.Date

class PaymentProcessingTest {
    private lateinit var mockPaymentGateway: PaymentGateway
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var receiptGenerator: ReceiptGenerator

    /** In-memory DAO so suspend functions and state assertions behave deterministically. */
    private class FakeTransactionDao : TransactionDao {
        val stored = mutableListOf<Transaction>()

        override fun getAllTransactions(): Flow<List<Transaction>> = flowOf(stored.toList())

        override suspend fun getTransactionById(id: String): Transaction? =
            stored.find { it.id == id }

        override fun getTransactionsByUserId(userId: String): Flow<List<Transaction>> =
            flowOf(stored.filter { it.userId == userId })

        override suspend fun insert(transaction: Transaction) {
            stored.removeAll { it.id == transaction.id }
            stored.add(transaction)
        }

        override suspend fun insertAll(transactions: List<Transaction>) {
            transactions.forEach { insert(it) }
        }

        override suspend fun update(transaction: Transaction) {
            val index = stored.indexOfFirst { it.id == transaction.id }
            if (index >= 0) stored[index] = transaction else stored.add(transaction)
        }

        override suspend fun delete(transaction: Transaction) {
            stored.removeAll { it.id == transaction.id }
        }

        override suspend fun deleteById(id: String) {
            stored.removeAll { it.id == id }
        }

        override fun getTransactionsByStatus(
            status: com.example.iurankomplek.payment.PaymentStatus
        ): Flow<List<Transaction>> = flowOf(stored.filter { it.status == status })
    }

    private lateinit var fakeDao: FakeTransactionDao

    @Before
    fun setup() {
        mockPaymentGateway = mock(PaymentGateway::class.java)
        fakeDao = FakeTransactionDao()
        transactionRepository = TransactionRepository(mockPaymentGateway, fakeDao)
        receiptGenerator = ReceiptGenerator()
    }

    private fun sampleRequest(): PaymentRequest = PaymentRequest(
        amount = BigDecimal("100.00"),
        description = "Test payment",
        customerId = "test_user",
        paymentMethod = PaymentMethod.CREDIT_CARD
    )

    @Test
    fun `processPayment successfully processes payment and updates transaction status`() = runBlocking {
        val request = sampleRequest()
        val mockResponse = PaymentResponse(
            transactionId = "test_transaction_id",
            status = PaymentStatus.COMPLETED,
            paymentMethod = PaymentMethod.CREDIT_CARD,
            amount = BigDecimal("100.00"),
            currency = "IDR",
            transactionTime = System.currentTimeMillis(),
            referenceNumber = "ref123"
        )
        `when`(mockPaymentGateway.processPayment(request)).thenReturn(Result.success(mockResponse))

        val result = transactionRepository.processPayment(request)

        assertTrue(result.isSuccess)
        val transaction = result.getOrNull()
        assertNotNull(transaction)
        assertEquals(PaymentStatus.COMPLETED, transaction!!.status)
        assertEquals("test_user", transaction.userId)
        assertEquals(BigDecimal("100.00"), transaction.amount)
        // The transaction id is generated client-side (UUID).
        assertNotNull(transaction.id)
        assertTrue(transaction.id.isNotEmpty())
    }

    @Test
    fun `processPayment handles failure and updates transaction status to FAILED`() = runBlocking {
        val request = sampleRequest()
        val exception = Exception("Payment gateway error")
        `when`(mockPaymentGateway.processPayment(request)).thenReturn(Result.failure(exception))

        val result = transactionRepository.processPayment(request)

        assertTrue(result.isFailure)
        assertEquals("Payment gateway error", result.exceptionOrNull()?.message)
        // The transaction is still persisted, marked as failed.
        assertEquals(1, fakeDao.stored.size)
        assertEquals(PaymentStatus.FAILED, fakeDao.stored[0].status)
    }

    @Test
    fun `processPayment rejects invalid requests without calling gateway`() = runBlocking {
        val zeroAmount = sampleRequest().copy(amount = BigDecimal.ZERO)
        val blankDescription = sampleRequest().copy(description = "   ")
        val blankCustomer = sampleRequest().copy(customerId = "")

        assertTrue(transactionRepository.processPayment(zeroAmount).isFailure)
        assertTrue(transactionRepository.processPayment(blankDescription).isFailure)
        assertTrue(transactionRepository.processPayment(blankCustomer).isFailure)
        assertEquals(0, fakeDao.stored.size)
    }

    @Test
    fun `receiptGenerator creates proper receipt from transaction`() {
        val transaction = Transaction(
            id = "test_transaction_id",
            userId = "test_user",
            amount = BigDecimal("100.00"),
            currency = "IDR",
            status = PaymentStatus.COMPLETED,
            paymentMethod = PaymentMethod.BANK_TRANSFER,
            description = "Test transaction",
            createdAt = Date(),
            updatedAt = Date()
        )

        val receipt = receiptGenerator.generateReceipt(transaction)

        assertNotNull(receipt.id)
        assertEquals(transaction.id, receipt.transactionId)
        assertEquals(transaction.userId, receipt.userId)
        assertEquals(transaction.amount, receipt.amount)
        assertTrue(receipt.receiptNumber.startsWith("RCPT-"))
        assertTrue(receipt.qrCode?.startsWith("QR:") ?: false)
    }

    @Test
    fun `payment request is created with correct defaults`() {
        val request = PaymentRequest(
            amount = BigDecimal("50.00"),
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = PaymentMethod.E_WALLET
        )

        assertEquals(BigDecimal("50.00"), request.amount)
        assertEquals("IDR", request.currency)
        assertEquals("Test payment", request.description)
        assertEquals(PaymentMethod.E_WALLET, request.paymentMethod)
        assertTrue(request.metadata.isEmpty())
    }

    @Test
    fun `refundPayment successfully processes refund and updates transaction status`() = runBlocking {
        val transactionId = "test_transaction_id"
        // Seed the stored transaction so the refund can update it.
        fakeDao.insert(
            Transaction(
                id = transactionId,
                userId = "test_user",
                amount = BigDecimal("100.00"),
                currency = "IDR",
                status = PaymentStatus.COMPLETED,
                paymentMethod = PaymentMethod.CREDIT_CARD,
                description = "Test transaction",
                createdAt = Date(),
                updatedAt = Date()
            )
        )
        val mockResponse = RefundResponse(
            refundId = "test_refund_id",
            transactionId = transactionId,
            amount = BigDecimal("100.00"),
            status = RefundStatus.COMPLETED,
            refundTime = System.currentTimeMillis(),
            reason = "Test refund"
        )

        `when`(mockPaymentGateway.refundPayment(transactionId)).thenReturn(Result.success(mockResponse))

        val result = transactionRepository.refundPayment(transactionId, "Test refund")

        assertTrue(result.isSuccess)
        assertEquals("test_refund_id", result.getOrNull()?.refundId)
        val updated = fakeDao.stored.first { it.id == transactionId }
        assertEquals(PaymentStatus.REFUNDED, updated.status)
    }

    @Test
    fun `refundPayment handles failure gracefully`() = runBlocking {
        val transactionId = "test_transaction_id"
        val exception = Exception("Refund gateway error")
        `when`(mockPaymentGateway.refundPayment(transactionId)).thenReturn(Result.failure(exception))

        val result = transactionRepository.refundPayment(transactionId, "Test refund")

        assertTrue(result.isFailure)
        assertEquals("Refund gateway error", result.exceptionOrNull()?.message)
    }
}