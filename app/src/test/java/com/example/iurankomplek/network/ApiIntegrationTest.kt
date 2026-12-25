package com.example.iurankomplek.network

import com.example.iurankomplek.model.Announcement
import com.example.iurankomplek.model.CommunityPost
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import okhttp3.mockwebserver.RecordedRequest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

class ApiIntegrationTest {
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

    private val userJson = """
        {"data":[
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
        ]}
    """.trimIndent()

    private val pemanfaatanJson = """
        {"data":[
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
        ]}
    """.trimIndent()

    @Test
    fun `getUsers parses data items`() = runBlocking {
        mockWebServer.enqueue(json(userJson))

        val response = apiService.getUsers()

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body?.data?.size)
        val user = body?.data?.first()
        assertEquals("John", user?.first_name)
        assertEquals("Doe", user?.last_name)
        assertEquals("john@example.com", user?.email)
        assertEquals(150000, user?.iuran_perwarga)
        assertEquals(50000, user?.pengeluaran_iuran_warga)
    }

    @Test
    fun `getUsers handles empty data`() = runBlocking {
        mockWebServer.enqueue(json("""{"data":[]}"""))

        val body = apiService.getUsers().body()

        assertNotNull(body)
        assertTrue(body?.data?.isEmpty() == true)
    }

    @Test
    fun `getUsers surfaces server errors`() = runBlocking {
        mockWebServer.enqueue(MockResponse().setResponseCode(500).setBody("""{"error":"boom"}"""))

        val response = apiService.getUsers()

        assertTrue(!response.isSuccessful)
        assertEquals(500, response.code())
    }

    @Test
    fun `getPemanfaatan parses data items`() = runBlocking {
        mockWebServer.enqueue(json(pemanfaatanJson))

        val body = apiService.getPemanfaatan().body()

        assertNotNull(body)
        assertEquals(1, body?.data?.size)
        assertEquals("Perbaikan jalan", body?.data?.first()?.pemanfaatan_iuran)
        assertEquals(50000, body?.data?.first()?.pengeluaran_iuran_warga)
    }

    @Test
    fun `getAnnouncements parses list`() = runBlocking {
        mockWebServer.enqueue(json(
            """[
                {
                    "id":"1",
                    "title":"Community Meeting",
                    "content":"Meeting at 7 PM",
                    "category":"announcements",
                    "priority":"high",
                    "createdAt":"2026-01-01T10:00:00Z",
                    "readBy":[]
                }
            ]"""
        ))

        val body = apiService.getAnnouncements().body()

        assertNotNull(body)
        assertEquals(1, body?.size)
        assertEquals("Community Meeting", body?.first()?.title)
        assertEquals("high", body?.first()?.priority)
    }

    @Test
    fun `getMessages sends userId and parses list`() = runBlocking {
        mockWebServer.enqueue(json(
            """[
                {
                    "id":"m1",
                    "senderId":"u1",
                    "receiverId":"u2",
                    "content":"Hello",
                    "timestamp":"2026-01-01T10:00:00Z",
                    "readStatus":false,
                    "attachments":[]
                }
            ]"""
        ))

        val body = apiService.getMessages("u2").body()

        assertNotNull(body)
        assertEquals(1, body?.size)
        assertEquals("Hello", body?.first()?.content)
        val request = mockWebServer.takeRequest()
        assertEquals("u2", mockWebServer.takeRequest().requestUrl?.queryParameter("userId"))
    }

    @Test
    fun `getCommunityPosts parses list with comments`() = runBlocking {
        mockWebServer.enqueue(json(
            """[
                {
                    "id":"p1",
                    "authorId":"u1",
                    "title":"Gate closed",
                    "content":"The gate will be closed",
                    "category":"announcements",
                    "likes":2,
                    "comments":[
                        {"id":"c1","authorId":"u2","content":"Thanks","timestamp":"2026-01-01T11:00:00Z"}
                    ],
                    "createdAt":"2026-01-01T10:00:00Z"
                }
            ]"""
        ))

        val body = apiService.getCommunityPosts().body()

        assertNotNull(body)
        assertEquals(1, body?.size)
        assertEquals("Gate closed", body?.first()?.title)
        assertEquals(1, body?.first()?.comments?.size)
        assertEquals("Thanks", body?.first()?.comments?.first()?.content)
    }
}