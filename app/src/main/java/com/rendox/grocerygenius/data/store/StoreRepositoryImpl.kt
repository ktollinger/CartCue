package com.rendox.grocerygenius.data.store

import com.rendox.grocerygenius.data.model.asEntity
import com.rendox.grocerygenius.data.model.asExternalModel
import com.rendox.grocerygenius.database.store.StoreDao
import com.rendox.grocerygenius.model.Store
import java.util.UUID
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class StoreRepositoryImpl @Inject constructor(
    private val storeDao: StoreDao
) : StoreRepository {
    override fun getAllStores(): Flow<List<Store>> = storeDao.getAllStores().map { entities ->
        entities.map { it.asExternalModel() }
    }

    override suspend fun createStore(
        name: String,
        colorArgb: Int
    ): Store {
        val nextPriority = storeDao.getMaxSortingPriority() + 1L
        val store = Store(
            id = UUID.randomUUID().toString(),
            name = name.trim(),
            colorArgb = colorArgb,
            sortingPriority = nextPriority
        )
        storeDao.upsertStore(store.asEntity())
        return store
    }

    override suspend fun updateStore(store: Store) {
        storeDao.upsertStore(store.copy(name = store.name.trim()).asEntity())
    }

    override suspend fun deleteStoreById(storeId: String) {
        storeDao.deleteStoreById(storeId)
    }
}
