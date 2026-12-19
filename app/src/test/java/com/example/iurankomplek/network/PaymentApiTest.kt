package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.assertNotNull
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() = runTest {
        val apiService = ApiConfig.getApiService()

        // Test that the payment endpoints exist and return the correct types
        val initiatePaymentResponse: Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertNotNull(initiatePaymentResponse)

        val getPaymentStatusResponse: Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertNotNull(getPaymentStatusResponse)

        val confirmPaymentResponse: Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertNotNull(confirmPaymentResponse)
    }
}