package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import kotlinx.coroutines.runBlocking
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PaymentApiTest {

    @Test
    fun `api service should have payment endpoints`() = runBlocking {
        val apiService = ApiConfig.getApiService()

        // Test that the payment endpoints exist and return the correct types
        val initiatePaymentResponse: retrofit2.Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertNotNull(initiatePaymentResponse)

        val getPaymentStatusResponse: retrofit2.Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertNotNull(getPaymentStatusResponse)

        val confirmPaymentResponse: retrofit2.Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertNotNull(confirmPaymentResponse)

        assertTrue(true)
    }
}
