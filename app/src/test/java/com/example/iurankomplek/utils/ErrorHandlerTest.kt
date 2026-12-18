package com.example.iurankomplek.utils

import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import okhttp3.MediaType
import okhttp3.ResponseBody
import okhttp3.Request
import okhttp3.Response
import java.net.UnknownHostException
import java.net.SocketTimeoutException
import java.io.IOException

class ErrorHandlerTest {

    private val errorHandler = ErrorHandler()
    private val testMediaType = MediaType.parse("application/json")
    private val testRequest = Request.Builder().url("https://test.com").build()

    @Test
    fun `handleError should return correct message for UnknownHostException`() {
        val exception = UnknownHostException()
        val result = errorHandler.handleError(exception)
        assertEquals("No internet connection", result)
    }

    @Test
    fun `handleError should return correct message for SocketTimeoutException`() {
        val exception = SocketTimeoutException()
        val result = errorHandler.handleError(exception)
        assertEquals("Connection timeout", result)
    }

    @Test
    fun `handleError should return correct message for 401 HttpException`() {
        val response = Response.Builder()
            .code(401)
            .request(testRequest)
            .message("Unauthorized")
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .body(ResponseBody.create(testMediaType, "Unauthorized"))
            .build()
        val exception = HttpException(response)
        val result = errorHandler.handleError(exception)
        assertEquals("Unauthorized access", result)
    }

    @Test
    fun `handleError should return correct message for 403 HttpException`() {
        val response = Response.Builder()
            .code(403)
            .request(testRequest)
            .message("Forbidden")
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .body(ResponseBody.create(testMediaType, "Forbidden"))
            .build()
        val exception = HttpException(response)
        val result = errorHandler.handleError(exception)
        assertEquals("Forbidden", result)
    }

    @Test
    fun `handleError should return correct message for 404 HttpException`() {
        val response = Response.Builder()
            .code(404)
            .request(testRequest)
            .message("Not Found")
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .body(ResponseBody.create(testMediaType, "Not Found"))
            .build()
        val exception = HttpException(response)
        val result = errorHandler.handleError(exception)
        assertEquals("Resource not found", result)
    }

    @Test
    fun `handleError should return correct message for 500 HttpException`() {
        val response = Response.Builder()
            .code(500)
            .request(testRequest)
            .message("Internal Server Error")
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .body(ResponseBody.create(testMediaType, "Internal Server Error"))
            .build()
        val exception = HttpException(response)
        val result = errorHandler.handleError(exception)
        assertEquals("Server error", result)
    }

    @Test
    fun `handleError should return generic message for unknown HTTP error code`() {
        val response = Response.Builder()
            .code(418)
            .request(testRequest)
            .message("I'm a teapot")
            .protocol(okhttp3.Protocol.HTTP_1_1)
            .body(ResponseBody.create(testMediaType, "I'm a teapot"))
            .build()
        val exception = HttpException(response)
        val result = errorHandler.handleError(exception)
        assertEquals("HTTP Error: 418", result)
    }

    @Test
    fun `handleError should return correct message for generic IOException`() {
        val exception = IOException("File not found")
        val result = errorHandler.handleError(exception)
        assertEquals("Network error occurred", result)
    }

    @Test
    fun `handleError should return correct message for IOException without message`() {
        val exception = IOException()
        val result = errorHandler.handleError(exception)
        assertEquals("Network error occurred", result)
    }

    @Test
    fun `handleError should return generic error message for unknown exception`() {
        val exception = RuntimeException("Something went wrong")
        val result = errorHandler.handleError(exception)
        assertEquals("An error occurred: Something went wrong", result)
    }

    @Test
    fun `handleError should return generic error message for exception with null message`() {
        val exception = NullPointerException()
        val result = errorHandler.handleError(exception)
        assertEquals("An error occurred: null", result)
    }

    @Test
    fun `handleError should return generic error message for IllegalArgumentException`() {
        val exception = IllegalArgumentException("Invalid argument")
        val result = errorHandler.handleError(exception)
        assertEquals("An error occurred: Invalid argument", result)
    }

    @Test
    fun `handleError should return generic error message for IllegalStateException`() {
        val exception = IllegalStateException("Invalid state")
        val result = errorHandler.handleError(exception)
        assertEquals("An error occurred: Invalid state", result)
    }
}
