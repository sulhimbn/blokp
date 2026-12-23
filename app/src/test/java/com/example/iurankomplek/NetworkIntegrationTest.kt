package com.example.iurankomplek

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.network.ApiService
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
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
        mockWebServer.start(0)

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
    fun `real ApiConfig service should be created without errors`() = runBlocking {
        val apiService = com.example.iurankomplek.network.ApiConfig.getApiService()
        assert(apiService != null) { "ApiService should not be null" }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        val mockResponse = PemanfaatanResponse(data = listOf(
            DataItem(
                first_name = "Maintenance Fund",
                pemanfaatan_iuran = "Maintenance Fund",
                avatar = ""
            )
        ))
        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()
        assert(response.isSuccessful) { "Response should be successful" }
        val body = response.body() ?: error("Response body should not be null")
        assert(body.data.size == 1) { "Should have 1 pemanfaatan item in response" }
        assert(body.data.first().first_name == "Maintenance Fund") { "First item should be Maintenance Fund" }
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
        val responseJson = Gson().toJson(mockAnnouncements)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<List<Announcement>> = apiService.getAnnouncements()
        assert(response.isSuccessful) { "Response should be successful" }
        val body = response.body() ?: error("Response body should not be null")
        assert(body.size == 1) { "Should have 1 announcement in response" }
        assert(body.first().title == "Community Meeting") { "First announcement should be Community Meeting" }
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
        val responseJson = Gson().toJson(mockMessages)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<List<Message>> = apiService.getMessages("user1")
        assert(response.isSuccessful) { "Response should be successful" }
        val body = response.body() ?: error("Response body should not be null")
        assert(body.size == 1) { "Should have 1 message in response" }
        assert(body.first().content == "Hello, how are you?") { "First message should have correct content" }
    }
}
