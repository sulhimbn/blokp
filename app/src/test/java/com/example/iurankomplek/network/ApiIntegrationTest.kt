package com.example.iurankomplek.network

import org.junit.Test
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue

class ApiIntegrationTest {
    @Test
    fun `api service should be created without throwing`() {
        val apiService = ApiConfig.getApiService()
        assertNotNull("ApiService instance should be created", apiService)
        assertTrue("ApiService should be an instance of ApiService", apiService is ApiService)
    }

    @Test
    fun `api service should expose user and financial endpoints`() {
        val endpointNames = ApiService::class.java.declaredMethods.map { it.name }.toSet()
        assertTrue("getUsers endpoint should exist", endpointNames.contains("getUsers"))
        assertTrue("getPemanfaatan endpoint should exist", endpointNames.contains("getPemanfaatan"))
    }
}
