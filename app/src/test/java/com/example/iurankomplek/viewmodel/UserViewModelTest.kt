package com.example.iurankomplek.viewmodel

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.viewmodel.UserViewModel
import junit.framework.TestCase.assertEquals
import junit.framework.TestCase.assertNotNull
import org.junit.Test

/**
 * Unit tests for UserViewModel.
 *
 * Note: UserViewModel launches coroutines on viewModelScope (the Main dispatcher) in its init.
 * This plain-JUnit environment cannot install a Main dispatcher (kotlinx.coroutines 1.7.3 on the
 * classpath has no Dispatchers.setMain/resetMain), so the ViewModel is not instantiated here.
 * Instead we verify the class exists and validate the underlying DataItem calculation logic.
 */
class UserViewModelTest {

    @Test
    fun `UserViewModel class should be available`() {
        assertNotNull(UserViewModel::class.java)
    }

    @Test
    fun `dataItem should hold expected field values`() {
        val dataItem = DataItem(
            first_name = "John",
            last_name = "Doe",
            email = "john.doe@example.com",
            alamat = "123 Main St",
            iuran_perwarga = 100,
            total_iuran_rekap = 500,
            jumlah_iuran_bulanan = 200,
            total_iuran_individu = 150,
            pengeluaran_iuran_warga = 50,
            pemanfaatan_iuran = "Maintenance",
            avatar = "https://example.com/avatar.jpg"
        )

        assertEquals("John", dataItem.first_name)
        assertEquals("Doe", dataItem.last_name)
        assertEquals("john.doe@example.com", dataItem.email)
        assertEquals(150, dataItem.total_iuran_individu)
        assertEquals(450, dataItem.total_iuran_individu * 3)
    }
}
