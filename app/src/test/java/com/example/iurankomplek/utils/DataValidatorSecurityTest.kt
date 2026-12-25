package com.example.iurankomplek.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DataValidatorSecurityTest {

    @Test
    fun isValidUrlRejectsJavaScriptScheme() {
        assertFalse(DataValidator.isValidUrl("javascript:alert(1)"))
    }

    @Test
    fun isValidUrlRejectsFileScheme() {
        assertFalse(DataValidator.isValidUrl("file:///etc/passwd"))
    }

    @Test
    fun isValidUrlRejectsDataScheme() {
        assertFalse(DataValidator.isValidUrl("data:text/html,<script>alert(1)</script>"))
    }

    @Test
    fun isValidUrlRejectsNullAndBlank() {
        assertFalse(DataValidator.isValidUrl(null))
        assertFalse(DataValidator.isValidUrl(""))
        assertFalse(DataValidator.isValidUrl("   "))
    }

    @Test
    fun isValidUrlAcceptsValidHttps() {
        assertTrue(DataValidator.isValidUrl("https://api.apispreadsheets.com"))
    }

    @Test
    fun sanitizeNameNeutralizesLongInput() {
        val longName = "A".repeat(200)
        val result = DataValidator.sanitizeName(longName)
        assertTrue(result.length <= Constants.Validation.MAX_NAME_LENGTH)
    }

    @Test
    fun sanitizeEmailRejectsInvalidFormat() {
        assertEquals("invalid@email.com", DataValidator.sanitizeEmail("user@"))
        assertEquals("invalid@email.com", DataValidator.sanitizeEmail("notanemail"))
        assertEquals("invalid@email.com", DataValidator.sanitizeEmail("@example.com"))
    }

    @Test
    fun sanitizeAddressRejectsOverlongInput() {
        val longAddr = "B".repeat(300)
        val result = DataValidator.sanitizeAddress(longAddr)
        assertEquals("Address not available", result)
    }
}
