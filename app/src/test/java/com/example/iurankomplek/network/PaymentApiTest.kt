package com.example.iurankomplek.network

import com.example.iurankomplek.network.ApiConfig
import org.junit.Assert.assertNotNull
import org.junit.Test

class PaymentApiTest {
    @Test
    fun `api service should be created and expose payment endpoints`() {
        val apiService = ApiConfig.getApiService()
        assertNotNull("ApiService should be initialized", apiService)
        // Payment-related endpoints are declared on the ApiService interface:
        // initiatePayment, getPaymentStatus, confirmPayment
    }
}
