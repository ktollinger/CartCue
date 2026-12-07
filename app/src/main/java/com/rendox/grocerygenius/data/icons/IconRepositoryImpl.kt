package com.rendox.grocerygenius.data.icons

import com.rendox.grocerygenius.database.groceryicon.IconDao
import com.rendox.grocerygenius.model.Category
import com.rendox.grocerygenius.model.IconReference
import javax.inject.Inject
import kotlinx.coroutines.flow.Flow

class IconRepositoryImpl @Inject constructor(
    private val iconDao: IconDao
) : IconRepository {

    override fun getIconsGroupedByCategory(): Flow<Map<Category, List<IconReference>>> =
        iconDao.getIconsGroupedByCategory()

    override suspend fun getGroceryIconsByName(name: String): List<IconReference> =
        iconDao.getGroceryIconsByName(name)
}
