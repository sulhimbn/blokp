package com.example.iurankomplek.receipt

import com.example.iurankomplek.transaction.Transaction
import java.math.BigDecimal
import java.util.Calendar
import java.util.Date
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID
import javax.inject.Inject

class ReceiptGenerator @Inject constructor() {
    fun generateReceipt(transaction: Transaction): Receipt {
        val receiptNumber = generateReceiptNumber()
        val qrCode = generateQRCode(transaction.id)
        
        return Receipt(
            id = UUID.randomUUID().toString(),
            transactionId = transaction.id,
            userId = transaction.userId,
            amount = transaction.amount,
            description = transaction.description,
            paymentMethod = transaction.paymentMethod.name,
            transactionDate = transaction.createdAt,
            receiptNumber = receiptNumber,
            qrCode = qrCode
        )
    }
    
    private fun generateReceiptNumber(): String {
        val date = SimpleDateFormat("yyyyMMdd", Locale.getDefault()).format(Calendar.getInstance().time)
        val random = 1000 + SecureRandom().nextInt(9000)
        return "RCPT-$date-$random"
    }
    
    private fun generateQRCode(transactionId: String): String {
        // This would be a real QR code generator in production
        // For now, we return a string representation
        return "QR:$transactionId"
    }
}