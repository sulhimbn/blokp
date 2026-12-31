package com.example.iurankomplek.transaction

import com.example.iurankomplek.data.repository.TransactionRepository as TransactionRepositoryInterface
import com.example.iurankomplek.payment.PaymentGateway
import com.example.iurankomplek.payment.PaymentRequest
import com.example.iurankomplek.payment.PaymentStatus
import com.example.iurankomplek.payment.RefundResponse
import com.example.iurankomplek.payment.toApiPaymentResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import kotlinx.coroutines.flow.Flow
import java.math.BigDecimal
import java.util.Calendar
import javax.inject.Inject

class TransactionRepository @Inject constructor(
    private val paymentGateway: PaymentGateway,
    private val transactionDao: TransactionDao
) : TransactionRepositoryInterface {
    
    override suspend fun initiatePaymentViaApi(
        amount: String,
        description: String,
        customerId: String,
        paymentMethod: String
    ): Result<PaymentResponse> {
        return try {
            val response = paymentGateway.processPayment(
                PaymentRequest(
                    amount = java.math.BigDecimal(amount),
                    description = description,
                    customerId = customerId,
                    paymentMethod = when (paymentMethod) {
                        "CREDIT_CARD" -> com.example.iurankomplek.payment.PaymentMethod.CREDIT_CARD
                        "BANK_TRANSFER" -> com.example.iurankomplek.payment.PaymentMethod.BANK_TRANSFER
                        "E_WALLET" -> com.example.iurankomplek.payment.PaymentMethod.E_WALLET
                        "VIRTUAL_ACCOUNT" -> com.example.iurankomplek.payment.PaymentMethod.VIRTUAL_ACCOUNT
                        else -> com.example.iurankomplek.payment.PaymentMethod.CREDIT_CARD
                    }
                )
            )
            response.mapCatching { it.toApiPaymentResponse() }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun processPayment(request: PaymentRequest): Result<Transaction> {
        // Validate payment request before processing
        if (request.amount <= BigDecimal.ZERO) {
            return Result.failure(IllegalArgumentException("Amount must be greater than zero"))
        }
        if (request.description.isBlank()) {
            return Result.failure(IllegalArgumentException("Description cannot be blank"))
        }
        if (request.customerId.isBlank()) {
            return Result.failure(IllegalArgumentException("Customer ID cannot be blank"))
        }
        
        return try {
            val transaction = Transaction.create(request)
            transactionDao.insert(transaction)

            val paymentResult = try {
                paymentGateway.processPayment(request)
            } catch (e: Exception) {
                // Gateway threw - mark transaction as FAILED instead of leaving it stuck in PENDING
                val failedTransaction = transaction.copy(
                    status = PaymentStatus.FAILED,
                    updatedAt = Calendar.getInstance().time
                )
                transactionDao.update(failedTransaction)
                Result.failure(e)
            }

            paymentResult.fold(
                onSuccess = { response ->
                    val updatedTransaction = transaction.copy(
                        status = PaymentStatus.COMPLETED,
                        updatedAt = Calendar.getInstance().time
                    )
                    transactionDao.update(updatedTransaction)
                },
                onFailure = { error ->
                    val failedTransaction = transaction.copy(
                        status = PaymentStatus.FAILED,
                        updatedAt = Calendar.getInstance().time
                    )
                    transactionDao.update(failedTransaction)
                }
            )

            paymentResult.map { transaction }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTransactionById(id: String): Transaction? {
        return transactionDao.getTransactionById(id)
    }

    override fun getTransactionsByUserId(userId: String): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByUserId(userId)
    }

    override fun getTransactionsByStatus(status: PaymentStatus): Flow<List<Transaction>> {
        return transactionDao.getTransactionsByStatus(status)
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        transactionDao.update(transaction)
    }

    override suspend fun refundPayment(transactionId: String, reason: String?): Result<RefundResponse> {
        return try {
            val refundResult = paymentGateway.refundPayment(transactionId)
            
            refundResult.onSuccess { response ->
                val originalTransaction = getTransactionById(transactionId)
                if (originalTransaction != null) {
                    val refundedTransaction = originalTransaction.copy(
                        status = PaymentStatus.REFUNDED,
                        updatedAt = Calendar.getInstance().time
                    )
                    transactionDao.update(refundedTransaction)
                }
            }
            
            refundResult
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        transactionDao.delete(transaction)
    }
}
