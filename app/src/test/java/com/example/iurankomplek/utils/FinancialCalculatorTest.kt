package com.example.iurankomplek.utils

import com.example.iurankomplek.model.DataItem
import org.junit.Assert.*
import org.junit.Test

class FinancialCalculatorTest {

    private fun item(
        iuranPerwarga: Int = 100,
        jumlahIuranBulanan: Int = 200,
        totalIuranIndividu: Int = 150,
        pengeluaranIuranWarga: Int = 50,
        totalIuranRekap: Int = 500
    ): DataItem {
        return DataItem(
            first_name = "John",
            last_name = "Doe",
            email = "john@example.com",
            alamat = "123 Main St",
            iuran_perwarga = iuranPerwarga,
            jumlah_iuran_bulanan = jumlahIuranBulanan,
            total_iuran_individu = totalIuranIndividu,
            pengeluaran_iuran_warga = pengeluaranIuranWarga,
            total_iuran_rekap = totalIuranRekap,
            pemanfaatan_iuran = "Maintenance",
            avatar = null
        )
    }

    @Test
    fun calculateTotalIuranBulananSumsValues() {
        val items = listOf(item(100), item(200), item(300))
        assertEquals(600, FinancialCalculator.calculateTotalIuranBulanan(items))
    }

    @Test
    fun calculateTotalPengeluaranSumsValues() {
        val items = listOf(item(pengeluaranIuranWarga = 50), item(pengeluaranIuranWarga = 75))
        assertEquals(125, FinancialCalculator.calculateTotalPengeluaran(items))
    }

    @Test
    fun calculateTotalIuranIndividuMultipliesByMultiplier() {
        val items = listOf(item(totalIuranIndividu = 150))
        assertEquals(150 * 3, FinancialCalculator.calculateTotalIuranIndividu(items))
    }

    @Test
    fun calculateRekapIuranIsNonNegative() {
        val items = listOf(
            item(totalIuranIndividu = 150, pengeluaranIuranWarga = 50)
        )
        val result = FinancialCalculator.calculateRekapIuran(items)
        assertTrue(result >= 0)
    }

    @Test
    fun validateDataItemsReturnsTrueForValidItems() {
        val items = listOf(item(), item())
        assertTrue(FinancialCalculator.validateDataItems(items))
    }

    @Test
    fun validateDataItemsReturnsFalseForNegativeIuran() {
        val items = listOf(item(iuranPerwarga = -100))
        assertFalse(FinancialCalculator.validateDataItems(items))
    }
}
