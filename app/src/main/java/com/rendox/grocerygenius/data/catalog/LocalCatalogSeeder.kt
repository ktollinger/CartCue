package com.rendox.grocerygenius.data.catalog

import android.content.Context
import com.rendox.grocerygenius.database.category.CategoryDao
import com.rendox.grocerygenius.database.groceryicon.IconDao
import com.rendox.grocerygenius.database.groceryicon.IconEntity
import com.rendox.grocerygenius.database.product.ProductDao
import com.rendox.grocerygenius.datastore.ChangeListVersionsDataSource
import com.rendox.grocerygenius.di.Dispatcher
import com.rendox.grocerygenius.di.GroceryGeniusDispatchers
import com.rendox.grocerygenius.filestorage.AssetToFileSaver
import com.rendox.grocerygenius.filestorage.JsonAssetDecoder
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

@Singleton
class LocalCatalogSeeder @Inject constructor(
    @ApplicationContext private val appContext: Context,
    @Dispatcher(GroceryGeniusDispatchers.IO) private val ioDispatcher: CoroutineDispatcher,
    private val assetToFileSaver: AssetToFileSaver,
    private val jsonAssetDecoder: JsonAssetDecoder,
    private val moshi: Moshi,
    private val iconDao: IconDao,
    private val categoryDao: CategoryDao,
    private val productDao: ProductDao,
    private val changeListVersionsDataSource: ChangeListVersionsDataSource
) {
    private val seedMutex = Mutex()

    suspend fun seedIfNeeded() = withContext(ioDispatcher) {
        seedMutex.withLock {
            val versions = changeListVersionsDataSource.getChangeListVersions()
            val needsSeed = versions.iconVersion < CATALOG_VERSION ||
                versions.categoryVersion < CATALOG_VERSION ||
                versions.productVersion < CATALOG_VERSION
            if (!needsSeed) return@withLock

            val iconFileNames = seedIcons()
            val lang = if (Locale.getDefault().language == "cs") "cs" else "en"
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
        val listType = Types.newParameterizedType(List::class.java, CategoryAsset::class.java)
        val adapter = moshi.adapter<List<CategoryAsset>>(listType)
        val categories = jsonAssetDecoder.decodeFromFile(adapter, "catalog/$lang/categories.json")
            ?: jsonAssetDecoder.decodeFromFile(adapter, "catalog/en/categories.json")
            ?: emptyList()
        if (categories.isNotEmpty()) {
            categoryDao.upsertCategories(categories.map { it.asEntity() })
        }
        return categories.map { it.id }
    }

    private suspend fun seedProducts(lang: String) {
        val listType = Types.newParameterizedType(List::class.java, ProductAsset::class.java)
        val adapter = moshi.adapter<List<ProductAsset>>(listType)
        val products = jsonAssetDecoder.decodeFromFile(adapter, "catalog/$lang/products.json")
            ?: jsonAssetDecoder.decodeFromFile(adapter, "catalog/en/products.json")
            ?: emptyList()
        if (products.isNotEmpty()) {
            productDao.upsertProducts(products.map { it.asEntity() })
            productDao.deleteUnusedDefaultProductsNotIn(products.map { it.id })
        }
    }

    companion object {
        const val CATALOG_VERSION = 3
        private const val ICONS_ASSET_DIR = "icons"
    }
}
