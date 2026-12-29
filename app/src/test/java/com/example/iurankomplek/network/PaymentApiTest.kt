package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Test

class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() = runBlocking {
        val apiService = ApiConfig.getApiService()

        // Test that the payment endpoints exist and return the correct types
        val initiatePayment = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertNotNull(initiatePayment)

        val getPaymentStatus = apiService.getPaymentStatus("test_id")
        assertNotNull(getPaymentStatus)

        val confirmPayment = apiService.confirmPayment("test_id")
        assertNotNull(confirmPayment)
    }
}
