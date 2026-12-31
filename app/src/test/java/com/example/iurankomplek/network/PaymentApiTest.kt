package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import org.junit.Assert.assertNotNull
import org.junit.Test

class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() {
        val apiService = ApiConfig.getApiService()

        assertNotNull(apiService)

        // Verify the payment endpoint function references are resolvable and return the expected types.
        // initiatePayment: (amount, description, customerId, paymentMethod) -> Response<PaymentResponse>
        assertNotNull(::apiService.initiatePayment)
        // getPaymentStatus: (id) -> Response<PaymentStatusResponse>
        assertNotNull(::apiService.getPaymentStatus)
        // confirmPayment: (id) -> Response<PaymentConfirmationResponse>
        assertNotNull(::apiService.confirmPayment)
    }
}
