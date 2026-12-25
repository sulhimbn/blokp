package com.example.iurankomplek

import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.network.ApiService
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Contract tests for the user endpoint against a local mock server.
 */
class ApiIntegrationTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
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

    private fun json(body: String) = MockResponse()
        .setResponseCode(200)
        .setHeader("Content-Type", "application/json")
        .setBody(body)

    @Test
    fun `getUsers parses valid response`() = runBlocking {
        mockWebServer.enqueue(json(
            """{"data":[
                {
                    "first_name":"John",
                    "last_name":"Doe",
                    "email":"john@example.com",
                    "alamat":"Jl. Contoh No. 1",
                    "iuran_perwarga":150000,
                    "total_iuran_rekap":1800000,
                    "jumlah_iuran_bulanan":150000,
                    "total_iuran_individu":150000,
                    "pengeluaran_iuran_warga":50000,
                    "pemanfaatan_iuran":"Perbaikan jalan",
                    "avatar":"https://example.com/avatar1.jpg"
                }
            ]}"""
        ))

        val response = apiService.getUsers()

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body?.data?.size)
        assertEquals("John", body?.data?.first()?.first_name)
        assertEquals("Doe", body?.data?.first()?.last_name)
        assertEquals("john@example.com", body?.data?.first()?.email)
        assertEquals(150000, body?.data?.first()?.iuran_perwarga)
    }

    @Test
    fun `getUsers handles empty list`() = runBlocking {
        mockWebServer.enqueue(json("""{"data":[]}"""))

        val body = apiService.getUsers().body()

        assertNotNull(body)
        assertTrue(body?.data?.isEmpty() == true)
    }

    @Test
    fun `getUsers surfaces HTTP errors`() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("""{"error":"boom"}"""))

        val response = apiService.getUsers()

        assertTrue(!response.isSuccessful)
        assertEquals(500, response.code())
    }
}