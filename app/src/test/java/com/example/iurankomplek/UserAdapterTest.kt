package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.UserAdapter
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*

class UserAdapterTest {

    @Test
    fun `setUsers should update adapter data correctly`() = runTest {
        val newUsers = listOf(
            createTestDataItem("John", "Doe", "john.doe@example.com"),
            createTestDataItem("Jane", "Smith", "jane.smith@example.com")
        )

        val adapter = UserAdapter(mutableListOf(), this)
        adapter.setUsers(newUsers)
        advanceUntilIdle()

        assertEquals(newUsers.size, adapter.itemCount)
        assertEquals("John", adapter.currentUsers[0].first_name)
        assertEquals("jane.smith@example.com", adapter.currentUsers[1].email)
    }

    @Test
    fun `addUser should add valid user to the list`() = runTest {
        val validUser = createTestDataItem("Test", "User", "test.user@example.com")

        val adapter = UserAdapter(mutableListOf(), this)
        val initialSize = adapter.itemCount
        adapter.addUser(validUser)

        assertEquals(initialSize + 1, adapter.itemCount)
        assertEquals("Test", adapter.currentUsers.last().first_name)
    }

    @Test
    fun `addUser should ignore null input`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        val initialSize = adapter.itemCount
        adapter.addUser(null)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank email`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        val userWithBlankEmail = DataItem(
            first_name = "Test",
            last_name = "User",
            email = "",
            alamat = "789 Test St",
            iuran_perwarga = 150,
            total_iuran_rekap = 400,
            jumlah_iuran_bulanan = 250,
            total_iuran_individu = 175,
            pengeluaran_iuran_warga = 60,
            pemanfaatan_iuran = "Utilities",
            avatar = "https://example.com/test-avatar.jpg"
        )

        val initialSize = adapter.itemCount
        adapter.addUser(userWithBlankEmail)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank name fields`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        val userWithBlankNames = DataItem(
            first_name = "",
            last_name = "",
            email = "test.blank@example.com",
            alamat = "789 Test St",
            iuran_perwarga = 150,
            total_iuran_rekap = 400,
            jumlah_iuran_bulanan = 250,
            total_iuran_individu = 175,
            pengeluaran_iuran_warga = 60,
            pemanfaatan_iuran = "Utilities",
            avatar = "https://example.com/test-avatar.jpg"
        )

        val initialSize = adapter.itemCount
        adapter.addUser(userWithBlankNames)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should accept user with either first name or last name`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        val userWithFirstNameOnly = DataItem(
            first_name = "Test",
            last_name = "",
            email = "test.first@example.com",
            alamat = "789 Test St",
            iuran_perwarga = 150,
            total_iuran_rekap = 400,
            jumlah_iuran_bulanan = 250,
            total_iuran_individu = 175,
            pengeluaran_iuran_warga = 60,
            pemanfaatan_iuran = "Utilities",
            avatar = "https://example.com/test-avatar.jpg"
        )

        val initialSize = adapter.itemCount
        adapter.addUser(userWithFirstNameOnly)

        assertEquals(initialSize + 1, adapter.itemCount)
    }

    @Test
    fun `clear should remove all users from the adapter`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        val users = listOf(createTestDataItem("John", "Doe", "john.doe@example.com"))
        adapter.setUsers(users)
        advanceUntilIdle()
        assertEquals(1, adapter.itemCount)

        adapter.clear()

        assertEquals(0, adapter.itemCount)
    }

    @Test
    fun `itemCount should return correct count`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        assertEquals(0, adapter.itemCount)

        val users = listOf(
            createTestDataItem("John", "Doe", "john@example.com"),
            createTestDataItem("Jane", "Smith", "jane@example.com")
        )
        adapter.setUsers(users)
        advanceUntilIdle()

        assertEquals(2, adapter.itemCount)
    }

    private fun createTestDataItem(firstName: String, lastName: String, email: String): DataItem {
        return DataItem(
            first_name = firstName,
            last_name = lastName,
            email = email,
            alamat = "Test Address",
            iuran_perwarga = 100,
            total_iuran_rekap = 500,
            jumlah_iuran_bulanan = 200,
            total_iuran_individu = 150,
            pengeluaran_iuran_warga = 50,
            pemanfaatan_iuran = "Test",
            avatar = "https://example.com/avatar.jpg"
        )
    }
}
