package com.example.iurankomplek.payment

import com.example.iurankomplek.receipt.ReceiptGenerator
import com.example.iurankomplek.transaction.Transaction
import com.example.iurankomplek.transaction.TransactionDao
import com.example.iurankomplek.transaction.TransactionRepository
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import junit.framework.TestCase.assertTrue
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.mockito.Mockito.`when`
import org.mockito.Mockito.mock
import java.math.BigDecimal
import java.util.Date

class PaymentProcessingTest {
    private lateinit var mockPaymentGateway: PaymentGateway
    private lateinit var fakeTransactionDao: FakeTransactionDao
    private lateinit var transactionRepository: TransactionRepository
    private lateinit var receiptGenerator: ReceiptGenerator

    @Before
    fun setup() {
        mockPaymentGateway = mock(PaymentGateway::class.java)
        fakeTransactionDao = FakeTransactionDao()
        transactionRepository = TransactionRepository(mockPaymentGateway, fakeTransactionDao)
        receiptGenerator = ReceiptGenerator()
    }

    @Test
    fun `processPayment successfully processes payment and updates transaction status`() = runBlocking {
        // Arrange
        val request = PaymentRequest(
            amount = BigDecimal("100.00"),
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = PaymentMethod.CREDIT_CARD
        )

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

        // Act
        val result = transactionRepository.processPayment(request)

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(1, fakeTransactionDao.insertCount)
        assertEquals(1, fakeTransactionDao.updateCount)
        assertEquals(PaymentStatus.COMPLETED, fakeTransactionDao.transactions.single().status)
    }

    @Test
    fun `processPayment handles failure and updates transaction status to FAILED`() = runBlocking {
        // Arrange
        val request = PaymentRequest(
            amount = BigDecimal("100.00"),
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = PaymentMethod.CREDIT_CARD
        )

        val exception = Exception("Payment gateway error")
        `when`(mockPaymentGateway.processPayment(request)).thenReturn(Result.failure(exception))

        // Act
        val result = transactionRepository.processPayment(request)

        // Assert
        assertTrue(result.isFailure)
        assertEquals(1, fakeTransactionDao.insertCount)
        assertEquals(1, fakeTransactionDao.updateCount)
        assertEquals(PaymentStatus.FAILED, fakeTransactionDao.transactions.single().status)
    }

    @Test
    fun `receiptGenerator creates proper receipt from transaction`() {
        // Arrange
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

        // Act
        val receipt = receiptGenerator.generateReceipt(transaction)

        // Assert
        assertNotNull(receipt.id)
        assertEquals(transaction.id, receipt.transactionId)
        assertEquals(transaction.userId, receipt.userId)
        assertEquals(transaction.amount, receipt.amount)
        assertTrue(receipt.receiptNumber.startsWith("RCPT-"))
        assertTrue(receipt.qrCode?.startsWith("QR:") ?: false)
    }

    @Test
    fun `payment request is created with correct defaults`() {
        // Arrange & Act
        val request = PaymentRequest(
            amount = BigDecimal("50.00"),
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = PaymentMethod.E_WALLET
        )

        // Assert
        assertEquals(BigDecimal("50.00"), request.amount)
        assertEquals("IDR", request.currency) // Default currency
        assertEquals("Test payment", request.description)
        assertEquals(PaymentMethod.E_WALLET, request.paymentMethod)
        assertTrue(request.metadata.isEmpty())
    }

    @Test
    fun `refundPayment successfully processes refund and updates transaction status`() = runBlocking {
        // Arrange
        val transactionId = "test_transaction_id"
        fakeTransactionDao.transactions.add(
            Transaction(
                id = transactionId,
                userId = "test_user",
                amount = BigDecimal("100.00"),
                currency = "IDR",
                status = PaymentStatus.COMPLETED,
                paymentMethod = PaymentMethod.CREDIT_CARD,
                description = "Original payment",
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

        // Act
        val result = transactionRepository.refundPayment(transactionId, "Test refund")

        // Assert
        assertTrue(result.isSuccess)
        assertEquals(1, fakeTransactionDao.updateCount)
        assertEquals(PaymentStatus.REFUNDED, fakeTransactionDao.transactions.single().status)
    }

    @Test
    fun `refundPayment handles failure gracefully`() = runBlocking {
        // Arrange
        val transactionId = "test_transaction_id"
        val exception = Exception("Refund gateway error")
        `when`(mockPaymentGateway.refundPayment(transactionId)).thenReturn(Result.failure(exception))

        // Act
        val result = transactionRepository.refundPayment(transactionId, "Test refund")

        // Assert
        assertTrue(result.isFailure)
        assertEquals("Refund gateway error", result.exceptionOrNull()?.message)
    }

    private class FakeTransactionDao : TransactionDao {
        val transactions = mutableListOf<Transaction>()
        var insertCount = 0
        var updateCount = 0

        private val allTransactions = MutableStateFlow<List<Transaction>>(emptyList())
        private val userTransactions = MutableStateFlow<List<Transaction>>(emptyList())
        private val statusTransactions = MutableStateFlow<List<Transaction>>(emptyList())

        override fun getAllTransactions(): Flow<List<Transaction>> = allTransactions.asStateFlow()

        override suspend fun getTransactionById(id: String): Transaction? =
            transactions.find { it.id == id }

        override fun getTransactionsByUserId(userId: String): Flow<List<Transaction>> =
            userTransactions.asStateFlow()

        override suspend fun insert(transaction: Transaction) {
            insertCount++
            transactions.removeAll { it.id == transaction.id }
            transactions.add(transaction)
            emitAll()
        }

        override suspend fun insertAll(transactions: List<Transaction>) {
            this.transactions.addAll(transactions)
            emitAll()
        }

        override suspend fun update(transaction: Transaction) {
            updateCount++
            val index = transactions.indexOfFirst { it.id == transaction.id }
            if (index >= 0) {
                transactions[index] = transaction
            } else {
                transactions.add(transaction)
            }
            emitAll()
        }

        override suspend fun delete(transaction: Transaction) {
            transactions.removeAll { it.id == transaction.id }
            emitAll()
        }

        override suspend fun deleteById(id: String) {
            transactions.removeAll { it.id == id }
            emitAll()
        }

        override fun getTransactionsByStatus(status: PaymentStatus): Flow<List<Transaction>> =
            statusTransactions.asStateFlow()

        private fun emitAll() {
            allTransactions.value = transactions.toList()
            userTransactions.value = transactions.toList()
            statusTransactions.value = transactions.toList()
        }
    }
}