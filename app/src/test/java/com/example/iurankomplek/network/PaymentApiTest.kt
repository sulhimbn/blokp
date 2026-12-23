package com.example.iurankomplek.network

import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() {
        val apiService = ApiConfig.getApiService()
        assertNotNull("ApiService should be created", apiService)

        // Verify payment endpoint methods exist on the service interface (no network call)
        val methods = ApiService::class.java.methods.map { it.name }
        assertTrue("initiatePayment endpoint should exist", methods.contains("initiatePayment"))
        assertTrue("getPaymentStatus endpoint should exist", methods.contains("getPaymentStatus"))
        assertTrue("confirmPayment endpoint should exist", methods.contains("confirmPayment"))
    }
}
