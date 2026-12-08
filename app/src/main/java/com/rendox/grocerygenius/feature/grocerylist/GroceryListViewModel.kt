package com.rendox.grocerygenius.feature.grocerylist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rendox.grocerygenius.R
import com.rendox.grocerygenius.data.grocery.GroceryRepository
import com.rendox.grocerygenius.data.grocerylist.GroceryListRepository
import com.rendox.grocerygenius.data.userpreferences.UserPreferencesRepository
import com.rendox.grocerygenius.di.Dispatcher
import com.rendox.grocerygenius.di.GroceryGeniusDispatchers
import com.rendox.grocerygenius.model.Grocery
import com.rendox.grocerygenius.model.Store
import com.rendox.grocerygenius.ui.components.grocerylist.GroceryGroup
import com.rendox.grocerygenius.ui.helpers.UiEvent
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
@HiltViewModel(assistedFactory = GroceryListViewModel.Factory::class)
class GroceryListViewModel @AssistedInject constructor(
    @Assisted val openedGroceryListId: String,
    private val groceryRepository: GroceryRepository,
    private val groceryListRepository: GroceryListRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    @Dispatcher(GroceryGeniusDispatchers.Default) private val defaultDispatcher: CoroutineDispatcher
) : ViewModel() {

    var openedGroceryListName by mutableStateOf<TextFieldValue?>(null)
        private set

    private val openedGroceryListNameFlow =
        snapshotFlow { openedGroceryListName?.text }.mapNotNull { it }

    private val _groceryGroupsFlow = MutableStateFlow<List<GroceryGroup>?>(null)
    val groceryGroupsFlow = _groceryGroupsFlow.asStateFlow()

    private val _closeGroceryListScreenEvent = MutableStateFlow<UiEvent<Unit>?>(null)
    val closeGroceryListScreenEvent = _closeGroceryListScreenEvent.asStateFlow()

    private val _groceryListEditModeIsEnabledFlow = MutableStateFlow(false)
    val groceryListEditModeIsEnabledFlow = _groceryListEditModeIsEnabledFlow.asStateFlow()

    private val groceriesInList = groceryRepository.getGroceriesFromList(openedGroceryListId)

    private val _groceryListPurchaseStateFlow =
        MutableStateFlow(GroceryListPurchaseState.LIST_IS_FULL)
    val groceryListPurchaseStateFlow = _groceryListPurchaseStateFlow.asStateFlow()

    private val _scrollUpEventFlow = MutableStateFlow<UiEvent<Unit>?>(null)
    val scrollUpEventFlow = _scrollUpEventFlow.asStateFlow()

    private val _selectedStoreFilterIdFlow = MutableStateFlow<String?>(null)
    val selectedStoreFilterIdFlow = _selectedStoreFilterIdFlow.asStateFlow()

    private val _storeFilterSummariesFlow = MutableStateFlow<List<StoreFilterSummary>>(emptyList())
    val storeFilterSummariesFlow = _storeFilterSummariesFlow.asStateFlow()

    private val _totalUnpurchasedCountFlow = MutableStateFlow(0)
    val totalUnpurchasedCountFlow = _totalUnpurchasedCountFlow.asStateFlow()

    init {
        viewModelScope.launch {
            userPreferencesRepository.updateLastOpenedListId(openedGroceryListId)
            val openedGroceryList =
                groceryListRepository.getGroceryListById(openedGroceryListId).first()
            if (openedGroceryList != null && openedGroceryList.name.isNotEmpty()) {
                openedGroceryListName = TextFieldValue(openedGroceryList.name)
            } else {
                openedGroceryListName = TextFieldValue("")
                _groceryListEditModeIsEnabledFlow.update { true }
            }

            openedGroceryListNameFlow
                .debounce(800)
                .collect { listName ->
                    groceryListRepository.updateGroceryListName(
                        listId = openedGroceryListId,
                        name = listName.trim()
                    )
                }
        }
        viewModelScope.launch {
            combine(groceriesInList, _selectedStoreFilterIdFlow) { groceries, selectedStoreId ->
                val unpurchased = groceries.filter { !it.purchased }
                _totalUnpurchasedCountFlow.update { unpurchased.size }

                val summaries = unpurchased
                    .mapNotNull { it.preferredStore }
                    .groupingBy { it }
                    .eachCount()
                    .map { (store, count) -> StoreFilterSummary(store, count) }
                    .sortedWith(
                        compareBy<StoreFilterSummary> { it.store.sortingPriority }
                            .thenBy(String.CASE_INSENSITIVE_ORDER) { it.store.name }
                    )
                _storeFilterSummariesFlow.update { summaries }

                val effectiveStoreId = if (
                    selectedStoreId != null &&
                    summaries.none { it.store.id == selectedStoreId }
                ) {
                    _selectedStoreFilterIdFlow.update { null }
                    null
                } else {
                    selectedStoreId
                }

                val filteredGroceries = if (effectiveStoreId != null) {
                    groceries.filter { it.preferredStore?.id == effectiveStoreId }
                } else {
                    groceries
                }

                filteredGroceries
                    .sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.name })
                    .groupBy { it.purchased }
                    .toSortedMap()
            }
                .onEach { groups ->
                    val groceryListPurchaseState = when {
                        groups.isEmpty() -> GroceryListPurchaseState.LIST_IS_EMPTY
                        groups.size == 1 && groups.firstKey() -> GroceryListPurchaseState.SHOPPING_DONE
                        else -> GroceryListPurchaseState.LIST_IS_FULL
                    }
                    _groceryListPurchaseStateFlow.update { groceryListPurchaseState }
                    when (groceryListPurchaseState) {
                        GroceryListPurchaseState.LIST_IS_EMPTY,
                        GroceryListPurchaseState.SHOPPING_DONE -> _scrollUpEventFlow.update {
                            object : UiEvent<Unit> {
                                override val data = Unit
                                override fun onConsumed() {
                                    _scrollUpEventFlow.update { null }
                                }
                            }
                        }

                        else -> {}
                    }
                }
                .map { groups ->
                    groups.map { group ->
                        val purchased = group.key
                        val titleId =
                            if (purchased) R.string.purchased_groceries_group_title else null
                        val sortedGroceries = if (purchased) {
                            group.value.sortedByDescending { it.purchasedLastModified }
                        } else {
                            group.value.sortedWith(
                                compareBy(nullsLast()) { it.category?.sortingPriority }
                            )
                        }
                        GroceryGroup(titleId, sortedGroceries)
                    }
                }
                .flowOn(defaultDispatcher)
                .collectLatest { groceryGroups ->
                    _groceryGroupsFlow.update { groceryGroups }
                }
        }
    }

    fun onIntent(intent: GroceryListsUiIntent) = when (intent) {
        is GroceryListsUiIntent.OnGroceryItemClick ->
            toggleItemPurchased(intent.item)

        is GroceryListsUiIntent.UpdateGroceryListName ->
            openedGroceryListName = intent.name

        is GroceryListsUiIntent.OnDeleteGroceryList ->
            deleteGroceryList()

        is GroceryListsUiIntent.OnKeyboardHidden ->
            onKeyboardHidden()

        is GroceryListsUiIntent.OnEditGroceryListToggle ->
            onEditGroceryListToggle(intent.editModeIsEnabled)

        is GroceryListsUiIntent.OnStoreFilterClick ->
            _selectedStoreFilterIdFlow.update { current ->
                if (intent.storeId == null || current == intent.storeId) null else intent.storeId
            }
    }

    private fun toggleItemPurchased(item: Grocery) {
        viewModelScope.launch {
            groceryRepository.updatePurchased(
                productId = item.productId,
                listId = openedGroceryListId,
                purchased = !item.purchased
            )
        }
    }

    private fun onKeyboardHidden() {
        val name = openedGroceryListName?.text
        if (name?.isNotEmpty() == true) {
            openedGroceryListName = TextFieldValue(name.trim())
            _groceryListEditModeIsEnabledFlow.update { false }
        }
    }

    private fun deleteGroceryList() {
        viewModelScope.launch {
            groceryListRepository.deleteGroceryListById(openedGroceryListId)
            _closeGroceryListScreenEvent.update {
                object : UiEvent<Unit> {
                    override val data = Unit
                    override fun onConsumed() {
                        _closeGroceryListScreenEvent.update { null }
                    }
                }
            }
        }
    }

    private fun onEditGroceryListToggle(editModeIsEnabled: Boolean) {
        val listName = openedGroceryListName
        if (editModeIsEnabled && listName != null) {
            val nameLength = listName.text.length
            openedGroceryListName = listName.copy(
                selection = TextRange(nameLength, nameLength)
            )
        }
        _groceryListEditModeIsEnabledFlow.update { editModeIsEnabled }
    }

    @AssistedFactory
    interface Factory {
        fun create(openedGroceryListId: String): GroceryListViewModel
    }
}

data class StoreFilterSummary(
    val store: Store,
    val unpurchasedCount: Int
)
