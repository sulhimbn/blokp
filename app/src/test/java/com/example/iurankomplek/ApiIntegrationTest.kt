package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import com.google.gson.Gson
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: com.example.iurankomplek.network.ApiService
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(18080)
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
        val mockResponse = UserResponse(
            data = mockUsers,
            success = true,
            message = "Users fetched successfully"
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(mockResponse))
        )

        val result: Response<UserResponse> = apiService.getUsers()

        assertTrue(result.isSuccessful)
        assertNotNull(result.body())
        assertEquals(true, result.body()?.success)
        assertEquals("Users fetched successfully", result.body()?.message)
        assertNotNull(result.body()?.data)
        assertEquals(1, result.body()?.data?.size)
        assertEquals("John", result.body()?.data?.get(0)?.first_name)
        assertEquals("Doe", result.body()?.data?.get(0)?.last_name)
        assertEquals("john.doe@example.com", result.body()?.data?.get(0)?.email)
    }

    @Test
    fun `getUsers should handle server error response`() = runBlocking {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(500)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"error\": \"Internal server error\"}")
        )

        val result: Response<UserResponse> = apiService.getUsers()

        assertFalse(result.isSuccessful)
        assertEquals(500, result.code())
    }

    @Test
    fun `getUsers should handle empty response`() = runBlocking {
        val mockResponse = UserResponse(
            data = emptyList(),
            success = true,
            message = "No users found"
        )

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(mockResponse))
        )

        val result: Response<UserResponse> = apiService.getUsers()

        assertTrue(result.isSuccessful)
        assertNotNull(result.body())
        assertEquals(true, result.body()?.success)
        assertEquals("No users found", result.body()?.message)
        assertNotNull(result.body()?.data)
        assertTrue(result.body()?.data?.isEmpty() == true)
    }

    @Test
    fun `getPemanfaatan should parse financial response correctly`() = runBlocking {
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

        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(mockResponse))
        )

        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertTrue(result.isSuccessful)
        assertNotNull(result.body())
        assertEquals(true, result.body()?.success)
        assertEquals("Financial data fetched successfully", result.body()?.message)
        assertNotNull(result.body()?.data)
        assertEquals(1, result.body()?.data?.size)
        assertEquals("Jane", result.body()?.data?.get(0)?.first_name)
        assertEquals("Repairs", result.body()?.data?.get(0)?.pemanfaatan_iuran)
    }

    @Test
    fun `getPemanfaatan should handle server error response`() = runBlocking {
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(404)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"error\": \"Not found\"}")
        )

        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertFalse(result.isSuccessful)
        assertEquals(404, result.code())
    }
}
