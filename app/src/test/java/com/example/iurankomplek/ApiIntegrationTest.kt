package com.example.iurankomplek

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertTrue
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.runBlocking
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: com.example.iurankomplek.network.ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)
        val retrofit = Retrofit.Builder()
            .baseUrl(mockWebServer.url("/"))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
        apiService = retrofit.create(com.example.iurankomplek.network.ApiService::class.java)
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

        val result: Response<UserResponse> = apiService.getUsers()

        assertTrue(result.isSuccessful)
        val responseBody = result.body()
        assertNotNull(responseBody)
        assertEquals(true, responseBody?.success)
        assertEquals(1, responseBody?.data?.size)
        assertEquals("John", responseBody?.data?.first()?.first_name)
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

        assertTrue(result.isSuccessful)
        assertTrue(result.body()?.data?.isEmpty() == true)
    }

    @Test
    fun `getUsers should handle server error`() = runBlocking {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal Server Error\"}"))

        val result: Response<UserResponse> = apiService.getUsers()

        assertTrue(result.code() == 500)
        assertTrue(result.isSuccessful == false)
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        val mockPemanfaatanResponse = PemanfaatanResponse(
            data = listOf(
                DataItem(
                    first_name = "Maintenance Fund",
                    iuran_perwarga = 1000000,
                    pemanfaatan_iuran = "Monthly maintenance"
                )
            )
        )
        val responseJson = Gson().toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertTrue(result.isSuccessful)
        val responseBody = result.body()
        assertNotNull(responseBody)
        assertEquals(true, responseBody?.success)
        assertEquals(1, responseBody?.data?.size)
        assertEquals("Maintenance Fund", responseBody?.data?.first()?.first_name)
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

        val result: Response<List<Announcement>> = apiService.getAnnouncements()

        assertTrue(result.isSuccessful)
        val responseBody = result.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody!!.size)
        assertEquals("Community Meeting", responseBody!!.first().title)
    }
}
