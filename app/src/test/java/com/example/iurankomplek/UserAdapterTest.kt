package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.UserAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Test

class UserAdapterTest {

    private fun newUser(firstName: String, lastName: String, email: String): DataItem =
        DataItem(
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

    @Test
    fun `addUser should add valid user to the list`() {
        val testUsers = mutableListOf<DataItem>()
        val adapter = UserAdapter(testUsers, CoroutineScope(SupervisorJob()))
        val initialSize = adapter.itemCount
        adapter.addUser(newUser("Test", "User", "test.user@example.com"))
        assertEquals(initialSize + 1, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore null input`() {
        val testUsers = mutableListOf<DataItem>()
        val adapter = UserAdapter(testUsers, CoroutineScope(SupervisorJob()))
        val initialSize = adapter.itemCount
        adapter.addUser(null)
        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank email`() {
        val testUsers = mutableListOf<DataItem>()
        val adapter = UserAdapter(testUsers, CoroutineScope(SupervisorJob()))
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
    fun `clear should remove all users from the adapter`() {
        val testUsers = mutableListOf<DataItem>()
        val adapter = UserAdapter(testUsers, CoroutineScope(SupervisorJob()))
        adapter.addUser(newUser("John", "Doe", "john@example.com"))
        assertEquals(1, adapter.itemCount)
        adapter.clear()
        assertEquals(0, adapter.itemCount)
    }

    @Test
    fun `itemCount should return correct count`() {
        val testUsers = mutableListOf<DataItem>()
        val adapter = UserAdapter(testUsers, CoroutineScope(SupervisorJob()))
        assertEquals(0, adapter.itemCount)
        adapter.addUser(newUser("John", "Doe", "john@example.com"))
        adapter.addUser(newUser("Jane", "Smith", "jane@example.com"))
        assertEquals(2, adapter.itemCount)
    }
}
