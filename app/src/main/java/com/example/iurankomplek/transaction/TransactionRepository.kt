package com.example.iurankomplek.transaction

import com.example.iurankomplek.data.repository.TransactionRepository as TransactionRepositoryInterface
import com.example.iurankomplek.payment.PaymentGateway
import com.example.iurankomplek.payment.PaymentRequest
import com.example.iurankomplek.payment.PaymentStatus
import com.example.iurankomplek.payment.RefundResponse
import com.example.iurankomplek.payment.toApiPaymentResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import java.math.BigDecimal
import java.util.Calendar
import java.util.concurrent.ConcurrentHashMap

class TransactionRepository constructor(
    private val paymentGateway: PaymentGateway
) : TransactionRepositoryInterface {

    private val transactions = ConcurrentHashMap<String, Transaction>()

    private fun emitTransactions() {}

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
            transactions[transaction.id] = transaction
            emitTransactions()

            val paymentResult = paymentGateway.processPayment(request)
            paymentResult.onSuccess { response ->
                val updatedTransaction = transaction.copy(
                    status = PaymentStatus.COMPLETED,
                    updatedAt = Calendar.getInstance().time
                )
                transactions[updatedTransaction.id] = updatedTransaction
                emitTransactions()
            }.onFailure { error ->
                val failedTransaction = transaction.copy(
                    status = PaymentStatus.FAILED,
                    updatedAt = Calendar.getInstance().time
                )
                transactions[failedTransaction.id] = failedTransaction
                emitTransactions()
            }

            paymentResult.map { transaction }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getTransactionById(id: String): Transaction? {
        return transactions[id]
    }

    override fun getTransactionsByUserId(userId: String): Flow<List<Transaction>> {
        return flowOf(
            transactions.values.asSequence()
                .filter { it.userId == userId }
                .toList()
        )
    }

    override fun getTransactionsByStatus(status: PaymentStatus): Flow<List<Transaction>> {
        return flowOf(
            transactions.values.asSequence()
                .filter { it.status == status }
                .toList()
        )
    }

    override suspend fun updateTransaction(transaction: Transaction) {
        transactions[transaction.id] = transaction
        emitTransactions()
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
                    transactions[refundedTransaction.id] = refundedTransaction
                    emitTransactions()
                }
            }

            refundResult
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteTransaction(transaction: Transaction) {
        transactions.remove(transaction.id)
        emitTransactions()
    }
}
