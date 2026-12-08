package com.rendox.grocerygenius.data.store

import com.rendox.grocerygenius.model.Store
import kotlinx.coroutines.flow.Flow

interface StoreRepository {
    fun getAllStores(): Flow<List<Store>>
    suspend fun createStore(
        name: String,
        colorArgb: Int
    ): Store
    suspend fun updateStore(store: Store)
    suspend fun deleteStoreById(storeId: String)
}
