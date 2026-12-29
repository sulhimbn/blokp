package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = Gson()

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
    fun `initiatePayment should parse response correctly`() = runTest {
        val body = PaymentResponse(
            transactionId = "tx-1",
            status = "PENDING",
            paymentMethod = "CREDIT_CARD",
            amount = "10000",
            currency = "IDR",
            transactionTime = 1700000000000L,
            referenceNumber = "REF-1"
        )
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(body))
        )

        val response = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )

        assertTrue(response.isSuccessful)
        assertEquals("tx-1", response.body()?.transactionId)
        assertEquals("PENDING", response.body()?.status)
        assertEquals("10000", response.body()?.amount)
    }

    @Test
    fun `getPaymentStatus should parse response correctly`() = runTest {
        val body = PaymentStatusResponse(
            transactionId = "tx-1",
            status = "COMPLETED",
            amount = "10000",
            currency = "IDR",
            updatedAt = 1700000001000L
        )
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(body))
        )

        val response = apiService.getPaymentStatus("tx-1")

        assertTrue(response.isSuccessful)
        assertEquals("COMPLETED", response.body()?.status)
        assertEquals("10000", response.body()?.amount)
    }

    @Test
    fun `confirmPayment should parse response correctly`() = runTest {
        val body = PaymentConfirmationResponse(
            transactionId = "tx-1",
            status = "COMPLETED",
            confirmationTime = 1700000002000L
        )
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(body))
        )

        val response = apiService.confirmPayment("tx-1")

        assertTrue(response.isSuccessful)
        assertEquals("tx-1", response.body()?.transactionId)
        assertEquals("COMPLETED", response.body()?.status)
    }
}