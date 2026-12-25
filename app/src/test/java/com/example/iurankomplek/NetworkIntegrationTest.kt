package com.example.iurankomplek

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.network.ApiService
import kotlinx.coroutines.runBlocking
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
 * Contract tests for the financial/announcement endpoints against a local mock server.
 */
class NetworkIntegrationTest {
    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: ApiService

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

    private fun json(body: String) = MockResponse()
        .setResponseCode(200)
        .setHeader("Content-Type", "application/json")
        .setBody(body)

    @Test
    fun `getPemanfaatan parses valid response`() = runBlocking {
        mockWebServer.enqueue(json(
            """{"data":[
                {
                    "first_name":"John",
                    "last_name":"Doe",
                    "email":"john@example.com",
                    "alamat":"Jl. Contoh No. 1",
                    "iuran_perwarga":150000,
                    "total_iuran_rekap":1800000,
                    "jumlah_iuran_bulanan":150000,
                    "total_iuran_individu":150000,
                    "pengeluaran_iuran_warga":50000,
                    "pemanfaatan_iuran":"Perbaikan jalan",
                    "avatar":"https://example.com/avatar1.jpg"
                }
            ]}"""
        ))

        val body = apiService.getPemanfaatan().body()

        assertNotNull(body)
        assertEquals(1, body?.data?.size)
        assertEquals("Perbaikan jalan", body?.data?.first()?.pemanfaatan_iuran)
        assertEquals(50000, body?.data?.first()?.pengeluaran_iuran_warga)
    }

    @Test
    fun `getPemanfaatan handles empty list`() = runBlocking {
        mockWebServer.enqueue(json("""{"data":[]}"""))

        val body = apiService.getPemanfaatan().body()

        assertNotNull(body)
        assertTrue(body?.data?.isEmpty() == true)
    }

    @Test
    fun `getAnnouncements parses list`() = runBlocking {
        mockWebServer.enqueue(json(
            """[
                {"id":"1","title":"Community Meeting","content":"Meeting at 7 PM","category":"announcements","priority":"high","createdAt":"2026-01-01T10:00:00Z","readBy":[]}
            ]"""
        ))

        val body = apiService.getAnnouncements().body()

        assertNotNull(body)
        assertEquals(1, body?.size)
        val announcement: Announcement = body!!.first()
        assertEquals("Community Meeting", announcement.title)
        assertEquals("high", announcement.priority)
    }

    @Test
    fun `getPemanfaatan surfaces HTTP errors`() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("""{"error":"boom"}"""))

        val response = apiService.getPemanfaatan()

        assertTrue(!response.isSuccessful)
        assertEquals(500, response.code())
        assertNull(response.body())
    }
}