package com.example.iurankomplek.ui.component

import com.example.iurankomplek.model.DataItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

class SearchFilterStateTest {

    @Test
    fun defaultStateIsInactive() {
        val state = SearchFilterState()
        assertEquals("", state.searchQuery)
        assertEquals(SortOption.NAME_ASC, state.sortOption)
        assertFalse(state.isFilterActive)
    }

    @Test
    fun sortOptionDisplayNames() {
        assertEquals("Name (A-Z)", SortOption.NAME_ASC.displayName)
        assertEquals("Amount (High-Low)", SortOption.AMOUNT_HIGH.displayName)
        assertEquals("Newest First", SortOption.DATE_NEWEST.displayName)
    }
}
