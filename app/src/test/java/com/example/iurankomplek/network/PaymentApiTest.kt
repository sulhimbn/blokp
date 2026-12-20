package com.example.iurankomplek.network

import org.junit.Test
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

class PaymentApiTest {
    @Test
    fun `api service should expose payment endpoints`() {
        val apiService = ApiConfig.getApiService()
        assertNotNull("ApiService instance should be created", apiService)
        assertTrue("ApiService should be an instance of ApiService", apiService is ApiService)

        // Verify the payment endpoint methods are declared on the service interface.
        // These are suspend functions and are not invoked here because ApiConfig's base URL
        // is hardcoded to the production/mock host, which is not reachable from unit tests.
        val endpointNames = ApiService::class.java.declaredMethods.map { it.name }.toSet()
        assertTrue("initiatePayment endpoint should exist", endpointNames.contains("initiatePayment"))
        assertTrue("getPaymentStatus endpoint should exist", endpointNames.contains("getPaymentStatus"))
        assertTrue("confirmPayment endpoint should exist", endpointNames.contains("confirmPayment"))
    }
}
