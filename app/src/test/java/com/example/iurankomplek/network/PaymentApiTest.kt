package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Assert.assertNotNull
import org.junit.Test
import kotlinx.coroutines.runBlocking

class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: com.example.iurankomplek.network.ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8089)

        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(retrofit2.converter.gson.GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(com.example.iurankomplek.network.ApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `api service should have payment endpoints`() = runBlocking {
        val initiateBody = com.example.iurankomplek.data.api.models.PaymentResponse(
            transactionId = "txn_1",
            status = "COMPLETED",
            paymentMethod = "CREDIT_CARD",
            amount = "10000",
            currency = "IDR",
            transactionTime = System.currentTimeMillis(),
            referenceNumber = "REF123"
        )
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(Gson().toJson(initiateBody)))

        val statusBody = com.example.iurankomplek.data.api.models.PaymentStatusResponse(
            transactionId = "test_id",
            status = "COMPLETED",
            amount = "10000",
            currency = "IDR",
            updatedAt = System.currentTimeMillis()
        )
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(Gson().toJson(statusBody)))

        val confirmBody = com.example.iurankomplek.data.api.models.PaymentConfirmationResponse(
            transactionId = "test_id",
            status = "COMPLETED",
            confirmationTime = System.currentTimeMillis()
        )
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(Gson().toJson(confirmBody)))

        val initiate: retrofit2.Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertNotNull(initiate)
        assertNotNull(initiate.body())

        val status: retrofit2.Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertNotNull(status)

        val confirm: retrofit2.Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertNotNull(confirm)
    }
}
