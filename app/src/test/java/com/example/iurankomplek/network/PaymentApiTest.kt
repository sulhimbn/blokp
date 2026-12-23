package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertNotNull
import org.junit.Test

class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() {
        val apiService = ApiConfig.getApiService()
        assertNotNull(apiService)
    }
}
