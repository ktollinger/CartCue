package com.rendox.grocerygenius.database.store

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface StoreDao {
    @Query("SELECT * FROM StoreEntity ORDER BY sortingPriority ASC, name COLLATE NOCASE ASC")
    fun getAllStores(): Flow<List<StoreEntity>>

    @Query("SELECT COUNT(*) FROM StoreEntity")
    suspend fun getStoreCount(): Int

    @Query("SELECT COALESCE(MAX(sortingPriority), -1) FROM StoreEntity")
    suspend fun getMaxSortingPriority(): Long

    @Upsert
    suspend fun upsertStore(store: StoreEntity)

    @Upsert
    suspend fun upsertStores(stores: List<StoreEntity>)

    @Query("DELETE FROM StoreEntity WHERE id = :storeId")
    suspend fun deleteStoreById(storeId: String)
}
