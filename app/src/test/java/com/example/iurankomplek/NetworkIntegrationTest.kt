package com.example.iurankomplek

import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.google.gson.Gson
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import retrofit2.Response

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(0) // random free port

        val retrofit = retrofit2.Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(com.google.gson.GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(ApiService::class.java)
    }

    @After
    fun tearDown() {
        mockWebServer.shutdown()
    }

    @Test
    fun `real ApiConfig service should handle successful responses`() = runTest {
        val service = com.example.iurankomplek.network.ApiConfig.getApiService()
        assert(service != null) { "ApiService should not be null" }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runTest {
        val mockData = listOf(
            DataItem(
                first_name = "Maintenance",
                last_name = "Fund",
                email = null,
                alamat = null,
                iuran_perwarga = 1000000,
                total_iuran_rekap = 0,
                jumlah_iuran_bulanan = 0,
                total_iuran_individu = 0,
                pengeluaran_iuran_warga = 0,
                pemanfaatan_iuran = "Monthly maintenance",
                avatar = null
            )
        )
        val mockResponse = PemanfaatanResponse(data = mockData)
        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assert(response.isSuccessful) { "Response should be successful" }
        val body = response.body()
        assert(body != null) { "Response body should not be null" }
        assert(body.data.size == 1) { "Should have 1 pemanfaatan item in response" }
        assert(body.data.first().pemanfaatan_iuran == "Monthly maintenance")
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
        val responseJson = Gson().toJson(mockAnnouncements)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<List<Announcement>> = apiService.getAnnouncements()

        assert(response.isSuccessful) { "Response should be successful" }
        val body = response.body()
        assert(body != null) { "Response body should not be null" }
        assert(body.size == 1) { "Should have 1 announcement in response" }
        assert(body.first().title == "Community Meeting")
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
        val responseJson = Gson().toJson(mockMessages)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<List<Message>> = apiService.getMessages("user1")

        assert(response.isSuccessful) { "Request should not fail" }
        val body = response.body()
        assert(body != null) { "Response body should not be null" }
        assert(body.size == 1) { "Should have 1 message in response" }
        assert(body.first().content == "Hello, how are you?")
    }
}
