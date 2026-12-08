package com.rendox.grocerygenius.data.model

import com.rendox.grocerygenius.database.store.StoreEntity
import com.rendox.grocerygenius.model.Store

fun StoreEntity.asExternalModel() = Store(
    id = id,
    name = name,
    colorArgb = colorArgb,
    sortingPriority = sortingPriority
)

fun Store.asEntity() = StoreEntity(
    id = id,
    name = name,
    colorArgb = colorArgb,
    sortingPriority = sortingPriority
)
