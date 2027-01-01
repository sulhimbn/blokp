package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.PemanfaatanAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class PemanfaatanAdapterTest {
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun awaitCount(scope: TestScope, adapter: androidx.recyclerview.widget.RecyclerView.Adapter<*>, expected: Int) {
        repeat(100) {
            if (adapter.itemCount == expected) return
            scope.advanceUntilIdle()
            Thread.sleep(5)
        }
        assertEquals(expected, adapter.itemCount)
    }

    private fun item(
        pemanfaatan: String,
        description: String,
        totalIuranRekap: Int,
        pengeluaran: Int
    ): DataItem = DataItem(
        first_name = "Test",
        last_name = "User",
        email = "test@example.com",
        alamat = "Test Address",
        iuran_perwarga = 100,
        total_iuran_rekap = totalIuranRekap,
        jumlah_iuran_bulanan = 200,
        total_iuran_individu = 150,
        pengeluaran_iuran_warga = pengeluaran,
        pemanfaatan_iuran = pemanfaatan,
        avatar = "https://example.com/avatar.jpg"
    )

    @Test
    fun `setPemanfaatan should update adapter data correctly`() = runTest(testDispatcher) {
        val adapter = PemanfaatanAdapter(mutableListOf(), this)
        val recyclerView = RecyclerView(RuntimeEnvironment.getApplication())
        recyclerView.layoutManager = LinearLayoutManager(RuntimeEnvironment.getApplication())
        recyclerView.adapter = adapter
        val newData = listOf(
            item("Maintenance", "Repair work", 100, 50),
            item("Utilities", "Electricity bill", 200, 75)
        )

        adapter.setPemanfaatan(newData)
        awaitCount(this, adapter, 2)
    }

    @Test
    fun `itemCount should return correct count`() = runTest {
        val adapter = PemanfaatanAdapter(mutableListOf(), this)
        val recyclerView = RecyclerView(RuntimeEnvironment.getApplication())
        recyclerView.layoutManager = LinearLayoutManager(RuntimeEnvironment.getApplication())
        recyclerView.adapter = adapter
        assertEquals(0, adapter.itemCount)

        adapter.setPemanfaatan(listOf(item("Maintenance", "Repair work", 100, 50)))
        awaitCount(this, adapter, 1)
    }

    @Test
    fun `adapter should initialize with empty list using default constructor`() {
        val emptyAdapter = PemanfaatanAdapter(kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.Unconfined))
        assertEquals(0, emptyAdapter.itemCount)
    }

    @Test
    fun `PemanfaatanDiffCallback should identify same items correctly`() {
        val oldList = listOf(item("Maintenance", "Repair work", 100, 50))
        val newList = listOf(item("Maintenance", "Repair work", 100, 50))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertTrue(diffCallback.areContentsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different items correctly`() {
        val oldList = listOf(item("Maintenance", "Repair work", 100, 50))
        val newList = listOf(item("Utilities", "Electricity bill", 200, 75))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertFalse(diffCallback.areItemsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different contents correctly`() {
        val oldList = listOf(item("Maintenance", "Repair work", 100, 50))
        val newList = listOf(item("Maintenance", "Repair work updated", 150, 50))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertFalse(diffCallback.areContentsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should return correct list sizes`() {
        val oldList = listOf(
            item("Maintenance", "Repair work", 100, 50),
            item("Utilities", "Electricity bill", 200, 75)
        )
        val newList = listOf(item("Maintenance", "Repair work", 100, 50))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertEquals(2, diffCallback.getOldListSize())
        assertEquals(1, diffCallback.getNewListSize())
    }
}
