package com.example.iurankomplek

import android.content.Context
import android.widget.FrameLayout
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.UserAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Tests for the resident-list adapter using public API surface only:
 * item count, add/clear behaviour, and actual view binding.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class UserAdapterTest {

    private lateinit var context: Context
    private lateinit var scope: CoroutineScope
    private lateinit var adapter: UserAdapter

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        context = RuntimeEnvironment.getApplication()
        scope = CoroutineScope(Dispatchers.Unconfined)
        adapter = UserAdapter(mutableListOf(), scope)
    }

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `setUsers should update adapter data correctly`() {
        val newUsers = listOf(user("John", "Doe", "john.doe@example.com"), user("Jane", "Smith", "jane.smith@example.com"))

        adapter.setUsers(newUsers)

        assertEquals(newUsers.size, adapter.itemCount)
        val holder = adapter.onCreateViewHolder(FrameLayout(context), 0)
        adapter.onBindViewHolder(holder, 0)
        assertEquals("John Doe", holder.binding.itemName.text)
        assertEquals("john.doe@example.com", holder.binding.itemEmail.text)
    }

    @Test
    fun `addUser should add valid user to the list`() {
        val initialSize = adapter.itemCount

        adapter.addUser(user("Test", "User", "test.user@example.com"))

        assertEquals(initialSize + 1, adapter.itemCount)
        val holder = adapter.onCreateViewHolder(FrameLayout(context), 0)
        adapter.onBindViewHolder(holder, adapter.itemCount - 1)
        assertEquals("Test User", holder.binding.itemName.text)
    }

    @Test
    fun `addUser should ignore null input`() {
        val initialSize = adapter.itemCount

        adapter.addUser(null)

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank email`() {
        val initialSize = adapter.itemCount

        adapter.addUser(user("Test", "User", ""))

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `addUser should ignore user with blank name and email`() {
        val initialSize = adapter.itemCount

        adapter.addUser(user("", "", "ignored@example.com"))

        assertEquals(initialSize, adapter.itemCount)
    }

    @Test
    fun `clear should remove all users`() {
        adapter.setUsers(listOf(user("John", "Doe", "john@example.com"), user("Jane", "Smith", "jane@example.com")))
        assertEquals(2, adapter.itemCount)

        adapter.clear()

        assertEquals(0, adapter.itemCount)
    }

    private fun user(firstName: String, lastName: String, email: String): DataItem = DataItem(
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