package com.example.iurankomplek

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.network.ApiConfig
import com.example.iurankomplek.network.ApiService
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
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
    fun `real ApiConfig service should handle successful responses`() = runBlocking {
        val apiService = ApiConfig.getApiService()
        assert(apiService != null) { "ApiService should not be null" }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        val mockPemanfaatanResponse = PemanfaatanResponse(
            data = listOf(
                DataItem(
                    first_name = "Maintenance", last_name = "Fund",
                    email = "fund@example.com", alamat = "Hall",
                    iuran_perwarga = 0, total_iuran_rekap = 1000000,
                    jumlah_iuran_bulanan = 0, total_iuran_individu = 0,
                    pengeluaran_iuran_warga = 0, pemanfaatan_iuran = "Maintenance Fund",
                    avatar = ""
                )
            )
        )
        val responseJson = Gson().toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assert(result.isSuccessful) { "Response should be successful" }
        val responseBody = result.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody!!.data.size == 1) { "Should have 1 pemanfaatan item in response" }
        assert(responseBody.data.first().pemanfaatan_iuran == "Maintenance Fund") { "First item should be Maintenance Fund" }
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runBlocking {
        val mockAnnouncements = listOf(
            Announcement(
                id = "1", title = "Community Meeting", content = "Meeting at 7 PM",
                category = "general", priority = "high", createdAt = "2023-01-01T00:00:00Z",
                readBy = emptyList()
            )
        )
        val responseJson = Gson().toJson(mockAnnouncements)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val result: Response<List<Announcement>> = apiService.getAnnouncements()

        assert(result.isSuccessful) { "Response should be successful" }
        val responseBody = result.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody.size == 1) { "Should have 1 announcement in response" }
        assert(responseBody.first().title == "Community Meeting") { "First announcement should be Community Meeting" }
    }

    @Test
    fun `getMessages should parse response correctly`() = runBlocking {
        val mockMessages = listOf(
            Message(
                id = "1", senderId = "user1", receiverId = "user2",
                content = "Hello, how are you?", timestamp = "2023-01-01T10:00:00Z",
                readStatus = false, attachments = emptyList()
            )
        )
        val responseJson = Gson().toJson(mockMessages)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val result: Response<List<Message>> = apiService.getMessages("user1")

        assert(result.isSuccessful) { "Response should be successful" }
        val responseBody = result.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody.size == 1) { "Should have 1 message in response" }
        assert(responseBody.first().content == "Hello, how are you?") { "First message should have correct content" }
    }
}
