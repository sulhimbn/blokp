package com.example.iurankomplek.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import retrofit2.HttpException
import okhttp3.ResponseBody
import java.net.UnknownHostException
import java.net.SocketTimeoutException
import java.io.IOException
import retrofit2.Response

class ErrorHandlerTest {

    private val errorHandler = ErrorHandler()

    private fun httpException(code: Int, body: String): HttpException =
        HttpException(Response.error<Unit>(code, ResponseBody.create(null, body)))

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
        val result = errorHandler.handleError(httpException(401, "Unauthorized"))
        assertEquals("Unauthorized access", result)
    }

    @Test
    fun `handleError should return correct message for 403 HttpException`() {
        val result = errorHandler.handleError(httpException(403, "Forbidden"))
        assertEquals("Forbidden", result)
    }

    @Test
    fun `handleError should return correct message for 404 HttpException`() {
        val result = errorHandler.handleError(httpException(404, "Not Found"))
        assertEquals("Resource not found", result)
    }

    @Test
    fun `handleError should return correct message for 500 HttpException`() {
        val result = errorHandler.handleError(httpException(500, "Server Error"))
        assertEquals("Server error", result)
    }

    @Test
    fun `handleError should return generic message for other exceptions`() {
        val result = errorHandler.handleError(IllegalStateException("boom"))
        assertEquals("An error occurred: boom", result)
    }

    @Test
    fun `handleError should return network message for IOException`() {
        val result = errorHandler.handleError(IOException("boom"))
        assertEquals("Network error occurred", result)
    }
}
