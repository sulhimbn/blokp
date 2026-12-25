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
import org.junit.Assert.*
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlinx.coroutines.test.runTest

class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)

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
        val mockResponse = UserResponse(
            data = mockUsers,
            success = true,
            message = "Users fetched successfully"
        )

        val responseJson = gson.toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<UserResponse> = apiService.getUsers()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertEquals(true, response.body()?.success)
        assertEquals("Users fetched successfully", response.body()?.message)
        assertNotNull(response.body()?.data)
        assertEquals(1, response.body()?.data?.size)
        assertEquals("John", response.body()?.data?.get(0)?.first_name)
        assertEquals("Doe", response.body()?.data?.get(0)?.last_name)
        assertEquals("john.doe@example.com", response.body()?.data?.get(0)?.email)
    }

    @Test
    fun `getUsers should handle server error response`() = runTest {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal server error\"}"))

        val response: Response<UserResponse> = apiService.getUsers()

        assertFalse(response.isSuccessful)
        assertEquals(500, response.code())
    }

    @Test
    fun `getUsers should handle empty response`() = runTest {
        val mockResponse = UserResponse(
            data = emptyList(),
            success = true,
            message = "No users found"
        )

        val responseJson = gson.toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<UserResponse> = apiService.getUsers()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertEquals(true, response.body()?.success)
        assertEquals("No users found", response.body()?.message)
        assertNotNull(response.body()?.data)
        assertTrue(response.body()?.data?.isEmpty() == true)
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
        val mockResponse = PemanfaatanResponse(
            data = mockFinancialData,
            success = true,
            message = "Financial data fetched successfully"
        )

        val responseJson = gson.toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertEquals(true, response.body()?.success)
        assertEquals("Financial data fetched successfully", response.body()?.message)
        assertNotNull(response.body()?.data)
        assertEquals(1, response.body()?.data?.size)
        assertEquals("Jane", response.body()?.data?.get(0)?.first_name)
        assertEquals("Repairs", response.body()?.data?.get(0)?.pemanfaatan_iuran)
    }

    @Test
    fun `getPemanfaatan should handle server error response`() = runTest {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(404)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Not found\"}"))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertFalse(response.isSuccessful)
        assertEquals(404, response.code())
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

        val responseJson = gson.toJson(mockAnnouncements)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<List<Announcement>> = apiService.getAnnouncements()

        assertTrue(response.isSuccessful)
        assertNotNull(response.body())
        assertEquals(1, response.body()?.size)
        assertEquals("Community Meeting", response.body()?.first()?.title)
    }
}
