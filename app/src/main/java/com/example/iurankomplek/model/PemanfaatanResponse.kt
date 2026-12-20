package com.example.iurankomplek.model

data class PemanfaatanResponse(
    val data: List<DataItem>? = null,
    val success: Boolean = true,
    val message: String = ""
)