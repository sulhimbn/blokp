package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import org.junit.Test
import org.junit.Assert.assertNotNull

class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() {
        val apiService = ApiConfig.getApiService()

        // Verify the payment endpoints exist on the service
        assertNotNull(apiService::initiatePayment)
        assertNotNull(apiService::getPaymentStatus)
        assertNotNull(apiService::confirmPayment)
    }
}
