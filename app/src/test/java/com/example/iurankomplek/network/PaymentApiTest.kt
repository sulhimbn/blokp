package com.example.iurankomplek.network

import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @After
    fun tearDown() {
        if (::mockWebServer.isInitialized) mockWebServer.shutdown()
    }

    @Test
    fun `payment endpoints are wired and reachable through Retrofit`() = runTest {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(ApiService::class.java)

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    "{\"transactionId\":\"pay_1\",\"status\":\"PENDING\"," +
                        "\"paymentMethod\":\"CREDIT_CARD\",\"amount\":\"10000\"," +
                        "\"currency\":\"IDR\",\"transactionTime\":0,\"referenceNumber\":\"ref1\"}"
                )
        )

        val initiation = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )

        assertNotNull(initiation.body())
        assertEquals("pay_1", initiation.body()?.transactionId)
        assertEquals("PENDING", initiation.body()?.status)

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    "{\"transactionId\":\"pay_1\",\"status\":\"PENDING\"," +
                        "\"amount\":\"10000\",\"currency\":\"IDR\",\"updatedAt\":0}"
                )
        )

        val status = apiService.getPaymentStatus("pay_1")
        assertNotNull(status.body())
        assertEquals("pay_1", status.body()?.transactionId)
        assertEquals("PENDING", status.body()?.status)

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"transactionId\":\"pay_1\",\"status\":\"COMPLETED\",\"confirmationTime\":0}")
        )

        val confirmation = apiService.confirmPayment("pay_1")
        assertNotNull(confirmation.body())
        assertEquals("pay_1", confirmation.body()?.transactionId)
        assertEquals("COMPLETED", confirmation.body()?.status)
    }
}
