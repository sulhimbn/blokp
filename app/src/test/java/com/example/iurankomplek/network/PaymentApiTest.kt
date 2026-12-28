package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.runBlocking
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8081)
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
    fun `api service should have payment endpoints`() = runBlocking {
        // Given: mock success responses for each payment endpoint
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(gson.toJson(PaymentResponse(
                transactionId = "txn_1",
                status = "COMPLETED",
                paymentMethod = "CREDIT_CARD",
                amount = "10000",
                currency = "IDR",
                transactionTime = System.currentTimeMillis(),
                referenceNumber = "ref123"
            ))))
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(gson.toJson(PaymentStatusResponse(
                transactionId = "txn_1",
                status = "COMPLETED",
                amount = "10000",
                currency = "IDR",
                updatedAt = System.currentTimeMillis()
            ))))
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(gson.toJson(PaymentConfirmationResponse(
                transactionId = "txn_1",
                status = "COMPLETED",
                confirmationTime = System.currentTimeMillis()
            ))))

        // When: invoke each suspend endpoint directly
        val initiateResponse: Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertTrue(initiateResponse.isSuccessful)
        assertNotNull(initiateResponse.body())

        val statusResponse: Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertTrue(statusResponse.isSuccessful)
        assertNotNull(statusResponse.body())

        val confirmResponse: Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertTrue(confirmResponse.isSuccessful)
        assertNotNull(confirmResponse.body())
    }
}
