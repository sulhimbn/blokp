package com.example.iurankomplek

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.network.ApiService
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.runBlocking

class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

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

    @Test
    fun `getUsers should parse response correctly`() = runBlocking {
        val mockUsers = listOf(DataItem(
            first_name = "John", last_name = "Doe",
            email = "john.doe@example.com", alamat = "123 Main St",
            iuran_perwarga = 100, total_iuran_rekap = 500, jumlah_iuran_bulanan = 200,
            total_iuran_individu = 150, pengeluaran_iuran_warga = 50,
            pemanfaatan_iuran = "Maintenance", avatar = "https://example.com/avatar.jpg"
        ))
        val responseJson = Gson().toJson(UserResponse(data = mockUsers))
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))
        val response = apiService.getUsers()
        assertTrue("Response should be successful", response.isSuccessful)
        val body = response.body()!!
        assertNotNull("Response body should not be null", body)
        assertEquals(1, body.data.size)
        assertEquals("John", body.data.first().first_name)
    }

    @Test
    fun `getUsers should handle empty response`() = runBlocking {
        val responseJson = Gson().toJson(UserResponse(data = emptyList()))
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))
        val response = apiService.getUsers()
        assertTrue("Response should be successful", response.isSuccessful)
        assertNotNull(response.body())
        assertTrue(response.body()!!.data.isEmpty())
    }

    @Test
    fun `getUsers should handle server error`() = runBlocking {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal Server Error\"}"))
        val response = apiService.getUsers()
        assertTrue("Response should not be successful for 500 error", !response.isSuccessful)
        assertEquals(500, response.code())
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        val mockPemanfaatanResponse = PemanfaatanResponse(data = listOf(DataItem(
            first_name = "Maintenance", last_name = "Fund",
            email = "maintenance@example.com", alamat = "Jl. Test 1",
            iuran_perwarga = 0, total_iuran_rekap = 0, jumlah_iuran_bulanan = 0,
            total_iuran_individu = 0, pengeluaran_iuran_warga = 0,
            pemanfaatan_iuran = "Maintenance Fund", avatar = ""
        )))
        val responseJson = Gson().toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))
        val response = apiService.getPemanfaatan()
        assertTrue("Response should be successful", response.isSuccessful)
        val body = response.body()!!
        assertNotNull("Response body should not be null", body)
        assertEquals(1, body.data.size)
        assertEquals("Maintenance Fund", body.data.first().pemanfaatan_iuran)
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runBlocking {
        val mockAnnouncements = listOf(Announcement(
            id = "1", title = "Community Meeting", content = "Meeting at 7 PM",
            category = "general", priority = "high",
            createdAt = "2023-01-01T00:00:00Z", readBy = emptyList()
        ))
        val responseJson = Gson().toJson(mockAnnouncements)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))
        val response = apiService.getAnnouncements()
        assertTrue("Response should be successful", response.isSuccessful)
        val body = response.body()!!
        assertNotNull("Response body should not be null", body)
        assertEquals(1, body.size)
        assertEquals("Community Meeting", body.first().title)
    }
}
