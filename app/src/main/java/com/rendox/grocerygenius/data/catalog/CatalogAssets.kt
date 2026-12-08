package com.rendox.grocerygenius.data.catalog

import android.graphics.Color
import com.rendox.grocerygenius.database.category.CategoryEntity
import com.rendox.grocerygenius.database.product.ProductEntity
import com.rendox.grocerygenius.database.store.StoreEntity
import kotlinx.serialization.Serializable

@Serializable
data class CategoryAsset(
    val id: String,
    val name: String,
    val sortingPriority: Long
)

@Serializable
data class ProductAsset(
    val id: String,
    val name: String,
    val iconId: String? = null,
    val categoryId: String? = null,
    val isDefault: Boolean
)

@Serializable
data class StoreAsset(
    val id: String,
    val name: String,
    val colorHex: String,
    val sortingPriority: Long
)

fun CategoryAsset.asEntity() = CategoryEntity(
    id = id,
    name = name,
    sortingPriority = sortingPriority,
    defaultSortingPriority = sortingPriority
)

fun ProductAsset.asEntity() = ProductEntity(
    id = id,
    name = name,
    categoryId = categoryId,
    iconFileName = iconId,
    isDefault = isDefault
)

fun StoreAsset.asEntity() = StoreEntity(
    id = id,
    name = name,
    colorArgb = Color.parseColor(colorHex),
    sortingPriority = sortingPriority
)
