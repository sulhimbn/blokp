package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.assertNotNull

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() = runTest {
        val apiService = ApiConfig.getApiService()
        
        // Test that the payment endpoints exist and return the correct types
        val initiatePaymentCall: retrofit2.Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertNotNull(initiatePaymentCall)
        
        val getPaymentStatusCall: retrofit2.Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertNotNull(getPaymentStatusCall)
        
        val confirmPaymentCall: retrofit2.Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertNotNull(confirmPaymentCall)
    }
}