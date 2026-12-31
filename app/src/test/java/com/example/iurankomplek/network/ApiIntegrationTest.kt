package com.example.iurankomplek.network

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import com.google.gson.Gson
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Integration tests for the Retrofit service layer against a local MockWebServer.
 * These exercise the real JSON models, serializers, and request/query parameters
 * without touching the network or the Android framework.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = Gson()

    private val sampleUser = DataItem(
        first_name = "John",
        last_name = "Doe",
        email = "john.doe@example.com",
        alamat = "Jl. Contoh No. 1",
        iuran_perwarga = 150000,
        total_iuran_rekap = 1800000,
        jumlah_iuran_bulanan = 150000,
        total_iuran_individu = 150000,
        pengeluaran_iuran_warga = 50000,
        pemanfaatan_iuran = "Perbaikan jalan komplek",
        avatar = "https://example.com/avatar1.jpg"
    )

    @Before
    fun setUp() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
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
    fun `getUsers parses envelope and data items`() = runTest {
        mockWebServer.enqueue(json(200, UserResponse(data = listOf(sampleUser))))

        val response = apiService.getUsers()

        assertTrue("Expected successful response", response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body?.data?.size)
        assertEquals("John", body?.data?.get(0)?.first_name)
        assertEquals("Doe", body?.data?.get(0)?.last_name)
        assertEquals("john.doe@example.com", body?.data?.get(0)?.email)
        assertEquals(150000, body?.data?.get(0)?.iuran_perwarga)
        assertEquals("Perbaikan jalan komplek", body?.data?.get(0)?.pemanfaatan_iuran)
    }

    @Test
    fun `getUsers handles empty list`() = runTest {
        mockWebServer.enqueue(json(200, UserResponse(data = emptyList())))

        val body = apiService.getUsers().body()

        assertNotNull(body)
        assertTrue(body?.data?.isEmpty() == true)
    }

    @Test
    fun `getPemanfaatan parses financial envelope`() = runTest {
        mockWebServer.enqueue(json(200, PemanfaatanResponse(data = listOf(sampleUser))))

        val body = apiService.getPemanfaatan().body()

        assertNotNull(body)
        assertEquals(1, body?.data?.size)
        assertEquals(50000, body?.data?.get(0)?.pengeluaran_iuran_warga)
    }

    @Test
    fun `getAnnouncements parses list`() = runTest {
        val announcement = Announcement(
            id = "1",
            title = "Community Meeting",
            content = "Meeting at 7 PM",
            category = "meeting",
            priority = "high",
            createdAt = "2024-01-01T00:00:00Z",
            readBy = emptyList()
        )
        mockWebServer.enqueue(json(200, listOf(announcement)))

        val body = apiService.getAnnouncements().body()

        assertNotNull(body)
        assertEquals(1, body?.size)
        assertEquals("Community Meeting", body?.get(0)?.title)
        assertEquals("high", body?.get(0)?.priority)
    }

    @Test
    fun `getMessages sends userId and parses list`() = runTest {
        val message = Message(
            id = "1",
            senderId = "user1",
            receiverId = "user2",
            content = "Hello",
            timestamp = "2024-01-01T10:00:00Z",
            readStatus = false,
            attachments = emptyList()
        )
        mockWebServer.enqueue(json(200, listOf(message)))

        val body = apiService.getMessages("user1").body()

        val requestPath = mockWebServer.takeRequest()?.path.orEmpty()
        assertTrue("Expected userId query param, got: $requestPath", requestPath.contains("userId=user1"))
        assertNotNull(body)
        assertEquals("Hello", body?.get(0)?.content)
        assertEquals(false, body?.get(0)?.readStatus == true)
    }

    @Test
    fun `getUsers surfaces HTTP 500 as unsuccessful response`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(500))

        val response = apiService.getUsers()

        assertTrue("Expected unsuccessful response", !response.isSuccessful)
        assertEquals(500, response.code())
    }

    private fun json(code: Int, body: Any): MockResponse = MockResponse()
        .setResponseCode(code)
        .setHeader("Content-Type", "application/json")
        .setBody(gson.toJson(body))
}