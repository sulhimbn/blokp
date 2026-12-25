package com.example.iurankomplek.model

data class DataItem(
    val first_name : String? = "",
    val last_name: String? = "",
    val email: String? = "",
    val alamat: String? = "",
    val iuran_perwarga: Int = 0,
    val total_iuran_rekap: Int = 0,
    val jumlah_iuran_bulanan: Int = 0,
    val total_iuran_individu: Int = 0,
    val pengeluaran_iuran_warga: Int = 0,
    val pemanfaatan_iuran: String? = "",
    val avatar: String? = ""
)