package com.rendox.grocerygenius.feature.editgrocery

import androidx.compose.ui.text.input.TextFieldValue
import com.rendox.grocerygenius.model.Category
import com.rendox.grocerygenius.model.Store

sealed interface EditGroceryUiIntent {
    data class OnDescriptionChanged(val description: TextFieldValue) : EditGroceryUiIntent
    data object OnClearDescription : EditGroceryUiIntent
    data class OnCategorySelected(val category: Category) : EditGroceryUiIntent
    data object OnCustomCategorySelected : EditGroceryUiIntent
    data class OnStoreSelected(val store: Store?) : EditGroceryUiIntent
    data class OnCreateStore(
        val name: String,
        val colorArgb: Int
    ) : EditGroceryUiIntent
    data class OnUpdateStore(val store: Store) : EditGroceryUiIntent
    data class OnDeleteStore(val storeId: String) : EditGroceryUiIntent
    data object OnRemoveGroceryFromList : EditGroceryUiIntent
    data object OnDeleteProduct : EditGroceryUiIntent

    data class OnEditOtherGrocery(
        val productId: String,
        val groceryListId: String
    ) : EditGroceryUiIntent
}