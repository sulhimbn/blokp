package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.runBlocking
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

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
        // initiatePayment endpoint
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
                referenceNumber = "ref1"
            ))))
        val initiateResponse: Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertNotNull(initiateResponse)
        assertTrue(initiateResponse.isSuccessful)
        assertNotNull(initiateResponse.body())
        assertEquals("txn_1", initiateResponse.body()!!.transactionId)

        // getPaymentStatus endpoint
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(gson.toJson(PaymentStatusResponse(
                transactionId = "test_id",
                status = "COMPLETED",
                amount = "10000",
                currency = "IDR",
                updatedAt = System.currentTimeMillis()
            ))))
        val statusResponse: Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertNotNull(statusResponse)
        assertTrue(statusResponse.isSuccessful)
        assertNotNull(statusResponse.body())

        // confirmPayment endpoint
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(gson.toJson(PaymentConfirmationResponse(
                transactionId = "test_id",
                status = "COMPLETED",
                confirmationTime = System.currentTimeMillis()
            ))))
        val confirmResponse: Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertNotNull(confirmResponse)
        assertTrue(confirmResponse.isSuccessful)
        assertNotNull(confirmResponse.body())
    }
}
