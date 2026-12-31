package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.UserResponse
import com.example.iurankomplek.network.ApiService
import com.google.gson.Gson
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ApiIntegrationTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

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
        val mockUsers = listOf(DataItem("John","Doe","john.doe@example.com","123 Main St",100,500,200,150,50,"Maintenance","https://example.com/avatar.jpg"))
        val mockResponse = UserResponse(mockUsers)
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setHeader("Content-Type","application/json").setBody(Gson().toJson(mockResponse)))
        val response = apiService.getUsers()
        assertTrue(response.isSuccessful)
        val body = response.body()!!
        assertEquals(1, body.data.size)
        assertEquals("John", body.data.first().first_name)
    }

    @Test
    fun `getUsers should handle empty response`() = runTest {
        val mockResponse = UserResponse(emptyList())
        mockWebServer.enqueue(MockResponse().setResponseCode(200).setHeader("Content-Type","application/json").setBody(Gson().toJson(mockResponse)))
        val response = apiService.getUsers()
        assertTrue(response.isSuccessful)
        assertTrue(response.body()!!.data.isEmpty())
    }

    @Test
    fun `getUsers should handle server error`() = runTest {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setHeader("Content-Type","application/json").setBody("{\"error\":\"Internal Server Error\"}"))
        val response = apiService.getUsers()
        assertEquals(500, response.code())
    }
}