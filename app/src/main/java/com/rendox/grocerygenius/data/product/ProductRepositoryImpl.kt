package com.rendox.grocerygenius.data.product

import com.rendox.grocerygenius.data.model.asEntity
import com.rendox.grocerygenius.data.model.asExternalModel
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

    override suspend fun getProductsByName(name: String): List<Product> =
        productDao.getProductsByName(name).map { combinedProduct ->
            combinedProduct.asExternalModel()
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

    override suspend fun deleteProductById(productId: String) {
        productDao.deleteProductById(productId)
    }

    override suspend fun getProductsByKeywords(keywords: List<String>): List<Product> =
        productDao.getProductsByKeywords(keywords).map {
            it.asExternalModel()
        }
}
