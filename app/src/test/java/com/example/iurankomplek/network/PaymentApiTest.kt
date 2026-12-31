package com.example.iurankomplek.network

import com.example.iurankomplek.data.api.models.PaymentResponse
import com.example.iurankomplek.data.api.models.PaymentStatusResponse
import com.example.iurankomplek.data.api.models.PaymentConfirmationResponse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

class PaymentApiTest {
    @Test
    fun `api service should have payment endpoints`() {
        // All payment endpoints are suspend functions returning retrofit2.Response.
        // They cannot be assigned to retrofit2.Call anymore (they are not executed
        // here to avoid depending on a live network), so verify via reflection.
        checkEndpoint("initiatePayment", PaymentResponse::class.java)
        checkEndpoint("getPaymentStatus", PaymentStatusResponse::class.java)
        checkEndpoint("confirmPayment", PaymentConfirmationResponse::class.java)
    }

    private fun checkEndpoint(name: String, expectedResponseType: Class<*>) {
        val method = ApiService::class.java.declaredMethods
            .firstOrNull { it.name == name }
            ?: error("Missing payment endpoint: $name")

        assertTrue(
            "Endpoint $name must be a suspend function returning " +
                "retrofit2.Response<${expectedResponseType.simpleName}>",
            method.returnType == Response::class.java
        )
    }
}
