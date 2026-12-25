package com.example.iurankomplek.utils

import org.junit.Assert.*
import org.junit.Test

class DataValidatorTest {

    @Test
    fun sanitizeNameReturnsUnknownForNull() {
        assertEquals("Unknown", DataValidator.sanitizeName(null))
    }

    @Test
    fun sanitizeNameReturnsUnknownForBlank() {
        assertEquals("Unknown", DataValidator.sanitizeName("   "))
    }

    @Test
    fun sanitizeNameTrimsAndReturnsValid() {
        assertEquals("John", DataValidator.sanitizeName("  John  "))
    }

    @Test
    fun sanitizeEmailReturnsInvalidForNull() {
        assertEquals("invalid@email.com", DataValidator.sanitizeEmail(null))
    }

    @Test
    fun sanitizeEmailReturnsValidForValidEmail() {
        assertEquals("john@example.com", DataValidator.sanitizeEmail("john@example.com"))
    }

    @Test
    fun sanitizeEmailReturnsInvalidForBadFormat() {
        assertEquals("invalid@email.com", DataValidator.sanitizeEmail("not-an-email"))
    }

    @Test
    fun sanitizeAddressReturnsAddressNotAvailableForNull() {
        assertEquals("Address not available", DataValidator.sanitizeAddress(null))
    }

    @Test
    fun formatCurrencyFormatsPositiveAmount() {
        assertEquals("Rp.150,000", DataValidator.formatCurrency(150000))
    }

    @Test
    fun formatCurrencyReturnsZeroForNegative() {
        assertEquals("Rp.0", DataValidator.formatCurrency(-100))
    }

    @Test
    fun formatCurrencyReturnsZeroForNull() {
        assertEquals("Rp.0", DataValidator.formatCurrency(null))
    }

    @Test
    fun isValidUrlAcceptsHttps() {
        assertTrue(DataValidator.isValidUrl("https://example.com"))
    }

    @Test
    fun isValidUrlAcceptsHttp() {
        assertTrue(DataValidator.isValidUrl("http://example.com"))
    }

    @Test
    fun isValidUrlRejectsNull() {
        assertFalse(DataValidator.isValidUrl(null))
    }

    @Test
    fun isValidUrlRejectsFtp() {
        assertFalse(DataValidator.isValidUrl("ftp://example.com"))
    }
}
