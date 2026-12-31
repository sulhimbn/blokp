package com.example.iurankomplek.utils

import org.junit.Assert.*
import org.junit.Test
import retrofit2.HttpException
import okhttp3.ResponseBody
import java.net.UnknownHostException
import java.net.SocketTimeoutException
import java.io.IOException

class ErrorHandlerTest {

    private val errorHandler = ErrorHandler()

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
        val errorResponse = ResponseBody.create(null, "Unauthorized")
        val exception = HttpException(okhttp3.Response.Builder()
            .code(401)
            .request(okhttp3.Request.Builder().url("https://test.com").build())
            .message("Unauthorized")
            .build())
        val result = errorHandler.handleError(exception)
        assertEquals("Unauthorized access", result)
    }

    @Test
    fun `handleError should return correct message for 403 HttpException`() {
        val errorResponse = ResponseBody.create(null, "Forbidden")
        val exception = HttpException(okhttp3.Response.Builder()
            .code(403)
            .request(okhttp3.Request.Builder().url("https://test.com").build())
            .message("Forbidden")
            .build())
        val result = errorHandler.handleError(exception)
        assertEquals("Forbidden", result)
    }

    @Test
    fun `handleError should return correct message for 404 HttpException`() {
        val errorResponse = ResponseBody.create(null, "Not Found")
        val exception = HttpException(okhttp3.Response.Builder()
            .code(404)
            .request(okhttp3.Request.Builder().url("https://test.com").build())
            .message("Not Found")
            .build())
        val result = errorHandler.handleError(exception)
        assertEquals("Resource not found", result)
    }

    @Test
    fun `handleError should return correct message for 500 HttpException`() {
        val errorResponse = ResponseBody.create(null, "Internal Server Error")
        val exception = HttpException(okhttp3.Response.Builder()
            .code(500)
            .request(okhttp3.Request.Builder().url("https://test.com").build())
            .message("Internal Server Error")
            .build())
        val result = errorHandler.handleError(exception)
        assertEquals("Server error", result)
    }

    @Test
    fun `handleError should return generic message for unknown HTTP error code`() {
        val errorResponse = ResponseBody.create(null, "I'm a teapot")
        val exception = HttpException(okhttp3.Response.Builder()
            .code(418)
            .request(okhttp3.Request.Builder().url("https://test.com").build())
            .message("I'm a teapot")
            .build())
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

private fun dataItem(
    first_name: String? = null,
    last_name: String? = null,
    email: String? = null,
    alamat: String? = null,
    iuran_perwarga: Int = 0,
    total_iuran_rekap: Int = 0,
    jumlah_iuran_bulanan: Int = 0,
    total_iuran_individu: Int = 0,
    pengeluaran_iuran_warga: Int = 0,
    pemanfaatan_iuran: String? = null,
    avatar: String? = null
): com.example.iurankomplek.model.DataItem =
    com.example.iurankomplek.model.DataItem(first_name, last_name, email, alamat, iuran_perwarga, total_iuran_rekap, jumlah_iuran_bulanan, total_iuran_individu, pengeluaran_iuran_warga, pemanfaatan_iuran, avatar)

