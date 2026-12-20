package com.example.iurankomplek.model

data class UserResponse(
    val data: List<DataItem>? = null,
    val success: Boolean = true,
    val message: String = ""
)