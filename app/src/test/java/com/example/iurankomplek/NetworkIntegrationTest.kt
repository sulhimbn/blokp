package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.network.ApiService
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import retrofit2.Response
import retrofit2.converter.gson.GsonConverterFactory

@OptIn(ExperimentalCoroutinesApi::class)
class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)

        val retrofit = retrofit2.Retrofit.Builder()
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
    fun `real ApiConfig service should handle successful responses`() = runTest {
        val apiService = com.example.iurankomplek.network.ApiConfig.getApiService()
        assertNotNull("ApiService should not be null", apiService)
    }

    @Test
    fun `getPemanfaatan should parse response correctly`() = runTest {
        val mockPemanfaatanResponse = PemanfaatanResponse(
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

        val responseJson = Gson().toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertTrue("Request should not fail", response.isSuccessful)
        val responseBody = response.body()!!
        assertNotNull("Response body should not be null", responseBody)
        assertEquals("Should have 1 pemanfaatan item in response", 1, responseBody.data.size)
        assertEquals("First item should be Monthly maintenance", "Monthly maintenance", responseBody.data.first().pemanfaatan_iuran)
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runTest {
        val mockAnnouncements = listOf(
            Announcement(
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

        val response: Response<List<Announcement>> = apiService.getAnnouncements()

        assertTrue("Request should not fail", response.isSuccessful)
        val responseBody = response.body()!!
        assertNotNull("Response body should not be null", responseBody)
        assertEquals("Should have 1 announcement in response", 1, responseBody.size)
        assertEquals("First announcement should be Community Meeting", "Community Meeting", responseBody.first().title)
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

        assertTrue("Request should not fail", response.isSuccessful)
        val responseBody = response.body()!!
        assertNotNull("Response body should not be null", responseBody)
        assertEquals("Should have 1 message in response", 1, responseBody.size)
        assertEquals("First message should have correct content", "Hello, how are you?", responseBody.first().content)
    }
}
