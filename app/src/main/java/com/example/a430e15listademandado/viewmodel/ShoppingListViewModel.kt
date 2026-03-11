package com.example.a430e15listademandado.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.a430e15listademandado.model.Category
import com.example.a430e15listademandado.model.ShoppingItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

class ShoppingListViewModel : ViewModel() {
    private val _allItems = MutableStateFlow<List<ShoppingItem>>(emptyList())
    private val _selectedCategory = MutableStateFlow<Category?>(null)
    private val _categories = MutableStateFlow<List<Category>>(emptyList())

    val categories: StateFlow<List<Category>> = _categories.asStateFlow()

    val items: StateFlow<List<ShoppingItem>> = combine(_allItems, _selectedCategory) { allItems, category ->
        if (category == null) {
            allItems
        } else {
            allItems.filter { it.category == category }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val checkedItems: StateFlow<List<ShoppingItem>> = _allItems.map { allItems ->
        allItems.filter { it.isChecked }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )


    init {
        val initialCategories = listOf(
            Category(1, "Abarrotes"),
            Category(2, "Limpieza"),
            Category(3, "Frutas y Verduras"),
            Category(4, "Carnes")
        )
        _categories.value = initialCategories

        _allItems.value = listOf(
            ShoppingItem(1, "Aceite", initialCategories[0], true),
            ShoppingItem(2, "Galletas", initialCategories[0], false),
            ShoppingItem(3, "Huevos", initialCategories[0], true),
            ShoppingItem(4, "Tomate", initialCategories[2], false),
            ShoppingItem(5, "Jabón", initialCategories[1], false)
        )
    }

    fun addItem(name: String, category: Category) {
        val newItem = ShoppingItem(
            id = (_allItems.value.maxOfOrNull { it.id } ?: 0) + 1,
            name = name,
            category = category
        )
        _allItems.value = _allItems.value + newItem
    }

    fun deleteItem(item: ShoppingItem) {
        _allItems.value = _allItems.value.filter { it.id != item.id }
    }

    fun toggleChecked(item: ShoppingItem) {
        _allItems.value = _allItems.value.map {
            if (it.id == item.id) {
                it.copy(isChecked = !it.isChecked)
            } else {
                it
            }
        }
    }

    fun filterByCategory(category: Category?) {
        _selectedCategory.value = category
    }

    fun addCategory(name: String) {
        val newCategory = Category(id = (_categories.value.maxOfOrNull { it.id } ?: 0) + 1, name = name)
        _categories.value = _categories.value + newCategory
    }

    fun deleteCategory(category: Category) {
        _categories.value = _categories.value.filter { it.id != category.id }
        _allItems.value = _allItems.value.filter { it.category.id != category.id }
    }
}
