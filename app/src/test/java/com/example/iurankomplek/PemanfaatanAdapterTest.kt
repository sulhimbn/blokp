package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.PemanfaatanAdapter

import com.example.iurankomplek.model.DataItem
import org.junit.Before
import org.junit.Test
import org.junit.Assert.*

class PemanfaatanAdapterTest {

    private lateinit var adapter: PemanfaatanAdapter
    private lateinit var testData: MutableList<DataItem>

    @Before
    fun setup() {
        testData = mutableListOf()
        adapter = PemanfaatanAdapter(testData)
    }

    @Test
    fun `setPemanfaatan should update adapter data correctly`() {
        val newData = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50),
            createTestdataItem("Utilities", "Electricity bill", 200, 75)
        )

        adapter.setPemanfaatan(newData)

        assertEquals(newData.size, adapter.itemCount)
        assertEquals("Maintenance", adapter.pemanfaatan[0].pemanfaatan_iuran)
        assertEquals("Utilities", adapter.pemanfaatan[1].pemanfaatan_iuran)
    }

    @Test
    fun `itemCount should return correct count`() {
        assertEquals(0, adapter.itemCount)

        val newData = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50)
        )
        adapter.setPemanfaatan(newData)

        assertEquals(1, adapter.itemCount)
    }

    @Test
    fun `adapter should initialize with empty list using default constructor`() {
        val emptyAdapter = PemanfaatanAdapter()
        
        assertEquals(0, emptyAdapter.itemCount)
    }

    @Test
    fun `PemanfaatanDiffCallback should identify same items correctly`() {
        val oldList = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50)
        )
        val newList = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50) // Same pemanfaatan_iuran
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertTrue(diffCallback.areContentsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different items correctly`() {
        val oldList = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50)
        )
        val newList = listOf(
            createTestdataItem("Utilities", "Electricity bill", 200, 75) // Different pemanfaatan_iuran
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertFalse(diffCallback.areItemsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different contents correctly`() {
        val oldList = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50)
        )
        val newList = listOf(
            createTestdataItem("Maintenance", "Repair work updated", 150, 60) // Same pemanfaatan_iuran but different other fields
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0)) // Same pemanfaatan_iuran
        assertFalse(diffCallback.areContentsTheSame(0, 0)) // Different overall content
    }

    @Test
    fun `PemanfaatanDiffCallback should return correct list sizes`() {
        val oldList = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50),
            createTestdataItem("Utilities", "Electricity bill", 200, 75)
        )
        val newList = listOf(
            createTestdataItem("Maintenance", "Repair work", 100, 50)
        )

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertEquals(2, diffCallback.getOldListSize())
        assertEquals(1, diffCallback.getNewListSize())
    }

    private fun createTestdataItem(
        pemanfaatan: String,
        description: String,
        totalIuranRekap: Int,
        pengeluaran: Int
    ): DataItem {
        return dataItem(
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

private fun dataItem(
    first_name: String? = null,
    last_name: String? = null,
    email: String? = null,
    alamat: String? = null,
    iuran_perwarga: Int = 0,
    total_iuran_rekap: Int = 0,
    jumlah_iuran_bulanan: Int = 0,
    total_iuran_individu: Int = 0,
    pengeluaran_iuran_warga: Int = 0,
    pemanfaatan_iuran: String? = null,
    avatar: String? = null
): com.example.iurankomplek.model.DataItem =
    com.example.iurankomplek.model.DataItem(first_name, last_name, email, alamat, iuran_perwarga, total_iuran_rekap, jumlah_iuran_bulanan, total_iuran_individu, pengeluaran_iuran_warga, pemanfaatan_iuran, avatar)

