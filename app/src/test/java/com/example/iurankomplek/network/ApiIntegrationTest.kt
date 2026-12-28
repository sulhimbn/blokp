package com.example.iurankomplek.network

import com.example.iurankomplek.model.DataItem
import com.example.iurankomplek.model.PemanfaatanResponse
import com.example.iurankomplek.model.UserResponse
import org.junit.Assert.*
import org.junit.Test

class ApiIntegrationTest {

    @Test
    fun `api service should be created successfully`() {
        val apiService = ApiConfig.getApiService()
        assertNotNull(apiService)
    }

    @Test
    fun `response models should accept data list`() {
        val mockData = listOf(
            DataItem(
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
        )
        val userResponse = UserResponse(data = mockData)
        val pemanfaatanResponse = PemanfaatanResponse(data = mockData)

        assertNotNull(userResponse.data)
        assertEquals(1, userResponse.data.size)
        assertNotNull(pemanfaatanResponse.data)
        assertEquals(1, pemanfaatanResponse.data.size)
    }
}
