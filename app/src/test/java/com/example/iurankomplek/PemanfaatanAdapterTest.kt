package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.PemanfaatanAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import org.junit.Assert.assertEquals
import org.junit.Test

class PemanfaatanAdapterTest {

    private fun newItem(name: String, amount: Int): DataItem =
        DataItem(
            first_name = name,
            pemanfaatan_iuran = name,
            pengeluaran_iuran_warga = amount,
            avatar = ""
        )

    @Test
    fun `itemCount should start at zero for empty list`() {
        val testData = mutableListOf<DataItem>()
        val adapter = PemanfaatanAdapter(testData, CoroutineScope(SupervisorJob()))
        assertEquals(0, adapter.itemCount)
    }

    @Test
    fun `itemCount should reflect pre-populated list`() {
        val testData = mutableListOf(newItem("Maintenance", 100), newItem("Utilities", 200))
        val adapter = PemanfaatanAdapter(testData, CoroutineScope(SupervisorJob()))
        assertEquals(2, adapter.itemCount)
    }
}
