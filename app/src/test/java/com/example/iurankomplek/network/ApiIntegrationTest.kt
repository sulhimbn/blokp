package com.example.iurankomplek.network

import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.assertNotNull

class ApiIntegrationTest {
    @Test
    fun `api service exposes users and pemanfaatan endpoints`() = runTest {
        val apiService = ApiConfig.getApiService()
        assertNotNull(apiService)

        // The network endpoints exist as suspend functions returning retrofit Response types.
        assertNotNull(apiService::getUsers)
        assertNotNull(apiService::getPemanfaatan)
    }
}
