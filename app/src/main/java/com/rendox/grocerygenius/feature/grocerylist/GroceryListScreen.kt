package com.rendox.grocerygenius.feature.grocerylist

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.ScrollableState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyGridState
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberStandardBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextMotion
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rendox.grocerygenius.R
import com.rendox.grocerygenius.feature.addgrocery.AddGroceryBottomSheetContent
import com.rendox.grocerygenius.feature.addgrocery.AddGroceryBottomSheetState
import com.rendox.grocerygenius.feature.addgrocery.AddGroceryUiIntent
import com.rendox.grocerygenius.feature.addgrocery.AddGroceryUiState
import com.rendox.grocerygenius.feature.addgrocery.AddGroceryViewModel
import com.rendox.grocerygenius.feature.addgrocery.rememberAddGroceryBottomSheetState
import com.rendox.grocerygenius.feature.editgrocery.EditGroceryBottomSheet
import com.rendox.grocerygenius.feature.editgrocery.EditGroceryUiIntent
import com.rendox.grocerygenius.feature.editgrocery.EditGroceryViewModel
import com.rendox.grocerygenius.model.Grocery
import com.rendox.grocerygenius.model.GroceryGeniusColorScheme
import com.rendox.grocerygenius.ui.components.BottomSheetDragHandle
import com.rendox.grocerygenius.ui.components.DeleteConfirmationDialog
import com.rendox.grocerygenius.ui.components.Scrim
import com.rendox.grocerygenius.ui.components.collapsingtoolbar.CollapsingToolbar
import com.rendox.grocerygenius.ui.components.collapsingtoolbar.CollapsingToolbarScaffoldScrollableState
import com.rendox.grocerygenius.ui.components.collapsingtoolbar.scrollbehavior.CollapsingToolbarNestedScrollConnection
import com.rendox.grocerygenius.ui.components.collapsingtoolbar.scrollbehavior.ToolbarState
import com.rendox.grocerygenius.ui.components.collapsingtoolbar.scrollbehavior.rememberExitUntilCollapsedToolbarState
import com.rendox.grocerygenius.ui.components.grocerylist.GroceryGridItem
import com.rendox.grocerygenius.ui.components.grocerylist.GroceryGroup
import com.rendox.grocerygenius.ui.components.grocerylist.GroupedLazyGroceryGrid
import com.rendox.grocerygenius.ui.components.grocerylist.groceryListItemColors
import com.rendox.grocerygenius.ui.helpers.ObserveUiEvent
import com.rendox.grocerygenius.ui.helpers.UiEvent
import com.rendox.grocerygenius.ui.theme.GroceryGeniusTheme
import com.rendox.grocerygenius.ui.theme.GroceryItemRounding
import com.rendox.grocerygenius.ui.theme.TopAppBarMediumHeight
import com.rendox.grocerygenius.ui.theme.TopAppBarSmallHeight
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GroceryListRoute(
    groceryListViewModel: GroceryListViewModel = hiltViewModel(),
    addGroceryViewModel: AddGroceryViewModel = hiltViewModel(),
    navigateBack: () -> Unit,
    navigateToIconPicker: (String, String) -> Unit
) {
    val groceryGroups by groceryListViewModel.groceryGroupsFlow.collectAsStateWithLifecycle()
    val closeGroceryListScreenEvent by groceryListViewModel.closeGroceryListScreenEvent.collectAsStateWithLifecycle()
    val addGroceryUiState by addGroceryViewModel.uiStateFlow.collectAsStateWithLifecycle()
    val openedGroceryListId = groceryListViewModel.openedGroceryListId
    val groceryListEditModeIsEnabled by groceryListViewModel.groceryListEditModeIsEnabledFlow
        .collectAsStateWithLifecycle()
    val groceryListPurchaseState by groceryListViewModel.groceryListPurchaseStateFlow.collectAsStateWithLifecycle()
    val scrollUpEvent by groceryListViewModel.scrollUpEventFlow.collectAsStateWithLifecycle()
    val storeFilterSummaries by groceryListViewModel.storeFilterSummariesFlow.collectAsStateWithLifecycle()
    val selectedStoreFilterId by groceryListViewModel.selectedStoreFilterIdFlow.collectAsStateWithLifecycle()
    val totalUnpurchasedCount by groceryListViewModel.totalUnpurchasedCountFlow.collectAsStateWithLifecycle()

    ObserveUiEvent(closeGroceryListScreenEvent) {
        navigateBack()
    }

    val addBottomSheetState = rememberStandardBottomSheetState()
    val scaffoldState = rememberBottomSheetScaffoldState(addBottomSheetState)
    val addGroceryBottomSheetState = rememberAddGroceryBottomSheetState(addBottomSheetState)

    LaunchedEffect(addGroceryBottomSheetState.sheetIsCollapsing) {
        if (addGroceryBottomSheetState.sheetIsCollapsing) {
            addGroceryViewModel.onIntent(AddGroceryUiIntent.OnAddGroceryBottomSheetCollapsing)
        }
    }
    LaunchedEffect(addGroceryBottomSheetState.sheetIsFullyExpanded, openedGroceryListId) {
        if (addGroceryBottomSheetState.sheetIsFullyExpanded) {
            addGroceryViewModel.onIntent(
                AddGroceryUiIntent.OnAddGroceryBottomSheetExpanded(openedGroceryListId)
            )
        }
    }

    val editBottomSheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var editGroceryScreenIsVisible by rememberSaveable { mutableStateOf(false) }
    val editGroceryIdState = rememberSaveable { mutableStateOf<String?>(null) }

    GroceryListScreen(
        modifier = Modifier.fillMaxSize(),
        groceryGroups = groceryGroups,
        searchQuery = addGroceryViewModel.searchQuery,
        onGroceryListUiIntent = groceryListViewModel::onIntent,
        scaffoldState = scaffoldState,
        addGroceryBottomSheetState = addGroceryBottomSheetState,
        showEditGroceryBottomSheet = {
            editGroceryIdState.value = it
            editGroceryScreenIsVisible = true
        },
        scrollUpEvent = scrollUpEvent,
        scrimIsShown = addGroceryBottomSheetState.sheetIsExpanding ||
            editBottomSheetState.targetValue == SheetValue.Expanded,
        toolbarIsHidden = addGroceryBottomSheetState.sheetIsExpanding ||
            editBottomSheetState.targetValue == SheetValue.Expanded,
        groceryListName = groceryListViewModel.openedGroceryListName,
        navigateBack = navigateBack,
        onAddGroceryUiIntent = addGroceryViewModel::onIntent,
        addGroceryUiState = addGroceryUiState,
        groceryListEditModeIsEnabled = groceryListEditModeIsEnabled,
        groceryListPurchaseState = groceryListPurchaseState,
        storeFilterSummaries = storeFilterSummaries,
        selectedStoreFilterId = selectedStoreFilterId,
        totalUnpurchasedCount = totalUnpurchasedCount
    )

    val editGroceryId = editGroceryIdState.value
    if (editGroceryScreenIsVisible && editGroceryId != null) {
        val editGroceryViewModel: EditGroceryViewModel = hiltViewModel()
        val editGroceryScreenState by editGroceryViewModel.uiStateFlow.collectAsStateWithLifecycle()

        LaunchedEffect(editGroceryIdState, openedGroceryListId) {
            editGroceryViewModel.onIntent(
                EditGroceryUiIntent.OnEditOtherGrocery(
                    productId = editGroceryId,
                    groceryListId = openedGroceryListId
                )
            )
        }

        EditGroceryBottomSheet(
            modifier = Modifier.fillMaxSize(),
            screenState = editGroceryScreenState,
            editGroceryDescription = editGroceryViewModel.editGroceryDescription,
            editBottomSheetState = editBottomSheetState,
            hideBottomSheetOnCompletion = {
                editGroceryScreenIsVisible = false
            },
            onIntent = editGroceryViewModel::onIntent,
            navigateToIconPicker = { groceryId ->
                navigateToIconPicker(groceryId, openedGroceryListId)
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GroceryListScreen(
    modifier: Modifier = Modifier,
    groceryGroups: List<GroceryGroup>?,
    searchQuery: String,
    addGroceryUiState: AddGroceryUiState,
    groceryListName: TextFieldValue? = TextFieldValue(""),
    scaffoldState: BottomSheetScaffoldState = rememberBottomSheetScaffoldState(),
    addGroceryBottomSheetState: AddGroceryBottomSheetState = rememberAddGroceryBottomSheetState(),
    groceryListEditModeIsEnabled: Boolean = false,
    scrimIsShown: Boolean = false,
    toolbarIsHidden: Boolean = false,
    groceryListPurchaseState: GroceryListPurchaseState,
    storeFilterSummaries: List<StoreFilterSummary> = emptyList(),
    selectedStoreFilterId: String? = null,
    totalUnpurchasedCount: Int = 0,
    scrollUpEvent: UiEvent<Unit>? = null,
    navigateBack: () -> Unit = {},
    onGroceryListUiIntent: (GroceryListsUiIntent) -> Unit = {},
    onAddGroceryUiIntent: (AddGroceryUiIntent) -> Unit = {},
    showEditGroceryBottomSheet: (String) -> Unit = {}
) {
    val toolbarHeightRange = with(LocalDensity.current) {
        TopAppBarSmallHeight.roundToPx()..TopAppBarMediumHeight.roundToPx()
    }
    val toolbarState = rememberExitUntilCollapsedToolbarState(toolbarHeightRange)
    val lazyGridState = rememberLazyGridState()
    val coroutineScope = rememberCoroutineScope()

    val scrollState: CollapsingToolbarScaffoldScrollableState = remember {
        object : CollapsingToolbarScaffoldScrollableState, ScrollableState by lazyGridState {
            override val firstVisibleItemIndex: Int
                get() = lazyGridState.firstVisibleItemIndex
            override val firstVisibleItemScrollOffset: Int
                get() = lazyGridState.firstVisibleItemScrollOffset
        }
    }

    val nestedScrollConnection = remember {
        CollapsingToolbarNestedScrollConnection(
            toolbarState = toolbarState,
            scrollState = scrollState,
            coroutineScope = coroutineScope
        )
    }

    val imeIsVisible = WindowInsets.isImeVisible
    LaunchedEffect(imeIsVisible) {
        if (!imeIsVisible) onGroceryListUiIntent(GroceryListsUiIntent.OnKeyboardHidden)
    }

    var deleteGroceryListDialogIsShown by remember { mutableStateOf(false) }
    if (deleteGroceryListDialogIsShown) {
        DeleteConfirmationDialog(
            bodyText = stringResource(id = R.string.delete_grocery_list_dialog_text),
            onConfirm = {
                deleteGroceryListDialogIsShown = false
                onGroceryListUiIntent(GroceryListsUiIntent.OnDeleteGroceryList)
            },
            onDismissRequest = { deleteGroceryListDialogIsShown = false }
        )
    }

    val navigationBarHeight = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    BottomSheetScaffold(
        modifier = modifier
            .windowInsetsPadding(WindowInsets.navigationBars.only(WindowInsetsSides.Horizontal))
            .consumeWindowInsets(WindowInsets.navigationBars),
        sheetContent = {
            BackHandler(
                enabled = addGroceryBottomSheetState.handleBackButtonPress,
                onBack = { addGroceryBottomSheetState.onSheetDismissed() }
            )
            AddGroceryBottomSheetContent(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(LocalConfiguration.current.screenHeightDp * 0.75F.dp)
                    .navigationBarsPadding(),
                searchQuery = searchQuery,
                contentType = addGroceryUiState.bottomSheetContentType,
                clearSearchQueryButtonIsShown = addGroceryUiState.clearSearchQueryButtonIsShown,
                customProducts = addGroceryUiState.customProducts,
                grocerySearchResults = addGroceryUiState.grocerySearchResults,
                suggestedGroceries = addGroceryUiState.suggestedGroceries,
                previousGrocery = addGroceryUiState.previouslyAddedGrocery,
                showExtendedContent = addGroceryBottomSheetState.showExtendedContent,
                useExpandedPlaceholderText = addGroceryBottomSheetState.useExpandedPlaceholderText,
                changeSearchFieldFocusEvent = addGroceryBottomSheetState.changeSearchFieldFocusEvent,
                showCancelButtonInsteadOfFab = addGroceryBottomSheetState.showCancelButtonInsteadOfFab,
                onKeyboardDone = {
                    addGroceryBottomSheetState.onKeyboardDone()
                    onAddGroceryUiIntent(AddGroceryUiIntent.OnSearchFieldKeyboardDone)
                },
                onCancelButtonClicked = addGroceryBottomSheetState::onCancelButtonClicked,
                onFabClicked = addGroceryBottomSheetState::onFabClicked,
                onSearchFieldFocusChanged = addGroceryBottomSheetState::onSearchFieldFocusChanged,
                onSearchQueryChanged = {
                    onAddGroceryUiIntent(AddGroceryUiIntent.OnUpdateSearchQuery(it))
                },
                onClearSearchQuery = {
                    onAddGroceryUiIntent(AddGroceryUiIntent.OnClearSearchQuery)
                },
                onGrocerySearchResultClick = {
                    onAddGroceryUiIntent(AddGroceryUiIntent.OnGrocerySearchResultClick(it))
                },
                onCustomProductClick = {
                    onAddGroceryUiIntent(AddGroceryUiIntent.OnCustomProductClick(it))
                },
                onEditGroceryClicked = {
                    addGroceryUiState.previouslyAddedGrocery?.let {
                        showEditGroceryBottomSheet(it.productId)
                    }
                }
            )
        },
        sheetDragHandle = { BottomSheetDragHandle() },
        sheetPeekHeight = 100.dp + navigationBarHeight,
        scaffoldState = scaffoldState
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .nestedScroll(nestedScrollConnection)
        ) {
            GroceryListCollapsingToolbar(
                listName = groceryListName,
                toolbarHeightRange = toolbarHeightRange,
                toolbarState = toolbarState,
                toolbarIsHidden = toolbarIsHidden,
                onUpdateGroceryListName = {
                    onGroceryListUiIntent(GroceryListsUiIntent.UpdateGroceryListName(it))
                },
                editModeIsEnabled = groceryListEditModeIsEnabled,
                onNavigationIconClicked = navigateBack,
                onDeleteGroceryList = {
                    deleteGroceryListDialogIsShown = true
                },
                onEditGroceryListToggle = {
                    onGroceryListUiIntent(GroceryListsUiIntent.OnEditGroceryListToggle(it))
                }
            )

            if (storeFilterSummaries.isNotEmpty() && !toolbarIsHidden) {
                StoreFilterBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    storeSummaries = storeFilterSummaries,
                    selectedStoreId = selectedStoreFilterId,
                    totalUnpurchasedCount = totalUnpurchasedCount,
                    onStoreFilterClick = { storeId ->
                        onGroceryListUiIntent(GroceryListsUiIntent.OnStoreFilterClick(storeId))
                    }
                )
            }

            if (groceryGroups != null) {
                GroceryGrid(
                    modifier = Modifier.fillMaxSize(),
                    groceryGroups = groceryGroups,
                    onGroceryClick = {
                        onGroceryListUiIntent(
                            GroceryListsUiIntent.OnGroceryItemClick(it)
                        )
                    },
                    onGroceryLongClick = {
                        showEditGroceryBottomSheet(it.productId)
                    },
                    lazyGridState = lazyGridState,
                    groceryListPurchaseState = groceryListPurchaseState,
                    scrollUpEvent = scrollUpEvent
                )
            }
        }

        val interactionSource = remember { MutableInteractionSource() }
        if (scrimIsShown) {
            Scrim(
                modifier = Modifier.clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = { addGroceryBottomSheetState.onSheetDismissed() }
                )
            )
        }
    }
}

@Composable
private fun GroceryListCollapsingToolbar(
    modifier: Modifier = Modifier,
    listName: TextFieldValue?,
    editModeIsEnabled: Boolean,
    toolbarIsHidden: Boolean,
    toolbarHeightRange: IntRange,
    toolbarState: ToolbarState,
    onUpdateGroceryListName: (TextFieldValue) -> Unit,
    onNavigationIconClicked: () -> Unit = {},
    onDeleteGroceryList: () -> Unit = {},
    onEditGroceryListToggle: (Boolean) -> Unit = {}
) {
    Column(modifier = modifier) {
        val toolbarEnterTransition = remember {
            expandVertically(
                animationSpec = tween(
                    durationMillis = 150,
                    easing = LinearEasing
                )
            )
        }
        val toolbarExitTransition = remember {
            shrinkVertically(
                animationSpec = tween(
                    durationMillis = 150,
                    easing = LinearEasing
                )
            )
        }

        AnimatedVisibility(
            visible = toolbarIsHidden,
            enter = toolbarEnterTransition,
            exit = toolbarExitTransition
        ) {
            Spacer(
                modifier = Modifier.windowInsetsTopHeight(WindowInsets.statusBars)
            )
        }

        val listNameFieldFocusRequester = remember(editModeIsEnabled) {
            if (editModeIsEnabled) FocusRequester() else null
        }
        LaunchedEffect(editModeIsEnabled) {
            listNameFieldFocusRequester?.requestFocus()
        }

        AnimatedVisibility(
            visible = !toolbarIsHidden,
            enter = toolbarEnterTransition,
            exit = toolbarExitTransition
        ) {
            val expandedTitleStyle = MaterialTheme.typography.headlineSmall
            CollapsingToolbar(
                modifier = Modifier.graphicsLayer {
                    translationY = toolbarState.offset
                },
                titleExpanded = {
                    if (listName != null) {
                        GroceryListTitleField(
                            listName = listName,
                            listNameFieldFocusRequester = listNameFieldFocusRequester,
                            listNameFieldIsEditable = editModeIsEnabled,
                            textStyle = expandedTitleStyle,
                            onUpdateGroceryListName = onUpdateGroceryListName
                        )
                    }
                },
                expandedTitleFontSize = expandedTitleStyle.fontSize,
                titleBottomPadding = 24.dp,
                toolbarState = toolbarState,
                toolbarHeightRange = toolbarHeightRange,
                navigationIcon = {
                    IconButton(onClick = onNavigationIconClicked) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Default.ArrowBack,
                            contentDescription = stringResource(R.string.back)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onDeleteGroceryList) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = stringResource(R.string.delete)
                        )
                    }
                    IconButton(onClick = { onEditGroceryListToggle(!editModeIsEnabled) }) {
                        if (editModeIsEnabled) {
                            Icon(
                                imageVector = Icons.Default.Done,
                                contentDescription = stringResource(R.string.done)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = stringResource(R.string.edit)
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun GroceryListTitleField(
    modifier: Modifier = Modifier,
    listName: TextFieldValue,
    listNameFieldFocusRequester: FocusRequester?,
    listNameFieldIsEditable: Boolean,
    textStyle: TextStyle,
    onUpdateGroceryListName: (TextFieldValue) -> Unit
) {
    Box(modifier = modifier.padding(end = 16.dp)) {
        val textColor = MaterialTheme.colorScheme.onSurface
        if (listNameFieldIsEditable) {
            BasicTextField(
                modifier = Modifier
                    .testTag("GroceryListNameField")
                    .focusRequester(listNameFieldFocusRequester!!),
                value = listName,
                onValueChange = onUpdateGroceryListName,
                singleLine = true,
                textStyle = textStyle.copy(
                    textMotion = TextMotion.Animated,
                    color = textColor
                ),
                cursorBrush = SolidColor(textColor)
            )
        } else {
            Text(
                text = listName.text,
                style = textStyle.copy(
                    textMotion = TextMotion.Animated,
                    color = textColor
                ),
                maxLines = 1,
                color = textColor,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (listName.text.isEmpty()) {
            Text(
                text = stringResource(R.string.grocery_list_name_text_field_placeholder),
                style = textStyle.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                maxLines = 1
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun GroceryGrid(
    modifier: Modifier = Modifier,
    groceryGroups: List<GroceryGroup>,
    lazyGridState: LazyGridState,
    groceryListPurchaseState: GroceryListPurchaseState,
    scrollUpEvent: UiEvent<Unit>?,
    onGroceryClick: (Grocery) -> Unit,
    onGroceryLongClick: (Grocery) -> Unit
) {
    val context = LocalContext.current

    ObserveUiEvent(scrollUpEvent) {
        lazyGridState.animateScrollToItem(0)
    }

    GroupedLazyGroceryGrid(
        modifier = modifier,
        groceryGroups = groceryGroups,
        groceryItem = { grocery ->
            val isDarkTheme = MaterialTheme.colorScheme.background.luminance() < 0.5f
            val baseItemColor = MaterialTheme.colorScheme.groceryListItemColors.defaultBackgroundColor
            val storeColor = grocery.preferredStore?.let { Color(it.colorArgb) }
            val tileColor = when {
                grocery.purchased ->
                    MaterialTheme.colorScheme.groceryListItemColors.purchasedBackgroundColor

                storeColor != null ->
                    storeColor
                        .copy(alpha = if (isDarkTheme) 0.24f else 0.18f)
                        .compositeOver(MaterialTheme.colorScheme.surfaceContainerHigh)

                else -> baseItemColor
            }
            val accentStripColor = when {
                storeColor == null -> null
                grocery.purchased -> storeColor.copy(alpha = 0.4f)
                else -> storeColor
            }

            GroceryGridItem(
                modifier = Modifier
                    .fillMaxSize()
                    .combinedClickable(
                        onClick = { onGroceryClick(grocery) },
                        onLongClick = { onGroceryLongClick(grocery) }
                    ),
                groceryName = grocery.name,
                groceryDescription = grocery.description,
                color = tileColor,
                storeAccentColor = accentStripColor,
                iconFile = remember(grocery.icon?.filePath) {
                    grocery.icon?.filePath?.let { filePath ->
                        File(context.filesDir, filePath)
                    }
                }
            )
        },
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            bottom = 16.dp
        ),
        lazyGridState = lazyGridState,
        numOfAdditionalItems = 0,
        groceryListPurchaseState = groceryListPurchaseState,
        additionalItems = {}
    )
}

@Composable
private fun StoreFilterBar(
    modifier: Modifier = Modifier,
    storeSummaries: List<StoreFilterSummary>,
    selectedStoreId: String?,
    totalUnpurchasedCount: Int,
    onStoreFilterClick: (String?) -> Unit
) {
    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item(key = "all-stores") {
            FilterChip(
                selected = selectedStoreId == null,
                onClick = { onStoreFilterClick(null) },
                label = {
                    Text(
                        text = "${stringResource(R.string.store_filter_all)} $totalUnpurchasedCount",
                        maxLines = 1
                    )
                }
            )
        }
        items(
            items = storeSummaries,
            key = { it.store.id }
        ) { summary ->
            FilterChip(
                selected = selectedStoreId == summary.store.id,
                onClick = { onStoreFilterClick(summary.store.id) },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(Color(summary.store.colorArgb))
                    )
                },
                label = {
                    Text(
                        text = "${summary.store.name} ${summary.unpurchasedCount}",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            )
        }
    }
}

val sampleGroceryGroups = listOf(
    GroceryGroup(
        titleId = null,
        groceries = List(5) {
            Grocery(
                name = "Not purchased grocery $it",
                purchased = false,
                productId = "not_purchased_$it"
            )
        }
    ),
    GroceryGroup(
        titleId = R.string.purchased_groceries_group_title,
        groceries = List(10) {
            Grocery(
                name = "Purchased grocery $it",
                purchased = true,
                productId = "purchased_$it"
            )
        }
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
fun GroceryListScreenPreview() {
    GroceryGeniusTheme(requestedColorScheme = GroceryGeniusColorScheme.YellowColorScheme) {
        Surface(modifier = Modifier.fillMaxSize()) {
            GroceryListScreen(
                groceryGroups = sampleGroceryGroups,
                searchQuery = "",
                addGroceryUiState = AddGroceryUiState(),
                groceryListPurchaseState = GroceryListPurchaseState.LIST_IS_FULL
            )
        }
    }
}