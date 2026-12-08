package com.rendox.grocerygenius.data.model

import com.rendox.grocerygenius.database.product.CombinedProduct
import com.rendox.grocerygenius.database.product.ProductEntity
import com.rendox.grocerygenius.model.Category
import com.rendox.grocerygenius.model.IconReference
import com.rendox.grocerygenius.model.Product
import com.rendox.grocerygenius.model.Store

fun Product.asEntity() = ProductEntity(
    id = id,
    name = name,
    categoryId = category?.id,
    iconFileName = icon?.uniqueFileName,
    isDefault = isDefault,
    preferredStoreId = preferredStore?.id
)

fun CombinedProduct.asExternalModel() = Product(
    id = id,
    name = name,
    icon = icon,
    category = category,
    isDefault = isDefault,
    preferredStore = preferredStore
)

val CombinedProduct.icon
    get() = when {
        iconId != null && iconFilePath != null -> IconReference(
            uniqueFileName = iconId,
            filePath = iconFilePath,
            name = this.name
        )

        else -> null
    }

val CombinedProduct.category
    get() = when {
        categoryId != null &&
            categoryName != null &&
            categorySortingPriority != null -> Category(
            id = categoryId,
            name = categoryName,
            sortingPriority = categorySortingPriority
        )

        else -> null
    }

val CombinedProduct.preferredStore
    get() = when {
        preferredStoreId != null &&
            preferredStoreName != null &&
            preferredStoreColorArgb != null &&
            preferredStoreSortingPriority != null -> Store(
            id = preferredStoreId,
            name = preferredStoreName,
            colorArgb = preferredStoreColorArgb,
            sortingPriority = preferredStoreSortingPriority
        )

        else -> null
    }
