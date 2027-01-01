package com.example.iurankomplek

import com.example.iurankomplek.model.CommunityPost
import com.example.iurankomplek.model.Message
import com.example.iurankomplek.model.Announcement
import com.google.gson.Gson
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

class NetworkIntegrationTest {

    private lateinit var mockWebServer: MockWebServer
    private lateinit var apiService: com.example.iurankomplek.network.ApiService
    private val gson = Gson()

    @Before
    fun setup() {
        mockWebServer = MockWebServer()
        mockWebServer.start()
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
    fun `getAnnouncements should parse list`() = runTest {
        val announcements = listOf(
            Announcement(
                id = "1",
                title = "Gate closed",
                content = "The main gate is closed for maintenance.",
                category = "security",
                priority = "high",
                createdAt = "2026-01-01T10:00:00Z",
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
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body!!.size)
        assertEquals("Gate closed", body[0].title)
        assertEquals("security", body[0].category)
    }

    @Test
    fun `getMessages should return messages for the user`() = runTest {
        val messages = listOf(
            Message(
                id = "m1",
                senderId = "user2",
                receiverId = "user1",
                content = "Hello",
                timestamp = "2026-01-01T10:00:00Z",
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
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body!!.size)
        assertEquals("Hello", body[0].content)
        assertEquals("user2", body[0].senderId)
    }

    @Test
    fun `sendMessage should post and return the message`() = runTest {
        val sent = Message(
            id = "m2",
            senderId = "user1",
            receiverId = "user2",
            content = "Hi there",
            timestamp = "2026-01-01T10:05:00Z",
            readStatus = false,
            attachments = emptyList()
        )
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(sent))
        )

        val response = apiService.sendMessage(
            senderId = "user1",
            receiverId = "user2",
            content = "Hi there"
        )

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("m2", body!!.id)
        assertEquals("Hi there", body.content)
    }

    @Test
    fun `getCommunityPosts should parse posts`() = runTest {
        val posts = listOf(
            CommunityPost(
                id = "p1",
                authorId = "user1",
                title = "New playground",
                content = "The playground is ready.",
                category = "announcement",
                likes = 3,
                comments = emptyList(),
                createdAt = "2026-01-01T10:00:00Z"
            )
        )
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(posts))
        )

        val response = apiService.getCommunityPosts()

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals(1, body!!.size)
        assertEquals("New playground", body[0].title)
        assertEquals(3, body[0].likes)
    }

    @Test
    fun `createCommunityPost should post and return the created post`() = runTest {
        val created = CommunityPost(
            id = "p2",
            authorId = "user1",
            title = "I am new here",
            content = "Hello neighbors",
            category = "introduction",
            likes = 0,
            comments = emptyList(),
            createdAt = "2026-01-01T11:00:00Z"
        )
        mockWebServer.enqueue(
            MockResponse()
                .setResponseCode(200)
                .setHeader("Content-Type", "application/json")
                .setBody(gson.toJson(created))
        )

        val response = apiService.createCommunityPost(
            authorId = "user1",
            title = "I am new here",
            content = "Hello neighbors",
            category = "introduction"
        )

        assertTrue(response.isSuccessful)
        val body = response.body()
        assertNotNull(body)
        assertEquals("p2", body!!.id)
        assertEquals("I am new here", body.title)
    }
}