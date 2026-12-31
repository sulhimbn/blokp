package com.example.iurankomplek

import com.example.iurankomplek.model.Vendor
import com.example.iurankomplek.presentation.adapter.VendorAdapter
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class VendorAdapterTest {

    private fun newVendor(id: String = "v1", name: String = "Vendor A"): Vendor {
        return Vendor(
            id = id,
            name = name,
            contactPerson = "Contact",
            phoneNumber = "123",
            email = "v@example.com",
            specialty = "plumbing",
            address = "Addr",
            licenseNumber = "LIC",
            insuranceInfo = "INS",
            certifications = emptyList(),
            rating = 4.5,
            totalReviews = 10,
            contractStart = "2024-01-01",
            contractEnd = "2025-01-01",
            isActive = true
        )
    }

    @Test
    fun `itemCount starts at zero`() {
        val adapter = VendorAdapter { /* no-op click */ }
        assertEquals(0, adapter.itemCount)
    }

    @Test
    fun `submitList updates item count`() {
        val adapter = VendorAdapter { }
        val vendors = listOf(newVendor("v1", "A"), newVendor("v2", "B"))

        adapter.submitList(vendors)

        assertEquals(2, adapter.itemCount)
    }

    @Test
    fun `submitList with empty list`() {
        val adapter = VendorAdapter { }
        adapter.submitList(listOf(newVendor("v1", "A")))
        assertEquals(1, adapter.itemCount)

        adapter.submitList(emptyList())
        assertEquals(0, adapter.itemCount)
    }

    @Test
    fun `VendorDiffCallback identifies same items by id`() {
        val oldItem = newVendor("v1", "A")
        val newItem = newVendor("v1", "Changed Name") // same id, different contents

        val callback = VendorAdapter.VendorDiffCallback()

        assertTrue(callback.areItemsTheSame(oldItem, newItem))
        assertFalse(callback.areContentsTheSame(oldItem, newItem))
    }
}
