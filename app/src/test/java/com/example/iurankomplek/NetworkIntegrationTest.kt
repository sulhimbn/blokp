package com.example.iurankomplek

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.runBlocking
import retrofit2.Response
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = GsonBuilder().create()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8082)

        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create(gson))
            .build()
        apiService = retrofit.create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `real ApiConfig service should handle successful responses`() {
        val apiService = ApiConfig.getApiService()
        assertNotNull(apiService)
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        val mockPemanfaatanResponse = PemanfaatanResponse(
            data = listOf(
                DataItem(
                    first_name = "Maintenance Fund",
                    pemanfaatan_iuran = "Monthly maintenance",
                    avatar = "2023-01-01"
                )
            ),
            success = true,
            message = "Pemanfaatan fetched successfully"
        )

        val responseJson = gson.toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(responseJson)
        )

        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertTrue(result.isSuccessful)
        val responseBody = result.body()
        assertNotNull(responseBody)
        assertEquals(true, responseBody?.success)
        assertNotNull(responseBody?.data)
        assertEquals(1, responseBody?.data?.size)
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

        val responseJson = gson.toJson(mockAnnouncements)
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(responseJson)
        )

        val result: Response<List<Announcement>> = apiService.getAnnouncements()

        assertTrue(result.isSuccessful)
        val responseBody = result.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody!!.size)
        assertEquals("Community Meeting", responseBody!!.first().title)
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
                readStatus = false,
                attachments = emptyList()
            )
        )

        val responseJson = gson.toJson(mockMessages)
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(responseJson)
        )

        val result: Response<List<Message>> = apiService.getMessages("user1")

        assertTrue(result.isSuccessful)
        val responseBody = result.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody!!.size)
        assertEquals("Hello, how are you?", responseBody!!.first().content)
    }
}
