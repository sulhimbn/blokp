package com.example.iurankomplek.network

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import com.google.gson.Gson
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import retrofit2.Response
import retrofit2.converter.gson.GsonConverterFactory

@OptIn(ExperimentalCoroutinesApi::class)
class ApiIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: com.example.iurankomplek.network.ApiService
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start(8080)
        val retrofit = retrofit2.Retrofit.Builder()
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
    fun `getUsers should parse response correctly`() = runTest {
        // Given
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

        val responseBody = gson.toJson(mockResponse)
        val response = MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseBody)

        mockWebServer.enqueue(response)

        // When (suspend API call)
        val result: Response<UserResponse> = apiService.getUsers()

        // Then
        assertTrue(result.isSuccessful)
        assertNotNull(result.body())
        assertNotNull(result.body()?.data)
        assertEquals(1, result.body()?.data?.size)
        assertEquals("John", result.body()?.data?.get(0)?.first_name)
        assertEquals("Doe", result.body()?.data?.get(0)?.last_name)
        assertEquals("john.doe@example.com", result.body()?.data?.get(0)?.email)
    }

    @Test
    fun `getUsers should handle server error response`() = runTest {
        // Given
        val response = MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal server error\"}")

        mockWebServer.enqueue(response)

        // When
        val result: Response<UserResponse> = apiService.getUsers()

        // Then
        assertFalse(result.isSuccessful)
        assertEquals(500, result.code())
    }

    @Test
    fun `getUsers should handle empty response`() = runTest {
        // Given
        val mockResponse = UserResponse(data = emptyList())

        val responseBody = gson.toJson(mockResponse)
        val response = MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseBody)

        mockWebServer.enqueue(response)

        // When
        val result: Response<UserResponse> = apiService.getUsers()

        // Then
        assertTrue(result.isSuccessful)
        assertNotNull(result.body())
        assertTrue(result.body()?.data?.isEmpty() == true)
    }

    @Test
    fun `getPemanfaatan should parse financial response correctly`() = runTest {
        // Given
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
        val mockResponse = PemanfaatanResponse(data = mockFinancialData)

        val responseBody = gson.toJson(mockResponse)
        val response = MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseBody)

        mockWebServer.enqueue(response)

        // When
        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        // Then
        assertTrue(result.isSuccessful)
        assertNotNull(result.body())
        assertNotNull(result.body()?.data)
        assertEquals(1, result.body()?.data?.size)
        assertEquals("Jane", result.body()?.data?.get(0)?.first_name)
        assertEquals("Repairs", result.body()?.data?.get(0)?.pemanfaatan_iuran)
    }

    @Test
    fun `getPemanfaatan should handle server error response`() = runTest {
        // Given
        val response = MockResponse()
            .setResponseCode(404)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Not found\"}")

        mockWebServer.enqueue(response)

        // When
        val result: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        // Then
        assertFalse(result.isSuccessful)
        assertEquals(404, result.code())
    }
}
