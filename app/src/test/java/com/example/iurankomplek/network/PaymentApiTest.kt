package com.example.iurankomplek.network

import org.junit.Test
import org.junit.Assert.assertNotNull

class PaymentApiTest {
    @Test
    fun `api service should expose payment endpoints`() {
        // The API service should be creatable without throwing in a unit-test environment.
        val apiService = ApiConfig.getApiService()
        assertNotNull(apiService)
    }
}
