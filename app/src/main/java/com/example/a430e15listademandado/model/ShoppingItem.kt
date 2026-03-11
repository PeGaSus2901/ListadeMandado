package com.example.a430e15listademandado.model

data class ShoppingItem(
    val id: Int,
    val name: String,
    val category: Category,
    var isChecked: Boolean = false
)
