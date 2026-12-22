package com.example.iurankomplek

import com.example.iurankomplek.network.ApiService
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import kotlin.coroutines.EmptyCoroutineContext
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlinx.coroutines.runBlocking

class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)

        // NOTE: ApiService is built against mockWebServer.url("/") here, NOT ApiConfig.
        // ApiConfig.getApiService() uses a hardcoded BASE_URL and cannot be retargeted
        // without a testable override, so this test constructs its own Retrofit instance.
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
    fun `getPemanfaatan should parse response correctly`() = runBlocking {
        // Given
        val mockPemanfaatanResponse = PemanfaatanResponse(
            data = listOf(
                DataItem(
                    first_name = "Maintenance Fund",
                    iuran_perwarga = 1000000,
                    jumlah_iuran_bulanan = 1000000,
                    pemanfaatan_iuran = "Monthly maintenance"
                )
            )
        )

        val responseJson = Gson().toJson(mockPemanfaatanResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When (suspend fun called directly within runBlocking)
        val response = apiService.getPemanfaatan()

        // Then
        assertTrue(response.isSuccessful)
        val responseBody = response.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody.data.size)
        assertEquals("Maintenance Fund", responseBody.data.first().first_name)
    }

    @Test
    fun `getAnnouncements should parse response correctly`() = runBlocking {
        // Given
        val mockAnnouncements = listOf(
            Announcement(
                id = 1,
                title = "Community Meeting",
                content = "Meeting at 7 PM",
                author = "Admin",
                timestamp = "2023-01-01T00:00:00Z",
                priority = "high"
            )
        )

        val responseJson = Gson().toJson(mockAnnouncements)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response = apiService.getAnnouncements()

        // Then
        assertTrue(response.isSuccessful)
        val responseBody = response.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody.size)
        assertEquals("Community Meeting", responseBody.first().title)
    }

    @Test
    fun `getMessages should parse response correctly`() = runBlocking {
        // Given
        val mockMessages = listOf(
            Message(
                id = 1,
                senderId = "user1",
                receiverId = "user2",
                content = "Hello, how are you?",
                timestamp = "2023-01-01T10:00:00Z",
                status = "sent"
            )
        )

        val responseJson = Gson().toJson(mockMessages)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        // When
        val response = apiService.getMessages("user1")

        // Then
        assertTrue(response.isSuccessful)
        val responseBody = response.body()
        assertNotNull(responseBody)
        assertEquals(1, responseBody.size)
        assertEquals("Hello, how are you?", responseBody.first().content)
    }

    @Test
    fun `server error returns non-successful response`() = runBlocking {
        // Given
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal Server Error\"}"))

        // When
        val response = apiService.getPemanfaatan()

        // Then
        assertTrue(!response.isSuccessful)
        assertEquals(500, response.code())
        assertNull(response.body())
    }
}
