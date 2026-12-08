package com.rendox.grocerygenius.model

data class Store(
    val id: String,
    val name: String,
    val colorArgb: Int,
    val sortingPriority: Long = 0L
)
