package com.rendox.grocerygenius.data.category

import com.rendox.grocerygenius.data.model.asEntity
import com.rendox.grocerygenius.data.model.asExternalModel
import com.rendox.grocerygenius.database.category.CategoryDao
import com.rendox.grocerygenius.model.Category
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CategoryRepositoryImpl @Inject constructor(
    private val categoryDao: CategoryDao
) : CategoryRepository {

    override fun getAllCategories(): Flow<List<Category>> = categoryDao.getAllCategories().map { categories ->
        categories.map { categoryEntity ->
            categoryEntity.asExternalModel()
        }
    }

    override fun getCategoryById(id: String): Flow<Category?> = categoryDao.getCategoryById(id).map { categoryEntity ->
        categoryEntity?.asExternalModel()
    }

    override suspend fun updateCategories(categories: List<Category>) {
        categoryDao.updateCategories(categories.map { it.asEntity() })
    }
}
