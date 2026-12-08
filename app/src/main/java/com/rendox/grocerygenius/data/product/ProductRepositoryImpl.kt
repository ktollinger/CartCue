package com.rendox.grocerygenius.data.product

import com.rendox.grocerygenius.data.model.asEntity
import com.rendox.grocerygenius.data.model.asExternalModel
import com.rendox.grocerygenius.data.search.normalizeForSearch
import com.rendox.grocerygenius.database.product.ProductDao
import com.rendox.grocerygenius.model.Product
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ProductRepositoryImpl @Inject constructor(
    private val productDao: ProductDao
) : ProductRepository {
    override suspend fun insertProduct(product: Product) {
        productDao.insertProduct(product.asEntity())
    }

    override fun getProductById(productId: String): Flow<Product?> = productDao.getProductById(productId).map {
        it?.asExternalModel()
    }

    override fun getProductsByCategory(categoryId: String?): Flow<List<Product>> =
        productDao.getProductsByCategory(categoryId).map { products ->
            products.map { it.asExternalModel() }
        }

    override suspend fun getProductsByName(name: String): List<Product> {
        val normalizedQuery = name.trim().removePrefix("%").removeSuffix("%").normalizeForSearch()
        if (normalizedQuery.isEmpty()) return emptyList()
        return productDao.getAllProducts()
            .asSequence()
            .map { it.asExternalModel() }
            .filter { it.name.normalizeForSearch().contains(normalizedQuery) }
            .sortedWith(
                compareBy(
                    { !it.name.normalizeForSearch().startsWith(normalizedQuery) },
                    { it.name.normalizeForSearch() }
                )
            )
            .toList()
    }

    override suspend fun updateProductCategory(
        productId: String,
        categoryId: String?
    ) {
        productDao.updateProductCategory(productId, categoryId)
    }

    override suspend fun updateProductIcon(
        productId: String,
        iconId: String?
    ) {
        productDao.updateProductIcon(productId, iconId)
    }

    override suspend fun updateProductPreferredStore(
        productId: String,
        storeId: String?
    ) {
        productDao.updateProductPreferredStore(productId, storeId)
    }

    override suspend fun deleteProductById(productId: String) {
        productDao.deleteProductById(productId)
    }

    override suspend fun getProductsByKeywords(keywords: List<String>): List<Product> {
        val normalizedKeywords = keywords
            .map { it.normalizeForSearch() }
            .filter { it.isNotEmpty() }
            .toSet()
        if (normalizedKeywords.isEmpty()) return emptyList()

        return productDao.getAllProducts()
            .asSequence()
            .map { it.asExternalModel() }
            .mapNotNull { product ->
                val productWords = product.name.normalizeForSearch()
                    .split(" ", "(", ")", ",", "/")
                    .filter { it.isNotEmpty() }
                    .toSet()
                val matchCount = normalizedKeywords.count { it in productWords }
                if (matchCount > 0) product to matchCount else null
            }
            .sortedWith(
                compareByDescending<Pair<Product, Int>> { it.second }
                    .thenBy { it.first.name.length }
            )
            .map { it.first }
            .distinctBy { it.icon?.uniqueFileName ?: it.id }
            .toList()
    }

    override suspend fun getRecentProducts(limit: Int): List<Product> =
        productDao.getRecentProducts(limit).map { it.asExternalModel() }
}
