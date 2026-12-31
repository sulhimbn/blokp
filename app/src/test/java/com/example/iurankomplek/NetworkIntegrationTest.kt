package com.example.iurankomplek

import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import org.junit.Test
import org.junit.Assert.assertNotNull

/**
 * Smoke tests for the network integration layer.
 * MockWebServer-based integration coverage lives in ApiIntegrationTest.
 */
class NetworkIntegrationTest {

    @Test
    fun `real ApiConfig service should handle successful responses`() {
        // This test uses the actual ApiConfig to ensure it's properly configured.
        // Just getting the service shouldn't throw an exception under normal conditions.
        try {
            val apiService = ApiConfig.getApiService()
            assertNotNull("ApiService should not be null", apiService)
        } catch (e: Exception) {
            org.junit.Assert.fail("ApiConfig.getApiService() should not throw an exception: ${e.message}")
        }
    }
}
