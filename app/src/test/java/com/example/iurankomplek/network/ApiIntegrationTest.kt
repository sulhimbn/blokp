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
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.runBlocking

class ApiIntegrationTest {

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
    fun `getUsers should parse response correctly`() = runBlocking {
        val mockUsers = listOf(
            DataItem(
                first_name = "John", last_name = "Doe",
                email = "john.doe@example.com", alamat = "123 Main St",
                iuran_perwarga = 100, total_iuran_rekap = 500,
                jumlah_iuran_bulanan = 200, total_iuran_individu = 150,
                pengeluaran_iuran_warga = 50, pemanfaatan_iuran = "Maintenance",
                avatar = "https://example.com/avatar.jpg"
            )
        )
        val mockResponse = UserResponse(data = mockUsers)
        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val result: Response<UserResponse> = apiService.getUsers()

        assert(result.isSuccessful) { "Response should be successful" }
        val responseBody = result.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody!!.data.size == 1) { "Should have 1 user in response" }
        assert(responseBody.data.first().first_name == "John") { "First user should be John" }
    }

    @Test
    fun `getUsers should handle empty response`() = runBlocking {
        val mockResponse = UserResponse(data = emptyList())
        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val result: Response<UserResponse> = apiService.getUsers()

        assert(result.isSuccessful) { "Response should be successful" }
        assert(result.body()?.data?.isEmpty() == true) { "Response should have empty data list" }
    }

    @Test
    fun `getUsers should handle server error`() = runBlocking {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal Server Error\"}"))

        val result: Response<UserResponse> = apiService.getUsers()

        assert(!result.isSuccessful) { "Response should not be successful for 500 error" }
        assert(result.code() == 500) { "Response code should be 500" }
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        val mockFinancialData = listOf(
            DataItem(
                first_name = "Jane", last_name = "Resident",
                email = "jane@example.com", alamat = "456 Oak Ave",
                iuran_perwarga = 200, total_iuran_rekap = 600,
                jumlah_iuran_bulanan = 300, total_iuran_individu = 150,
                pengeluaran_iuran_warga = 50, pemanfaatan_iuran = "Repairs",
                avatar = "https://example.com/avatar2.jpg"
            )
        )
        val mockResponse = PemanfaatanResponse(data = mockFinancialData)
        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assert(result.isSuccessful) { "Response should be successful" }
        val responseBody = result.body()
        assert(responseBody != null) { "Response body should not be null" }
        assert(responseBody!!.data.size == 1) { "Should have 1 pemanfaatan item in response" }
        assert(responseBody.data.first().pemanfaatan_iuran == "Repairs") { "First item should be Repairs" }
    }

    @Test
    fun `getPemanfaatan should handle server error response`() = runBlocking {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(404)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Not found\"}"))

        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assert(!result.isSuccessful) { "Response should not be successful" }
        assert(result.code() == 404) { "Response code should be 404" }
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
}
