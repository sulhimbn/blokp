package com.example.iurankomplek.utils

import org.junit.Assert.*
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import okhttp3.ResponseBody
import retrofit2.HttpException
import retrofit2.Response

class ErrorHandlerTest {

    private val errorHandler = ErrorHandler()

    private fun httpException(code: Int, message: String): HttpException {
        val body = ResponseBody.create(null, message)
        return HttpException(Response.error<Any>(code, body))
    }

    @Test
    fun handleUnknownHostExceptionReturnsNoInternet() {
        assertEquals("No internet connection", errorHandler.handleError(UnknownHostException()))
    }

    @Test
    fun handleSocketTimeoutReturnsConnectionTimeout() {
        assertEquals("Connection timeout", errorHandler.handleError(SocketTimeoutException()))
    }

    @Test
    fun handleHttp401ReturnsUnauthorized() {
        assertEquals("Unauthorized access", errorHandler.handleError(httpException(401, "Unauthorized")))
    }

    @Test
    fun handleHttp404ReturnsResourceNotFound() {
        assertEquals("Resource not found", errorHandler.handleError(httpException(404, "Not Found")))
    }

    @Test
    fun handleHttp500ReturnsServerError() {
        assertEquals("Server error", errorHandler.handleError(httpException(500, "Internal Server Error")))
    }

    @Test
    fun handleGenericIOExceptionReturnsNetworkError() {
        assertEquals("Network error occurred", errorHandler.handleError(IOException("File not found")))
    }

    @Test
    fun handleUnknownExceptionReturnsGenericMessage() {
        assertEquals("An error occurred: Something went wrong",
            errorHandler.handleError(RuntimeException("Something went wrong")))
    }

    @Test
    fun handleNullPointerWithNullMessageReturnsNullString() {
        assertEquals("An error occurred: null", errorHandler.handleError(NullPointerException()))
    }
}
