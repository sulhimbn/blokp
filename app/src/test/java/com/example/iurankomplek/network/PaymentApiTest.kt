package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.network.ApiService
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.test.runTest

class PaymentApiTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8083)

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
    fun `api service should have payment endpoints`() = runTest {
        // Enqueue a successful response for each of the three payment endpoints.
        repeat(3) {
            mockWebServer.enqueue(MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody("{}"))
        }

        val initiatePaymentResponse: Response<PaymentResponse> = apiService.initiatePayment(
            amount = "10000",
            description = "Test payment",
            customerId = "test_user",
            paymentMethod = "CREDIT_CARD"
        )
        assertNotNull(initiatePaymentResponse)
        assertTrue(initiatePaymentResponse.isSuccessful)

        val getPaymentStatusResponse: Response<PaymentStatusResponse> = apiService.getPaymentStatus("test_id")
        assertNotNull(getPaymentStatusResponse)
        assertTrue(getPaymentStatusResponse.isSuccessful)

        val confirmPaymentResponse: Response<PaymentConfirmationResponse> = apiService.confirmPayment("test_id")
        assertNotNull(confirmPaymentResponse)
        assertTrue(confirmPaymentResponse.isSuccessful)
    }
}
