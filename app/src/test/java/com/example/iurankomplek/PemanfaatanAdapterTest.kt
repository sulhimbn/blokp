package com.example.iurankomplek

import android.content.Context
import android.widget.FrameLayout
import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.presentation.adapter.PemanfaatanAdapter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

/**
 * Tests for the pemanfaatan (financial usage) adapter using public API surface:
 * item count, empty default construction, and actual view binding.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class PemanfaatanAdapterTest {

    private lateinit var context: Context
    private lateinit var scope: CoroutineScope
    private lateinit var adapter: PemanfaatanAdapter

    @Before
    fun setup() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
        context = RuntimeEnvironment.getApplication()
        scope = CoroutineScope(Dispatchers.Unconfined)
        adapter = PemanfaatanAdapter(scope)
    }

    @After
    fun tearDown() {
        scope.cancel()
        Dispatchers.resetMain()
    }

    @Test
    fun `setPemanfaatan should update adapter data correctly`() {
        val newData = listOf(
            dataItem("Maintenance", "Repair work", 100, 50),
            dataItem("Utilities", "Electricity bill", 200, 75)
        )

        adapter.setPemanfaatan(newData)

        assertEquals(2, adapter.itemCount)
        val holder = adapter.onCreateViewHolder(FrameLayout(context), 0)
        adapter.onBindViewHolder(holder, 0)
        assertEquals("-Maintenance:", holder.binding.itemPemanfaatan.text)
        assertEquals("Rp.50", holder.binding.itemDanaPemanfaatan.text)
    }

    @Test
    fun `itemCount should return correct count`() {
        assertEquals(0, adapter.itemCount)

        adapter.setPemanfaatan(listOf(dataItem("Maintenance", "Repair work", 100, 50)))

        assertEquals(1, adapter.itemCount)
    }

    @Test
    fun `adapter should initialize with empty list using default constructor`() {
        val emptyAdapter = PemanfaatanAdapter(scope)

        assertEquals(0, emptyAdapter.itemCount)
    }

    @Test
    fun `PemanfaatanDiffCallback should identify same items correctly`() {
        val oldList = listOf(dataItem("Maintenance", "Repair work", 100, 50))
        val newList = listOf(dataItem("Maintenance", "Repair work", 100, 50))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertEquals(1, diffCallback.getOldListSize())
        assertEquals(1, diffCallback.getNewListSize())
        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertTrue(diffCallback.areContentsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different items correctly`() {
        val oldList = listOf(dataItem("Maintenance", "Repair work", 100, 50))
        val newList = listOf(dataItem("Utilities", "Electricity bill", 200, 75))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertFalse(diffCallback.areItemsTheSame(0, 0))
    }

    @Test
    fun `PemanfaatanDiffCallback should identify different contents correctly`() {
        val oldList = listOf(dataItem("Maintenance", "Repair work", 100, 50))
        val newList = listOf(dataItem("Maintenance", "Repair work updated", 150, 60))

        val diffCallback = PemanfaatanAdapter.PemanfaatanDiffCallback(oldList, newList)

        assertTrue(diffCallback.areItemsTheSame(0, 0))
        assertFalse(diffCallback.areContentsTheSame(0, 0))
    }

    private fun dataItem(
        pemanfaatan: String,
        description: String,
        totalIuranRekap: Int,
        pengeluaran: Int
    ): DataItem = DataItem(
        first_name = "",
        last_name = "",
        email = "user$pengeluaran@example.com",
        alamat = "Jl. Test",
        iuran_perwarga = totalIuranRekap,
        total_iuran_rekap = totalIuranRekap,
        jumlah_iuran_bulanan = totalIuranRekap,
        total_iuran_individu = totalIuranRekap,
        pengeluaran_iuran_warga = pengeluaran,
        pemanfaatan_iuran = "$pemanfaatan: $description",
        avatar = ""
    )
}