package com.rendox.grocerygenius.database.store

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity
data class StoreEntity(
    @PrimaryKey val id: String,
    val name: String,
    val colorArgb: Int,
    val sortingPriority: Long
)
