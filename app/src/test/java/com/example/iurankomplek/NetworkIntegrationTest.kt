package com.example.iurankomplek

import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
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
            assertTrue(apiService != null)
        } catch (e: Exception) {
            org.junit.Assert.fail("ApiConfig.getApiService() should not throw an exception: ${e.message}")
        }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        // Given
        val mockPemanfaatanResponse = PemanfaatanResponse(
            data = listOf(
                DataItem(
                    first_name = "Maintenance",
                    last_name = "Fund",
                    email = "maintenance@example.com",
                    alamat = "Komplek",
                    iuran_perwarga = 1000000,
                    total_iuran_rekap = 1000000,
                    jumlah_iuran_bulanan = 1000000,
                    total_iuran_individu = 1000000,
                    pengeluaran_iuran_warga = 0,
                    pemanfaatan_iuran = "Maintenance Fund",
                    avatar = ""
                )
            )
        )

        val responseJson = Gson().toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        // Then
        assertTrue(response.isSuccessful)
        val responseBody = response.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody!!.data.size)
        assertEquals("Maintenance Fund", responseBody.data.first().pemanfaatan_iuran)
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runBlocking {
        // Given
        val mockAnnouncements = listOf(
            com.example.iurankomplek.model.Announcement(
                id = "1",
                title = "Community Meeting",
                content = "Meeting at 7 PM",
                category = "General",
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
        val response: Response<List<com.example.iurankomplek.model.Announcement>> = apiService.getAnnouncements()

        // Then
        assertTrue(response.isSuccessful)
        val responseBody = response.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody.size)
        assertEquals("Community Meeting", responseBody.first().title)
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
                readStatus = true,
                attachments = emptyList()
            )
        )

        val responseJson = Gson().toJson(mockMessages)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response: Response<List<com.example.iurankomplek.model.Message>> = apiService.getMessages("user1")

        // Then
        assertTrue(response.isSuccessful)
        val responseBody = response.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody.size)
        assertEquals("Hello, how are you?", responseBody.first().content)
    }
}
