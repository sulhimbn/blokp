package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.UserAdapter
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
@OptIn(ExperimentalCoroutinesApi::class)
class UserAdapterTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    private fun newUser(
        firstName: String = "John",
        lastName: String = "Doe",
        email: String = "john.doe@example.com"
    ): DataItem {
        return DataItem(
            first_name = firstName,
            last_name = lastName,
            email = email,
            alamat = "123 Main St",
            iuran_perwarga = 100,
            total_iuran_rekap = 500,
            jumlah_iuran_bulanan = 200,
            total_iuran_individu = 150,
            pengeluaran_iuran_warga = 50,
            pemanfaatan_iuran = "Maintenance",
            avatar = "https://example.com/avatar.jpg"
        )
    }

    @Test
    fun `setUsers should update adapter item count`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        val newUsers = listOf(newUser(), newUser("Jane", "Smith", "jane.smith@example.com"))

        adapter.setUsers(newUsers)
        advanceUntilIdle()

        assertEquals(newUsers.size, adapter.itemCount)
    }

    @Test
    fun `addUser should add valid user to the list`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        val initialSize = adapter.itemCount

        adapter.addUser(newUser())

        assertEquals(initialSize + 1, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore null input`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        val initialSize = adapter.itemCount

        adapter.addUser(null)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank email`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        val initialSize = adapter.itemCount

        adapter.addUser(newUser(email = ""))

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank name fields`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        val initialSize = adapter.itemCount

        adapter.addUser(newUser(firstName = "", lastName = ""))

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should accept user with either first name or last name`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        val initialSize = adapter.itemCount

        adapter.addUser(newUser(firstName = "Test", lastName = ""))

        assertEquals(initialSize + 1, adapter.itemCount)
    }

    @Test
    fun `clear should remove all users from the adapter`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        adapter.setUsers(listOf(newUser()))
        advanceUntilIdle()
        assertEquals(1, adapter.itemCount)

        adapter.clear()

        assertEquals(0, adapter.itemCount)
    }

    @Test
    fun `itemCount should return correct count`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        assertEquals(0, adapter.itemCount)

        adapter.setUsers(listOf(newUser(), newUser("Jane", "Smith", "jane@example.com")))
        advanceUntilIdle()

        assertEquals(2, adapter.itemCount)
    }
}
