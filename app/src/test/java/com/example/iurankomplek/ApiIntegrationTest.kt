package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.Announcement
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
class ApiIntegrationTest {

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
        val mockResponse = UserResponse(data = mockUsers)

        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response = apiService.getUsers()

        assertTrue("Response should be successful", response.isSuccessful)
        val responseBody = response.body()!!
        assertNotNull("Response body should not be null", responseBody)
        assertEquals("Should have 1 user in response", 1, responseBody.data.size)
        assertEquals("First user should be John", "John", responseBody.data.first().first_name)
    }

    @Test
    fun `getUsers should handle server error response`() = runTest {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(500)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Internal server error\"}"))

        val response: Response<UserResponse> = apiService.getUsers()

        assertFalse("Response should not be successful for 500 error", response.isSuccessful)
        assertEquals("Response code should be 500", 500, response.code())
    }

    @Test
    fun `getUsers should handle empty response`() = runTest {
        val mockResponse = UserResponse(data = emptyList())

        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<UserResponse> = apiService.getUsers()

        assertTrue("Response should be successful", response.isSuccessful)
        assertNotNull("Response body should not be null", response.body())
        assertTrue("Response should have empty data list", response.body()?.data?.isEmpty() == true)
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
        val mockResponse = PemanfaatanResponse(data = mockFinancialData)

        val responseJson = Gson().toJson(mockResponse)
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(200)
            .setHeader("Content-Type", "application/json")
            .setBody(responseJson))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertTrue("Response should be successful", response.isSuccessful)
        val responseBody = response.body()!!
        assertNotNull("Response body should not be null", responseBody)
        assertEquals("Should have 1 pemanfaatan item in response", 1, responseBody.data.size)
        assertEquals("First item should be Jane", "Jane", responseBody.data.first().first_name)
        assertEquals("First item should be Repairs", "Repairs", responseBody.data.first().pemanfaatan_iuran)
    }

    @Test
    fun `getPemanfaatan should handle server error response`() = runTest {
        mockWebServer.enqueue(MockResponse()
            .setResponseCode(404)
            .setHeader("Content-Type", "application/json")
            .setBody("{\"error\": \"Not found\"}"))

        val response: Response<PemanfaatanResponse> = apiService.getPemanfaatan()

        assertFalse("Response should not be successful for 404 error", response.isSuccessful)
        assertEquals("Response code should be 404", 404, response.code())
    }
}
