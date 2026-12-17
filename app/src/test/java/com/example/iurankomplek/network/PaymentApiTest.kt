package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import okhttp3.mockwebserver.Dispatcher
import org.junit.After
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import retrofit2.Response
import retrofit2.converter.gson.GsonConverterFactory

@OptIn(ExperimentalCoroutinesApi::class)
class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)
        mockWebServer.dispatcher = object : okhttp3.mockwebserver.Dispatcher() {
            override fun dispatch(request: RecordedRequest): MockResponse {
                return when (request.path) {
                    "/payments/initiate" -> MockResponse()
                        .setResponseCode(200)
                        .setHeader("Content-Type", "application/json")
                        .setBody(gson.toJson(PaymentResponse(
                            transactionId = "txn_1",
                            status = "COMPLETED",
                            paymentMethod = "CREDIT_CARD",
                            amount = "10000",
                            currency = "IDR",
                            transactionTime = System.currentTimeMillis(),
                            referenceNumber = "REF_1"
                        )))
                    "/payments/test_id/status" -> MockResponse()
                        .setResponseCode(200)
                        .setHeader("Content-Type", "application/json")
                        .setBody(gson.toJson(PaymentStatusResponse(
                            transactionId = "test_id",
                            status = "COMPLETED",
                            amount = "10000",
                            currency = "IDR",
                            updatedAt = System.currentTimeMillis()
                        )))
                    "/payments/test_id/confirm" -> MockResponse()
                        .setResponseCode(200)
                        .setHeader("Content-Type", "application/json")
                        .setBody(gson.toJson(PaymentConfirmationResponse(
                            transactionId = "test_id",
                            status = "COMPLETED",
                            confirmationTime = System.currentTimeMillis()
                        )))
                    else -> MockResponse().setResponseCode(404)
                }
            }
        }
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `api service should have payment endpoints`() = runTest {
        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        val apiService = retrofit.create(com.example.iurankomplek.network.ApiService::class.java)

        // initiatePayment
        val initiateResponse: Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertTrue(initiateResponse.isSuccessful)
        assertNotNull(initiateResponse.body())

        // getPaymentStatus
        val statusResponse: Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertTrue(statusResponse.isSuccessful)
        assertNotNull(statusResponse.body())

        // confirmPayment
        val confirmResponse: Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertTrue(confirmResponse.isSuccessful)
        assertNotNull(confirmResponse.body())
    }
}
