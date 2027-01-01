package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `initiatePayment should return a payment session`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                      "transactionId": "txn_123",
                      "status": "PENDING",
                      "paymentMethod": "CREDIT_CARD",
                      "amount": "10000",
                      "currency": "IDR",
                      "transactionTime": 1700000000000,
                      "referenceNumber": "REF123"
                    }
                    """.trimIndent()
                )
        )

        val response = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("txn_123", body!!.transactionId)
        assertEquals("PENDING", body.status)
        assertEquals("10000", body.amount)
    }

    @Test
    fun `getPaymentStatus should return current status`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                      "transactionId": "txn_123",
                      "status": "SUCCESS",
                      "amount": "10000",
                      "currency": "IDR",
                      "updatedAt": 1700000000000
                    }
                    """.trimIndent()
                )
        )

        val response = apiService.getPaymentStatus("txn_123")

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("txn_123", body!!.transactionId)
        assertEquals("SUCCESS", body.status)
    }

    @Test
    fun `confirmPayment should confirm the transaction`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(
                    """
                    {
                      "transactionId": "txn_123",
                      "status": "CONFIRMED",
                      "confirmationTime": 1700000000000
                    }
                    """.trimIndent()
                )
        )

        val response = apiService.confirmPayment("txn_123")

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("txn_123", body!!.transactionId)
        assertEquals("CONFIRMED", body.status)
    }

    @Test
    fun `payment endpoints should surface server errors`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"error\": \"Internal server error\"}")
        )

        val response = apiService.getPaymentStatus("txn_123")

        assertFalse(response.isSuccessful)
        assertEquals(500, response.code())
    }
}