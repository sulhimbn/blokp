package com.example.iurankomplek

import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.runBlocking
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)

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
        try {
            val apiService = ApiConfig.getApiService()
            assert(apiService != null) { "ApiService should not be null" }
        } catch (e: Exception) {
            org.junit.Assert.fail("ApiConfig.getApiService() should not throw an exception: ${e.message}")
        }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        val mockPemanfaatanResponse = PemanfaatanResponse(
            success = true,
            message = "Financial data fetched successfully",
            data = listOf(
                DataItem(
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
                    avatar = ""
                )
            )
        )

        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(Gson().toJson(mockPemanfaatanResponse)))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(true, body.success)
        assertEquals(1, body.data.size)
        assertEquals("Monthly maintenance", body.data.first().pemanfaatan_iuran)
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runBlocking {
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

        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(Gson().toJson(mockAnnouncements)))

        val response: Response<List<Announcement>> = apiService.getAnnouncements()

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body.size)
        assertEquals("Community Meeting", body.first().title)
    }

    @Test
    fun `getMessages should parse response correctly`() = runBlocking {
        val mockMessages = listOf(
            Message(
                id = "1",
                senderId = "user1",
                receiverId = "user2",
                content = "Hello, how are you?",
                timestamp = "2023-01-01T10:00:00Z",
                readStatus = true,
                attachments = emptyList()
            )
        )

        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(Gson().toJson(mockMessages)))

        val response: Response<List<Message>> = apiService.getMessages("user1")

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body.size)
        assertEquals("Hello, how are you?", body.first().content)
    }
}
