package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.PemanfaatanAdapter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class PemanfaatanAdapterTest {

    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun teardown() {
        Dispatchers.resetMain()
    }

    private fun newDataItem(
        pemanfaatan: String = "Maintenance",
        pengeluaran: Int = 50
    ): DataItem {
        return DataItem(
            first_name = "Test",
            last_name = "User",
            email = "test@example.com",
            alamat = "Test Address",
            iuran_perwarga = 100,
            total_iuran_rekap = 100,
            jumlah_iuran_bulanan = 200,
            total_iuran_individu = 150,
            pengeluaran_iuran_warga = pengeluaran,
            pemanfaatan_iuran = pemanfaatan,
            avatar = "https://example.com/avatar.jpg"
        )
    }

    @Test
    fun `setPemanfaatan should update adapter item count`() = runTest(testDispatcher) {
        val adapter = PemanfaatanAdapter(mutableListOf(), this)
        val newData = listOf(newDataItem("Maintenance", 50), newDataItem("Utilities", 75))

        adapter.setPemanfaatan(newData)
        advanceUntilIdle()

        assertEquals(newData.size, adapter.itemCount)
    }

    @Test
    fun `itemCount should return correct count`() = runTest(testDispatcher) {
        val adapter = PemanfaatanAdapter(mutableListOf(), this)
        assertEquals(0, adapter.itemCount)

        adapter.setPemanfaatan(listOf(newDataItem("Maintenance", 50)))
        advanceUntilIdle()

        assertEquals(1, adapter.itemCount)
    }

    @Test
    fun `adapter should initialize with empty list using scope constructor`() = runTest(testDispatcher) {
        val emptyAdapter = PemanfaatanAdapter(this)
        assertEquals(0, emptyAdapter.itemCount)
    }

    @Test
    fun `PemanfaatanDiffCallback should identify same items correctly`() {
        val oldList = listOf(newDataItem("Maintenance", 50))
        val newList = listOf(newDataItem("Maintenance", 50))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertTrue(diffCallback.areContentsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different items correctly`() {
        val oldList = listOf(newDataItem("Maintenance", 50))
        val newList = listOf(newDataItem("Utilities", 75))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertFalse(diffCallback.areItemsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should return correct list sizes`() {
        val oldList = listOf(newDataItem("Maintenance", 50), newDataItem("Utilities", 75))
        val newList = listOf(newDataItem("Maintenance", 50))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertEquals(2, diffCallback.getOldListSize())
        assertEquals(1, diffCallback.getNewListSize())
    }
}
