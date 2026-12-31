package com.example.iurankomplek.network

import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Verifies the payment endpoints are present, correctly typed, and reachable
 * through Retrofit against a local mock server (no production traffic).
 */
class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        apiService = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `api service should have payment endpoints`() {
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setBody("{}"))

        val initiatePayment = runBlocking {
            apiService.initiatePayment(
                amount = "10000",
                description = "Test payment",
                customerId = "test_user",
                paymentMethod = "CREDIT_CARD"
            )
        }
        assertNotNull(initiatePayment)
        assertTrue(initiatePayment.isSuccessful)

        val getPaymentStatus = runBlocking { apiService.getPaymentStatus("test_id") }
        assertNotNull(getPaymentStatus)
        assertTrue(getPaymentStatus.isSuccessful)

        val confirmPayment = runBlocking { apiService.confirmPayment("test_id") }
        assertNotNull(confirmPayment)
        assertTrue(confirmPayment.isSuccessful)
    }
}