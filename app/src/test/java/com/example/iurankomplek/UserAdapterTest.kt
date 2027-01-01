package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.UserAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class UserAdapterTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun user(
        firstName: String,
        lastName: String,
        email: String
    ): DataItem = DataItem(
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

    private fun awaitCount(adapter: RecyclerView.Adapter<*>, expected: Int) {
        repeat(300) {
            if (adapter.itemCount == expected) return
            Thread.sleep(10)
        }
        assertEquals(expected, adapter.itemCount)
    }

    @Test
    fun `setUsers should update adapter data correctly`() = runTest(testDispatcher) {
        val adapter = UserAdapter(mutableListOf(), this)
        val newUsers = listOf(
            user("John", "Doe", "john.doe@example.com"),
            user("Jane", "Smith", "jane.smith@example.com")
        )

        adapter.setUsers(newUsers)
        awaitCount(adapter, 2)
    }

    @Test
    fun `addUser should add valid user to the list`() {
        val adapter = UserAdapter(mutableListOf(), kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined))
        val initialSize = adapter.itemCount

        adapter.addUser(user("Test", "User", "test.user@example.com"))

        assertEquals(initialSize + 1, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore null input`() {
        val adapter = UserAdapter(mutableListOf(), kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined))
        val initialSize = adapter.itemCount

        adapter.addUser(null)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank email`() {
        val adapter = UserAdapter(mutableListOf(), kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined))
        val initialSize = adapter.itemCount
        val blankEmail = user("Test", "User", "test.user@example.com").copy(email = "")

        adapter.addUser(blankEmail)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank name fields`() {
        val adapter = UserAdapter(mutableListOf(), kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined))
        val initialSize = adapter.itemCount
        val blankNames = user("", "", "test.blank@example.com")

        adapter.addUser(blankNames)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should accept user with either first name or last name`() {
        val adapter = UserAdapter(mutableListOf(), kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined))
        val initialSize = adapter.itemCount
        val firstNameOnly = user("Test", "", "test.first@example.com")

        adapter.addUser(firstNameOnly)

        assertEquals(initialSize + 1, adapter.itemCount)
    }

    @Test
    fun `clear should remove all users from the adapter`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        adapter.setUsers(listOf(user("John", "Doe", "john.doe@example.com")))
        awaitCount(adapter, 1)

        val recyclerView = RecyclerView(RuntimeEnvironment.getApplication())
        recyclerView.layoutManager = LinearLayoutManager(RuntimeEnvironment.getApplication())
        recyclerView.adapter = adapter
        adapter.clear()

        assertEquals(0, adapter.itemCount)
    }

    @Test
    fun `itemCount should return correct count`() = runTest {
        val adapter = UserAdapter(mutableListOf(), this)
        assertEquals(0, adapter.itemCount)

        adapter.setUsers(listOf(user("John", "Doe", "john@example.com"), user("Jane", "Smith", "jane@example.com")))
        awaitCount(adapter, 2)
    }
}
