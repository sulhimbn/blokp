package com.example.iurankomplek

import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.model.UserResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.runBlocking

class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080) // Use a specific port for consistency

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
    fun `real ApiConfig service should handle successful responses`() {
        // This test uses the actual ApiConfig to ensure it's properly configured
        // But we can't easily test it against the real API in a unit test environment
        // So we'll test that the configuration doesn't throw errors
        try {
            // Just getting the service shouldn't throw an exception under normal conditions
            val apiService = ApiConfig.getApiService()
            assert(apiService != null) { "ApiService should not be null" }
        } catch (e: Exception) {
            org.junit.Assert.fail("ApiConfig.getApiService() should not throw an exception: ${e.message}")
        }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        // Given
        val mockPemanfaatanResponse = com.example.iurankomplek.model.PemanfaatanResponse(
            data = listOf(
                com.example.iurankomplek.model.DataItem(
                    first_name = "Maintenance Fund",
                    last_name = "",
                    email = "",
                    alamat = "",
                    iuran_perwarga = 1000000,
                    total_iuran_rekap = 0,
                    jumlah_iuran_bulanan = 0,
                    total_iuran_individu = 0,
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
        val response: retrofit2.Response<com.example.iurankomplek.model.PemanfaatanResponse> = apiService.getPemanfaatan()

        // Then
        assert(response.isSuccessful) { "Request should not fail: response code ${response.code()}" }
        val responseBody = response.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody.data.size == 1) { "Should have 1 pemanfaatan item in response" }
        assert(responseBody.data.first().first_name == "Maintenance Fund") { "First item should be Maintenance Fund" }
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runBlocking {
        // Given
        val mockAnnouncements = listOf(
            com.example.iurankomplek.model.Announcement(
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
        val response: retrofit2.Response<List<com.example.iurankomplek.model.Announcement>> = apiService.getAnnouncements()

        // Then
        assert(response.isSuccessful) { "Request should not fail" }
        val responseBody = response.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody.size == 1) { "Should have 1 announcement in response" }
        assert(responseBody.first().title == "Community Meeting") { "First announcement should be Community Meeting" }
    }

    @Test
    fun `getMessages should parse response correctly`() = runBlocking {
        // Given
        val mockMessages = listOf(
            com.example.iurankomplek.model.Message(
                id = "1",
                senderId = "user1",
                receiverId = "user2",
                content = "Hello, how are you?",
                timestamp = "2023-01-01T10:00:00Z",
                readStatus = false,
                attachments = emptyList()
            )
        )

        val responseJson = Gson().toJson(mockMessages)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response: retrofit2.Response<List<com.example.iurankomplek.model.Message>> = apiService.getMessages("user1")

        // Then
        assert(response.isSuccessful) { "Request should not fail" }
        val responseBody = response.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody.size == 1) { "Should have 1 message in response" }
        assert(responseBody.first().content == "Hello, how are you?") { "First message should have correct content" }
    }
}
