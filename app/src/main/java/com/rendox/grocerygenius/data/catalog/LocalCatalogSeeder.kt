package com.rendox.grocerygenius.data.catalog

import android.content.Context
import com.rendox.grocerygenius.database.category.CategoryDao
import com.rendox.grocerygenius.database.groceryicon.IconDao
import com.rendox.grocerygenius.database.groceryicon.IconEntity
import com.rendox.grocerygenius.database.product.ProductDao
import com.rendox.grocerygenius.database.store.StoreDao
import com.rendox.grocerygenius.datastore.ChangeListVersionsDataSource
import com.rendox.grocerygenius.di.Dispatcher
import com.rendox.grocerygenius.di.GroceryGeniusDispatchers
import com.rendox.grocerygenius.filestorage.AssetToFileSaver
import com.rendox.grocerygenius.filestorage.JsonAssetDecoder
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.builtins.ListSerializer

@Singleton
class LocalCatalogSeeder @Inject constructor(
    @ApplicationContext private val appContext: Context,
    @Dispatcher(GroceryGeniusDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    private val assetToFileSaver: AssetToFileSaver,
    private val jsonAssetDecoder: JsonAssetDecoder,
    private val iconDao: IconDao,
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val storeDao: StoreDao,
    private val changeListVersionsDataSource: ChangeListVersionsDataSource
) {
    private val seedMutex = Mutex()

    suspend fun seedIfNeeded() = withContext(ioDispatcher) {
        seedMutex.withLock {
            val lang = Locale.getDefault().language.lowercase(Locale.ROOT)
            seedDefaultStoresIfEmpty(lang)
            val versions = changeListVersionsDataSource.getChangeListVersions()
            val needsSeed = versions.iconVersion < CATALOG_VERSION ||
                versions.categoryVersion < CATALOG_VERSION ||
                versions.productVersion < CATALOG_VERSION
            if (!needsSeed) return@withLock

            val iconFileNames = seedIcons()
            val categoryIds = seedCategories(lang)
            seedProducts(lang)
            if (categoryIds.isNotEmpty()) {
                categoryDao.deleteUnusedCategoriesNotIn(categoryIds)
            }
            if (iconFileNames.isNotEmpty()) {
                iconDao.deleteUnusedIconsNotIn(iconFileNames)
                cleanupStaleIconFiles(iconFileNames.toSet())
            }

            changeListVersionsDataSource.updateChangeListVersion {
                copy(
                    iconVersion = CATALOG_VERSION,
                    categoryVersion = CATALOG_VERSION,
                    productVersion = CATALOG_VERSION
                )
            }
        }
    }

    private suspend fun seedIcons(): List<String> {
        val iconFiles = appContext.assets.list(ICONS_ASSET_DIR).orEmpty()
        val entities = iconFiles.mapNotNull { fileName ->
            val savedFile = assetToFileSaver.copyAssetToInternalStorage(
                assetFilePath = "$ICONS_ASSET_DIR/$fileName",
                outputDirPath = ICONS_ASSET_DIR,
                outputFileName = fileName
            )
            savedFile?.let {
                IconEntity(
                    uniqueFileName = fileName,
                    filePath = "$ICONS_ASSET_DIR/$fileName"
                )
            }
        }
        if (entities.isNotEmpty()) {
            iconDao.upsertGroceryIcons(entities)
        }
        return entities.map { it.uniqueFileName }
    }

    private fun cleanupStaleIconFiles(keepFileNames: Set<String>) {
        val iconsDir = java.io.File(appContext.filesDir, ICONS_ASSET_DIR)
        iconsDir.listFiles()?.forEach { file ->
            if (file.name !in keepFileNames) {
                file.delete()
            }
        }
    }

    private suspend fun seedCategories(lang: String): List<String> {
        val serializer = ListSerializer(CategoryAsset.serializer())
        val categories = jsonAssetDecoder.decodeFromFile(serializer, "catalog/$lang/categories.json")
            ?: jsonAssetDecoder.decodeFromFile(serializer, "catalog/en/categories.json")
            ?: emptyList()
        if (categories.isNotEmpty()) {
            categoryDao.upsertCategories(categories.map { it.asEntity() })
        }
        return categories.map { it.id }
    }

    private suspend fun seedProducts(lang: String) {
        val serializer = ListSerializer(ProductAsset.serializer())
        val products = jsonAssetDecoder.decodeFromFile(serializer, "catalog/$lang/products.json")
            ?: jsonAssetDecoder.decodeFromFile(serializer, "catalog/en/products.json")
            ?: emptyList()
        if (products.isNotEmpty()) {
            val existingPreferredStores = productDao.getAllProducts()
                .associate { it.id to it.preferredStoreId }
            productDao.upsertProducts(
                products.map { asset ->
                    asset.asEntity().copy(
                        preferredStoreId = existingPreferredStores[asset.id]
                    )
                }
            )
            productDao.deleteUnusedDefaultProductsNotIn(products.map { it.id })
        }
    }

    private suspend fun seedDefaultStoresIfEmpty(lang: String) {
        if (storeDao.getStoreCount() > 0) return
        val serializer = ListSerializer(StoreAsset.serializer())
        val stores = jsonAssetDecoder.decodeFromFile(serializer, "catalog/$lang/stores.json")
            ?: jsonAssetDecoder.decodeFromFile(serializer, "catalog/en/stores.json")
            ?: emptyList()
        if (stores.isNotEmpty()) {
            storeDao.upsertStores(stores.map { it.asEntity() })
        }
    }

    companion object {
        const val CATALOG_VERSION = 5
        private const val ICONS_ASSET_DIR = "icons"
    }
}
