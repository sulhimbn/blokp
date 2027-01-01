package com.example.iurankomplek.model

data class WorkOrder(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val priority: String = "",
    val status: String = "",
    val vendorId: String? = null,
    val vendorName: String? = null,
    val assignedAt: String? = null,
    val scheduledDate: String? = null,
    val completedAt: String? = null,
    val estimatedCost: Double = 0.0,
    val actualCost: Double = 0.0,
    val propertyId: String = "",
    val reporterId: String = "",
    val createdAt: String = "",
    val updatedAt: String = "",
    val attachments: List<String> = emptyList(),
    val notes: List<String> = emptyList()
)