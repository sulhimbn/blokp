package com.example.iurankomplek.model

data class UserResponse(
    val data: List<DataItem>,
    val success: Boolean = true,
    val message: String = "",
    val status: String = "success"
)