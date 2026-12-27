package com.example.iurankomplek.session

import com.example.iurankomplek.model.User
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class UserSessionManagerTest {

    private lateinit var userSessionManager: UserSessionManager

    @Before
    fun setup() {
        // Create fresh instance for each test - Context is not used for prefs anymore
        userSessionManager = UserSessionManager(null as android.content.Context?)
    }

    @Test
    fun `verify UserSessionManager initial state`() {
        assertFalse(userSessionManager.isLoggedIn.value)
        assertNull(userSessionManager.currentUser.value)
        assertNull(userSessionManager.currentUserId)
    }

    @Test
    fun `setCurrentUser should update currentUser StateFlow`() {
        val testUser = User(
            id = "user123",
            email = "test@example.com",
            firstName = "John",
            lastName = "Doe",
            avatar = "https://example.com/avatar.jpg"
        )

        userSessionManager.setCurrentUser(testUser)

        assertEquals(testUser, userSessionManager.currentUser.value)
        assertTrue(userSessionManager.isLoggedIn.value)
        assertEquals("user123", userSessionManager.currentUserId)
    }

    @Test
    fun `clearSession should reset currentUser StateFlow`() {
        val testUser = User(
            id = "user123",
            email = "test@example.com",
            firstName = "John",
            lastName = "Doe",
            avatar = "https://example.com/avatar.jpg"
        )
        userSessionManager.setCurrentUser(testUser)

        assertNotNull(userSessionManager.currentUser.value)
        assertTrue(userSessionManager.isLoggedIn.value)

        userSessionManager.clearSession()

        assertNull(userSessionManager.currentUser.value)
        assertFalse(userSessionManager.isLoggedIn.value)
        assertNull(userSessionManager.currentUserId)
    }

    @Test
    fun `setCurrentUser with null avatar should work correctly`() {
        val testUser = User(
            id = "user456",
            email = "noavatar@example.com",
            firstName = "Jane",
            lastName = "Smith",
            avatar = null
        )

        userSessionManager.setCurrentUser(testUser)

        assertEquals(testUser, userSessionManager.currentUser.value)
        assertTrue(userSessionManager.isLoggedIn.value)
        assertEquals("user456", userSessionManager.currentUserId)
    }

    @Test
    fun `currentUserId returns null when no user is logged in`() {
        assertNull(userSessionManager.currentUserId)
    }

    @Test
    fun `currentUserId returns correct ID after setting user`() {
        val testUser = User(
            id = "specificUserId",
            email = "test@example.com",
            firstName = "Test",
            lastName = "User"
        )

        userSessionManager.setCurrentUser(testUser)

        assertEquals("specificUserId", userSessionManager.currentUserId)
    }

    @Test
    fun `isLoggedIn initial state is false`() {
        assertFalse(userSessionManager.isLoggedIn.value)
    }

    @Test
    fun `isLoggedIn becomes true after setting user`() {
        assertFalse(userSessionManager.isLoggedIn.value)

        val testUser = User(
            id = "user123",
            email = "test@example.com",
            firstName = "John",
            lastName = "Doe"
        )
        userSessionManager.setCurrentUser(testUser)

        assertTrue(userSessionManager.isLoggedIn.value)
    }

    @Test
    fun `clearSession after setting multiple users should work correctly`() {
        val user1 = User(
            id = "user1",
            email = "user1@example.com",
            firstName = "User",
            lastName = "One"
        )
        userSessionManager.setCurrentUser(user1)

        val user2 = User(
            id = "user2",
            email = "user2@example.com",
            firstName = "User",
            lastName = "Two"
        )
        userSessionManager.setCurrentUser(user2)

        assertEquals("user2", userSessionManager.currentUserId)
        assertTrue(userSessionManager.isLoggedIn.value)

        userSessionManager.clearSession()

        assertNull(userSessionManager.currentUser.value)
        assertFalse(userSessionManager.isLoggedIn.value)
    }
}
