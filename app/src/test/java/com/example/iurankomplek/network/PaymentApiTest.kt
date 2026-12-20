package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PaymentApiTest {
    @Test
    fun `api service should expose payment endpoints`() {
        // Verify the service is created and the payment endpoint methods exist
        // without invoking them (they would hit the live API).
        val apiService = ApiConfig.getApiService()
        assertNotNull("ApiService should be created", apiService)

        val methods = apiService::class.java.declaredMethods.map { it.name }.toSet()
        assertTrue("initiatePayment endpoint should exist", "initiatePayment" in methods)
        assertTrue("getPaymentStatus endpoint should exist", "getPaymentStatus" in methods)
        assertTrue("confirmPayment endpoint should exist", "confirmPayment" in methods)
    }
}
