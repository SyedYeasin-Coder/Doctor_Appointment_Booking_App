package com.example.appointmentbookingapp.presentation.ui.sharedviewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SharedCategoryViewModel : ViewModel() {
    private val _selectedCategory = MutableStateFlow<String?>(null)
    val selectedCategory = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow<String?>(null)
    val searchQuery = _searchQuery.asStateFlow()

    fun setSelectedCategory(category: String?) {
        _selectedCategory.value = category
        _searchQuery.value = null // Clear search when category is picked
    }

    fun setSearchQuery(query: String?) {
        _searchQuery.value = query
        _selectedCategory.value = null // Clear category when searching
    }
}