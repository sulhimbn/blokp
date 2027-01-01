package com.example.iurankomplek.network

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = Gson()

    @Before
    fun setup() {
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

    private fun sampleUsers(): List<DataItem> = listOf(
        DataItem(
            first_name = "John",
            last_name = "Doe",
            email = "john.doe@example.com",
            alamat = "123 Main St",
            iuran_perwarga = 150000,
            total_iuran_rekap = 1800000,
            jumlah_iuran_bulanan = 150000,
            total_iuran_individu = 150000,
            pengeluaran_iuran_warga = 50000,
            pemanfaatan_iuran = "Perbaikan jalan",
            avatar = "https://example.com/avatar1.jpg"
        ),
        DataItem(
            first_name = "Jane",
            last_name = "Smith",
            email = "jane.smith@example.com",
            alamat = "456 Oak Ave",
            iuran_perwarga = 200000,
            total_iuran_rekap = 2400000,
            jumlah_iuran_bulanan = 200000,
            total_iuran_individu = 200000,
            pengeluaran_iuran_warga = 75000,
            pemanfaatan_iuran = "Pembangunan taman",
            avatar = "https://example.com/avatar2.jpg"
        )
    )

    @Test
    fun `getUsers should parse response correctly`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(UserResponse(data = sampleUsers())))
        )

        val response = apiService.getUsers()

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(2, body!!.data.size)
        assertEquals("John", body.data[0].first_name)
        assertEquals("Doe", body.data[0].last_name)
        assertEquals("john.doe@example.com", body.data[0].email)
        assertEquals("Jane", body.data[1].first_name)
    }

    @Test
    fun `getUsers should handle empty response`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(UserResponse(data = emptyList())))
        )

        val response = apiService.getUsers()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertTrue(response.body()!!.data.isEmpty())
    }

    @Test
    fun `getUsers should handle server error response`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"error\": \"Internal server error\"}")
        )

        val response = apiService.getUsers()

        assertFalse(response.isSuccessful)
        assertEquals(500, response.code())
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(PemanfaatanResponse(data = sampleUsers())))
        )

        val response = apiService.getPemanfaatan()

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(2, body!!.data.size)
        assertEquals("Perbaikan jalan", body.data[0].pemanfaatan_iuran)
        assertEquals("Pembangunan taman", body.data[1].pemanfaatan_iuran)
    }
}