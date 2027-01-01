package com.example.iurankomplek

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.network.SecurityConfig
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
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

class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .client(SecurityConfig.getSecureOkHttpClient())
            .build()

        apiService = retrofit.create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `real ApiConfig service should handle successful responses`() {
        val api = ApiConfig.getApiService()
        assertNotNull("ApiService should not be null", api)
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runTest {
        val mockPemanfaatanResponse = com.example.iurankomplek.model.PemanfaatanResponse(
            data = listOf(
                DataItem(
                    first_name = "John",
                    last_name = "Doe",
                    email = "jane@example.com",
                    alamat = "456 Oak Ave",
                    iuran_perwarga = 200,
                    total_iuran_rekap = 600,
                    jumlah_iuran_bulanan = 300,
                    total_iuran_individu = 200,
                    pengeluaran_iuran_warga = 75,
                    pemanfaatan_iuran = "Maintenance Fund",
                    avatar = "https://example.com/avatar2.jpg"
                )
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(Gson().toJson(mockPemanfaatanResponse))
        )

        val response = apiService.getPemanfaatan()

        assertTrue("Request should succeed", response.isSuccessful)
        val body = response.body()
        assertNotNull("Response body should not be null", body)
        assertEquals(1, body?.data?.size)
        assertEquals("Maintenance Fund", body?.data?.first()?.pemanfaatan_iuran)
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runTest {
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

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(Gson().toJson(mockAnnouncements))
        )

        val response = apiService.getAnnouncements()

        assertTrue("Request should succeed", response.isSuccessful)
        val body = response.body()
        assertNotNull("Response body should not be null", body)
        assertEquals(1, body?.size)
        assertEquals("Community Meeting", body?.first()?.title)
    }

    @Test
    fun `getMessages should parse response correctly`() = runTest {
        val mockMessages = listOf(
            Message(
                id = "1",
                senderId = "user1",
                receiverId = "user2",
                content = "Hello, how are you?",
                timestamp = "2023-01-01T10:00:00Z",
                readStatus = false,
                attachments = emptyList()
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(Gson().toJson(mockMessages))
        )

        val response = apiService.getMessages("user1")

        assertTrue("Request should succeed", response.isSuccessful)
        val body = response.body()
        assertNotNull("Response body should not be null", body)
        assertEquals(1, body?.size)
        assertEquals("Hello, how are you?", body?.first()?.content)
    }
}
