package com.example.iurankomplek

import com.example.iurankomplek.model.Vendor
import com.example.iurankomplek.presentation.adapter.VendorAdapter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Tests for the vendor adapter: diff-callback identity/content and async list
 * submission (ListAdapter updates on a background dispatcher).
 */
class VendorAdapterTest {

    @Test
    fun `diff callback should identify same items correctly`() {
        val vendor1 = vendor("1", "Plumbing Services Inc")
        val vendor2 = vendor("1", "Plumbing Services Updated")

        val diffCallback = VendorAdapter.VendorDiffCallback()

        assertTrue("Same ID should be the same item", diffCallback.areItemsTheSame(vendor1, vendor2))
        assertFalse("Different content should not be identical", diffCallback.areContentsTheSame(vendor1, vendor2))
    }

    @Test
    fun `diff callback should identify different items correctly`() {
        val vendor1 = vendor("1", "Plumbing Services Inc")
        val vendor2 = vendor("2", "Electrical Services Co")

        val diffCallback = VendorAdapter.VendorDiffCallback()

        assertFalse("Different IDs should be different items", diffCallback.areItemsTheSame(vendor1, vendor2))
    }

    @Test
    fun `submitList should eventually populate the adapter`() {
        val adapter = VendorAdapter { }

        adapter.submitList(listOf(vendor("1", "Plumbing Services Inc"), vendor("2", "Electrical Services Co")))

        val deadline = System.currentTimeMillis() + 3_000
        while (adapter.itemCount == 0 && System.currentTimeMillis() < deadline) {
            Thread.sleep(20)
        }

        assertEquals(2, adapter.itemCount)
    }

    private fun vendor(id: String, name: String, rating: Double = 4.5) = Vendor(
        id = id,
        name = name,
        contactPerson = "Contact $name",
        phoneNumber = "000-000-0000",
        email = "vendor$id@example.com",
        specialty = "general",
        address = "1 Test St",
        licenseNumber = "LIC-$id",
        insuranceInfo = "Insurance $id",
        certifications = listOf("Licensed"),
        rating = rating,
        totalReviews = 0,
        contractStart = "2024-01-01",
        contractEnd = "2024-12-31",
        isActive = true
    )
}