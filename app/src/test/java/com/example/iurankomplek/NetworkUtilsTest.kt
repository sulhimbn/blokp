package com.example.iurankomplek

import android.content.Context
import android.net.ConnectivityManager
import com.example.iurankomplek.utils.NetworkUtils
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import android.app.Application
import org.junit.Assert.assertThrows

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [28])
class NetworkUtilsTest {

    @Test
    fun `isNetworkAvailable should not throw exception when called`() {
        // In unit tests, we're mainly checking that the function doesn't crash
        // Since we can't easily mock the ConnectivityManager with NetworkCapabilities,
        // we'll ensure the method can be called without throwing an exception
        val context = RuntimeEnvironment.getApplication().applicationContext
        
        // This may return false (no network) but shouldn't crash
        try {
            val result = NetworkUtils.isNetworkAvailable(context)
            // If we reach this point, no exception was thrown
        } catch (e: Exception) {
            // Fail the test if an exception was thrown
            org.junit.Assert.fail("NetworkUtils.isNetworkAvailable should not throw an exception: ${e.message}")
        }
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

