package com.example.iurankomplek.network

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/**
 * Integration test for the API contract using a local MockWebServer.
 * Uses suspend endpoints and the current response models (no envelope fields).
 */
class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = Gson()

    @Before
    fun setup() {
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
    fun `getUsers should parse response correctly`() = runTest {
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

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(UserResponse(data = mockUsers)))
        )

        val response = apiService.getUsers()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertEquals(1, response.body()?.data?.size)
        assertEquals("John", response.body()?.data?.get(0)?.first_name)
        assertEquals("Doe", response.body()?.data?.get(0)?.last_name)
        assertEquals("john.doe@example.com", response.body()?.data?.get(0)?.email)
    }

    @Test
    fun `getUsers should handle empty response`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(UserResponse(data = emptyList())))
        )

        val response = apiService.getUsers()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertTrue(response.body()?.data?.isEmpty() == true)
    }

    @Test
    fun `getUsers should handle server error`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"error\": \"Internal Server Error\"}")
        )

        val response = apiService.getUsers()

        assertTrue(!response.isSuccessful)
        assertEquals(500, response.code())
        assertNull(response.body())
    }

    @Test
    fun `getPemanfaatan should parse financial response correctly`() = runTest {
        val mockFinancialData = listOf(
            DataItem(
                first_name = "Jane",
                last_name = "Smith",
                email = "jane.smith@example.com",
                alamat = "456 Oak Ave",
                iuran_perwarga = 200,
                total_iuran_rekap = 600,
                jumlah_iuran_bulanan = 300,
                total_iuran_individu = 200,
                pengeluaran_iuran_warga = 75,
                pemanfaatan_iuran = "Repairs",
                avatar = "https://example.com/avatar2.jpg"
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(PemanfaatanResponse(data = mockFinancialData)))
        )

        val response = apiService.getPemanfaatan()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertEquals(1, response.body()?.data?.size)
        assertEquals("Jane", response.body()?.data?.get(0)?.first_name)
        assertEquals("Repairs", response.body()?.data?.get(0)?.pemanfaatan_iuran)
    }

    @Test
    fun `getPemanfaatan should handle server error response`() = runTest {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"error\": \"Not found\"}")
        )

        val response = apiService.getPemanfaatan()

        assertTrue(!response.isSuccessful)
        assertEquals(404, response.code())
    }

    @Test
    fun `getAnnouncements should parse current announcement model`() = runTest {
        val announcements = listOf(
            Announcement(
                id = "1",
                title = "Community Meeting",
                content = "Meeting at 7 PM",
                category = "community",
                priority = "high",
                createdAt = "2024-01-01T00:00:00Z",
                readBy = emptyList()
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(announcements))
        )

        val response = apiService.getAnnouncements()

        assertTrue(response.isSuccessful)
        assertEquals(1, response.body()?.size)
        assertEquals("Community Meeting", response.body()?.get(0)?.title)
        assertEquals("high", response.body()?.get(0)?.priority)
    }

    @Test
    fun `getMessages should parse current message model`() = runTest {
        val messages = listOf(
            Message(
                id = "m1",
                senderId = "user1",
                receiverId = "user2",
                content = "Hello",
                timestamp = "2024-01-01T00:00:00Z",
                readStatus = false,
                attachments = emptyList()
            )
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(messages))
        )

        val response = apiService.getMessages("user1")

        assertTrue(response.isSuccessful)
        assertEquals(1, response.body()?.size)
        assertEquals("Hello", response.body()?.get(0)?.content)
        assertEquals(false, response.body()?.get(0)?.readStatus)
    }
}