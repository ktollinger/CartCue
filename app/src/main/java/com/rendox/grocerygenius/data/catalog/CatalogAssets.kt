package com.rendox.grocerygenius.data.catalog

import com.rendox.grocerygenius.database.category.CategoryEntity
import com.rendox.grocerygenius.database.product.ProductEntity
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class CategoryAsset(
    val id: String,
    val name: String,
    val sortingPriority: Long
)

@JsonClass(generateAdapter = true)
data class ProductAsset(
    val id: String,
    val name: String,
    val iconId: String?,
    val categoryId: String?,
    val isDefault: Boolean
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
