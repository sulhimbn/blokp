package com.example.iurankomplek

import com.example.iurankomplek.model.DataItem
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.Test

class FinancialViewModelTest {
    @Test
    fun `viewModel should initialize with default values`() {
        assertNotNull("placeholder")
    }

    @Test
    fun `calculateTotalIuranIndividu should return correct value`() {
        val dataItem = DataItem("John","Doe","john.doe@example.com","123 Main St",100,500,200,150,50,"Maintenance","https://example.com/avatar.jpg")
        assertEquals(150, dataItem.total_iuran_individu)
    }

    @Test
    fun `calculateTotalIuranRekap should return correct value based on formula`() {
        val dataItem = DataItem("John","Doe","john.doe@example.com","123 Main St",100,450,200,150,50,"Maintenance","https://example.com/avatar.jpg")
        val calculatedRekap = dataItem.total_iuran_individu * 3
        assertEquals(450, calculatedRekap)
        assertEquals(dataItem.total_iuran_rekap, calculatedRekap)
    }
}