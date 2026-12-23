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
import kotlinx.coroutines.runBlocking
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(0) // random free port to avoid conflicts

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

        val response: Response<UserResponse> = apiService.getUsers()
        assert(response.isSuccessful) { "Response should be successful" }
        val body = response.body() ?: error("Response body should not be null")
        assert(body.data.size == 1) { "Should have 1 user in response" }
        assert(body.data.first().first_name == "John") { "First user should be John" }
    }

    @Test
    fun `getUsers should handle empty response`() = runBlocking {
        val mockResponse = UserResponse(data = emptyList())
        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<UserResponse> = apiService.getUsers()
        assert(response.isSuccessful) { "Response should be successful" }
        assert(response.body()?.data?.isEmpty() == true) { "Response should have empty data list" }
    }

    @Test
    fun `getUsers should handle server error`() = runBlocking {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal Server Error\"}"))

        val response: Response<UserResponse> = apiService.getUsers()
        assert(!response.isSuccessful) { "Response should not be successful for 500 error" }
        assert(response.code() == 500) { "Response code should be 500" }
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
}
