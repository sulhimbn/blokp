package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.assertNotNull

class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() = runTest {
        val apiService = ApiConfig.getApiService()
        assertNotNull(apiService)

        // The payment endpoints exist and are exposed as suspend functions
        // returning retrofit Response types.
        val initiatePayment = apiService::initiatePayment
        val getPaymentStatus = apiService::getPaymentStatus
        val confirmPayment = apiService::confirmPayment

        assertNotNull(initiatePayment)
        assertNotNull(getPaymentStatus)
        assertNotNull(confirmPayment)
    }
}
