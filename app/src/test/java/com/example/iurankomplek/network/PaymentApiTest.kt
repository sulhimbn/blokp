package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class PaymentApiTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setUp() {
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

    private fun json(body: String) = MockResponse()
        .setResponseCode(200)
        .setHeader("Content-Type", "application/json")
        .setBody(body)

    @Test
    fun `initiatePayment parses response`() = runBlocking {
        mockWebServer.enqueue(json(
            """{"transactionId":"txn_1","status":"COMPLETED","paymentMethod":"CREDIT_CARD","amount":"10000","currency":"IDR","transactionTime":1700000000000,"referenceNumber":"REF-1"}"""
        ))

        val response = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "customer_1",
            paymentMethod = "CREDIT_CARD"
        )

        assertTrue("Expected successful response", response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("txn_1", body?.transactionId)
        assertEquals("COMPLETED", body?.status)
        assertEquals("10000", body?.amount)
        assertEquals("IDR", body?.currency)
    }

    @Test
    fun `getPaymentStatus parses response`() = runBlocking {
        mockWebServer.enqueue(json(
            """{"transactionId":"txn_1","status":"PENDING","amount":"10000","currency":"IDR","updatedAt":1700000000000}"""
        ))

        val response = apiService.getPaymentStatus("txn_1")

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("txn_1", body?.transactionId)
        assertEquals("PENDING", body?.status)
    }

    @Test
    fun `confirmPayment parses response`() = runBlocking {
        mockWebServer.enqueue(json(
            """{"transactionId":"txn_1","status":"CONFIRMED","confirmationTime":1700000000000}"""
        ))

        val response = apiService.confirmPayment("txn_1")

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("txn_1", body?.transactionId)
        assertEquals("CONFIRMED", body?.status)
    }

    @Test
    fun `payment endpoints surface server errors`() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("""{"error":"boom"}"""))

        val response = apiService.getPaymentStatus("txn_1")

        assertTrue("Expected non-successful response", !response.isSuccessful)
        assertEquals(500, response.code())
        assertNull(response.body())
    }
}