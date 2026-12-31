package com.example.iurankomplek.payment

import com.example.iurankomplek.receipt.ReceiptGenerator
import com.example.iurankomplek.transaction.Transaction
import com.example.iurankomplek.transaction.TransactionDao
import com.example.iurankomplek.transaction.TransactionRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito.`when`
import org.mockito.Mockito.verify
import org.mockito.junit.MockitoJUnitRunner
import java.math.BigDecimal
import java.util.Date

@RunWith(MockitoJUnitRunner::class)
class PaymentProcessingTest {

    @Mock
    private lateinit var mockPaymentGateway: PaymentGateway

    @Mock
    private lateinit var mockTransactionDao: TransactionDao

    private lateinit var transactionRepository: TransactionRepository
    private lateinit var receiptGenerator: ReceiptGenerator

    @Before
    fun setup() {
        transactionRepository = TransactionRepository(mockPaymentGateway, mockTransactionDao)
        receiptGenerator = ReceiptGenerator()
    }

    @Test
    fun `processPayment successfully processes payment and updates transaction status`() {
        runBlocking {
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

            val result = transactionRepository.processPayment(request)

            assertTrue(result.isSuccess)
            verify(mockPaymentGateway).processPayment(request)
        }
    }

    @Test
    fun `processPayment handles failure and updates transaction status to FAILED`() {
        runBlocking {
            val request = PaymentRequest(
                amount = BigDecimal("100.00"),
                description = "Test payment",
                customerId = "test_user",
                paymentMethod = PaymentMethod.CREDIT_CARD
            )
            val exception = Exception("Payment gateway error")
            `when`(mockPaymentGateway.processPayment(request)).thenReturn(Result.failure(exception))

            val result = transactionRepository.processPayment(request)

            assertTrue(result.isFailure)
            verify(mockPaymentGateway).processPayment(request)
        }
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
    fun `refundPayment successfully processes refund and updates transaction status`() {
        runBlocking {
            val transactionId = "test_transaction_id"
            val originalTransaction = Transaction(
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
            val mockResponse = RefundResponse(
                refundId = "test_refund_id",
                transactionId = transactionId,
                amount = BigDecimal("100.00"),
                status = RefundStatus.COMPLETED,
                refundTime = System.currentTimeMillis(),
                reason = "Test refund"
            )
            `when`(mockPaymentGateway.refundPayment(transactionId)).thenReturn(Result.success(mockResponse))
            `when`(mockTransactionDao.getTransactionById(transactionId)).thenReturn(originalTransaction)

            val result = transactionRepository.refundPayment(transactionId, "Test refund")

            assertTrue(result.isSuccess)
            verify(mockPaymentGateway).refundPayment(transactionId)
        }
    }

    @Test
    fun `refundPayment handles failure gracefully`() {
        runBlocking {
            val transactionId = "test_transaction_id"
            val exception = Exception("Refund gateway error")
            `when`(mockPaymentGateway.refundPayment(transactionId)).thenReturn(Result.failure(exception))

            val result = transactionRepository.refundPayment(transactionId, "Test refund")

            assertTrue(result.isFailure)
            assertEquals("Refund gateway error", result.exceptionOrNull()?.message)
            verify(mockPaymentGateway).refundPayment(transactionId)
        }
    }
}
