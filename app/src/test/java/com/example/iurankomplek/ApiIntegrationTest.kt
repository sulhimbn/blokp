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
        mockWebServer.start(8080)

        // Create API service pointing to mock server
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
        // Given
        val mockUsers = listOf(
            DataItem(
                first_name = "John",
                last_name = "Doe",
                email = "john.doe@example.com",
                alamat = "123 Main St",
                iuran_perwarga = 100,
                total_iuran_rekap = 500,
                jumlah_iuran_bulanan = 200,
                total_iuran_individu = 150,
                pengeluaran_iuran_warga = 50,
                pemanfaatan_iuran = "Maintenance",
                avatar = "https://example.com/avatar.jpg"
            )
        )

        val mockResponse = UserResponse(data = mockUsers)

        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response = apiService.getUsers()

        // Then
        assert(response.isSuccessful) { "Response should be successful: ${response.code()}" }
        val responseBody = response.body() ?: error("Response body should not be null")
        assertEquals(1, responseBody.data.size) { "Should have 1 user in response" }
        assertEquals("John", responseBody.data.first().first_name) { "First user should be John" }
    }

    @Test
    fun `getUsers should handle empty response`() = runBlocking {
        // Given
        val mockResponse = UserResponse(data = emptyList())

        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response = apiService.getUsers()

        // Then
        assert(response.isSuccessful) { "Response should be successful" }
        assert(response.body()?.data?.isEmpty() == true) { "Response should have empty data list" }
    }

    @Test
    fun `getUsers should handle server error`() = runBlocking {
        // Given
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal Server Error\"}"))

        // When
        val response = apiService.getUsers()

        // Then
        assert(!response.isSuccessful) { "Response should not be successful for 500 error" }
        assertEquals(500, response.code()) { "Response code should be 500" }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        // Given
        val mockPemanfaatanResponse = PemanfaatanResponse(
            data = listOf(
                DataItem(
                    first_name = "Maintenance Fund",
                    last_name = "",
                    email = "",
                    alamat = "",
                    iuran_perwarga = 1000000,
                    total_iuran_rekap = 1000000,
                    jumlah_iuran_bulanan = 1000000,
                    total_iuran_individu = 1000000,
                    pengeluaran_iuran_warga = 0,
                    pemanfaatan_iuran = "Monthly maintenance",
                    avatar = null
                )
            )
        )

        val responseJson = Gson().toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response = apiService.getPemanfaatan()

        // Then
        assert(response.isSuccessful) { "Response should be successful" }
        val responseBody = response.body() ?: error("Response body should not be null")
        assertEquals(1, responseBody.data.size) { "Should have 1 pemanfaatan item in response" }
        assertEquals("Maintenance Fund", responseBody.data.first().first_name) {
            "First item should be Maintenance Fund"
        }
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runBlocking {
        // Given
        val mockAnnouncements = listOf(
            Announcement(
                id = "1",
                title = "Community Meeting",
                content = "Meeting at 7 PM",
                category = "general",
                priority = "high",
                createdAt = "2023-01-01T00:00:00Z",
                readBy = emptyList()
            )
        )

        val responseJson = Gson().toJson(mockAnnouncements)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response = apiService.getAnnouncements()

        // Then
        assert(response.isSuccessful) { "Response should be successful" }
        val responseBody = response.body() ?: error("Response body should not be null")
        assertEquals(1, responseBody.size) { "Should have 1 announcement in response" }
        assertEquals("Community Meeting", responseBody.first().title) {
            "First announcement should be Community Meeting"
        }
    }
}
