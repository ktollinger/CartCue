package com.rendox.grocerygenius.data.model

import com.rendox.grocerygenius.database.grocery.CombinedGrocery
import com.rendox.grocerygenius.model.Category
import com.rendox.grocerygenius.model.Grocery
import com.rendox.grocerygenius.model.IconReference
import com.rendox.grocerygenius.model.Store

fun CombinedGrocery.asExternalModel() = Grocery(
    productId = productId,
    name = name,
    purchased = purchased,
    description = description,
    icon = icon,
    category = category,
    purchasedLastModified = purchasedLastModified,
    productIsDefault = productIsDefault,
    preferredStore = preferredStore
)

val CombinedGrocery.icon
    get() = when {
        iconId != null && iconFilePath != null -> IconReference(
            uniqueFileName = iconId,
            filePath = iconFilePath,
            name = this.name
        )

        else -> null
    }

val CombinedGrocery.category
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

val CombinedGrocery.preferredStore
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
