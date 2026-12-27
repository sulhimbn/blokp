package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.PemanfaatanAdapter
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Test
import org.junit.Assert.*

class PemanfaatanAdapterTest {

    @Test
    fun `setPemanfaatan should update adapter data correctly`() = runTest {
        val newData = listOf(
            createTestDataItem("Maintenance", "Repair work", 100, 50),
            createTestDataItem("Utilities", "Electricity bill", 200, 75)
        )

        val adapter = PemanfaatanAdapter(mutableListOf(), this)
        adapter.setPemanfaatan(newData)
        advanceUntilIdle()

        assertEquals(newData.size, adapter.itemCount)
        assertEquals("Maintenance", adapter.currentPemanfaatan[0].pemanfaatan_iuran)
        assertEquals("Utilities", adapter.currentPemanfaatan[1].pemanfaatan_iuran)
    }

    @Test
    fun `itemCount should return correct count`() = runTest {
        val adapter = PemanfaatanAdapter(mutableListOf(), this)
        assertEquals(0, adapter.itemCount)

        val newData = listOf(createTestDataItem("Maintenance", "Repair work", 100, 50))
        adapter.setPemanfaatan(newData)
        advanceUntilIdle()

        assertEquals(1, adapter.itemCount)
    }

    @Test
    fun `adapter should initialize with empty list using scope constructor`() = runTest {
        val emptyAdapter = PemanfaatanAdapter(mutableListOf(), this)

        assertEquals(0, emptyAdapter.itemCount)
    }

    @Test
    fun `PemanfaatanDiffCallback should identify same items correctly`() = runTest {
        val oldList = listOf(createTestDataItem("Maintenance", "Repair work", 100, 50))
        val newList = listOf(
            createTestDataItem("Maintenance", "Repair work", 100, 50)
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertTrue(diffCallback.areContentsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different items correctly`() = runTest {
        val oldList = listOf(createTestDataItem("Maintenance", "Repair work", 100, 50))
        val newList = listOf(
            createTestDataItem("Utilities", "Electricity bill", 200, 75)
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertFalse(diffCallback.areItemsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different contents correctly`() = runTest {
        val oldList = listOf(createTestDataItem("Maintenance", "Repair work", 100, 50))
        // Same identity fields (email, name, pemanfaatan, pengeluaran) but different content.
        val newList = listOf(
            createTestDataItem("Maintenance", "Repair work", 150, 50)
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertFalse(diffCallback.areContentsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should return correct list sizes`() = runTest {
        val oldList = listOf(
            createTestDataItem("Maintenance", "Repair work", 100, 50),
            createTestDataItem("Utilities", "Electricity bill", 200, 75)
        )
        val newList = listOf(
            createTestDataItem("Maintenance", "Repair work", 100, 50)
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertEquals(2, diffCallback.getOldListSize())
        assertEquals(1, diffCallback.getNewListSize())
    }

    private fun createTestDataItem(
        pemanfaatan: String,
        description: String,
        totalIuranRekap: Int,
        pengeluaran: Int
    ): DataItem {
        return DataItem(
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
    }
}
