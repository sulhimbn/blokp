package com.example.iurankomplek.model

data class PemanfaatanResponse(
    val data: List<DataItem> = emptyList(),
    val success: Boolean = true,
    val message: String = "",
    val status: String = "success"
)
