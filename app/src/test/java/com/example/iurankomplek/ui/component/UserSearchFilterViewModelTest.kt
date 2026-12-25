package com.example.iurankomplek.ui.component

import com.example.iurankomplek.model.DataItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.test.resetMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class UserSearchFilterViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() {
        kotlinx.coroutines.Dispatchers.setMain(dispatcher)
    }

    @After
    fun tearDown() {
        kotlinx.coroutines.Dispatchers.resetMain()
    }

    private fun item(
        firstName: String = "John",
        lastName: String = "Doe",
        email: String = "john@example.com",
        alamat: String = "123 Main St",
        individu: Int = 150
    ): DataItem {
        return DataItem(
            first_name = firstName,
            last_name = lastName,
            email = email,
            alamat = alamat,
            iuran_perwarga = 100,
            total_iuran_rekap = 500,
            jumlah_iuran_bulanan = 200,
            total_iuran_individu = individu,
            pengeluaran_iuran_warga = 50,
            pemanfaatan_iuran = "Maintenance",
            avatar = null
        )
    }

    @Test
    fun searchFiltersByFirstName() = runTest {
        val vm = UserSearchFilterViewModel()
        vm.setItems(listOf(item("John", "Doe"), item("Jane", "Smith")))
        vm.setSearchQuery("Jane")
        advanceUntilIdle()
        assertEquals(1, vm.filteredItems.value.size)
        assertEquals("Jane", vm.filteredItems.value.first().first_name)
        assertTrue(vm.isFilterActive.value)
    }

    @Test
    fun searchFiltersByEmail() = runTest {
        val vm = UserSearchFilterViewModel()
        vm.setItems(listOf(item(email = "john@example.com"), item(email = "jane@example.com")))
        vm.setSearchQuery("jane")
        advanceUntilIdle()
        assertEquals(1, vm.filteredItems.value.size)
        assertEquals("jane@example.com", vm.filteredItems.value.first().email)
    }

    @Test
    fun emptyQueryShowsAllItems() = runTest {
        val vm = UserSearchFilterViewModel()
        vm.setItems(listOf(item(), item(), item()))
        vm.setSearchQuery("")
        assertEquals(3, vm.filteredItems.value.size)
        assertFalse(vm.isFilterActive.value)
    }

    @Test
    fun sortByNameAsc() = runTest {
        val vm = UserSearchFilterViewModel()
        vm.setItems(listOf(item("Zara", "Doe"), item("Alan", "Smith")))
        vm.setSortOption(SortOption.NAME_ASC)
        assertEquals("Alan", vm.filteredItems.value.first().first_name)
        assertEquals("Zara", vm.filteredItems.value.last().first_name)
    }

    @Test
    fun sortByNameDesc() = runTest {
        val vm = UserSearchFilterViewModel()
        vm.setItems(listOf(item("Alan", "Smith"), item("Zara", "Doe")))
        vm.setSortOption(SortOption.NAME_DESC)
        assertEquals("Zara", vm.filteredItems.value.first().first_name)
        assertEquals("Alan", vm.filteredItems.value.last().first_name)
    }

    @Test
    fun clearFiltersResetsState() = runTest {
        val vm = UserSearchFilterViewModel()
        vm.setItems(listOf(item("Jane", "Smith")))
        vm.setSearchQuery("Jane")
        assertTrue(vm.isFilterActive.value)
        vm.clearFilters()
        assertEquals("", vm.searchQuery.value)
        assertEquals(SortOption.NAME_ASC, vm.sortOption.value)
        assertFalse(vm.isFilterActive.value)
        assertEquals(1, vm.filteredItems.value.size)
    }
}
