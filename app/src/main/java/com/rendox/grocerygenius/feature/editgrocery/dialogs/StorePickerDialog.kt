package com.rendox.grocerygenius.feature.editgrocery.dialogs

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rendox.grocerygenius.R
import com.rendox.grocerygenius.model.Store

val StoreColorPalette: List<Int> = listOf(
    0xFFEAB308.toInt(), // Yellow (Billa)
    0xFF2563EB.toInt(), // Royal Blue (Lidl)
    0xFF0D9488.toInt(), // Teal (Albert)
    0xFFD97706.toInt(), // Amber / Bakery (Kabát)
    0xFFDC2626.toInt(), // Red (Kaufland)
    0xFF9333EA.toInt(), // Purple (dm)
    0xFF16A34A.toInt(), // Green (Pharmacy)
    0xFFDB2777.toInt(), // Pink / Magenta
    0xFF0284C7.toInt(), // Sky Blue
    0xFF57534E.toInt() // Warm Gray
)

@Composable
fun StorePickerDialog(
    modifier: Modifier = Modifier,
    selectedStoreId: String?,
    stores: List<Store>,
    onStoreSelected: (Store?) -> Unit,
    onCreateStore: (name: String, colorArgb: Int) -> Unit,
    onUpdateStore: (Store) -> Unit,
    onDeleteStore: (String) -> Unit,
    onDismissRequest: () -> Unit
) {
    var editingStore by remember { mutableStateOf<Store?>(null) }
    var showCreateDialog by remember { mutableStateOf(false) }

    PickerDialog(
        modifier = modifier,
        title = stringResource(R.string.select_store_dialog_title),
        onDismissRequest = onDismissRequest
    ) {
        LazyColumn(modifier = Modifier.weight(1F)) {
            item(key = "no-store") {
                StoreOptionRow(
                    isSelected = selectedStoreId == null,
                    storeName = stringResource(R.string.edit_grocery_no_store),
                    colorArgb = null,
                    onClick = { onStoreSelected(null) },
                    onEditClick = null
                )
            }
            items(
                items = stores,
                key = { it.id }
            ) { store ->
                StoreOptionRow(
                    isSelected = store.id == selectedStoreId,
                    storeName = store.name,
                    colorArgb = store.colorArgb,
                    onClick = { onStoreSelected(store) },
                    onEditClick = { editingStore = store }
                )
            }
        }

        HorizontalDivider(modifier = Modifier.padding(top = 8.dp))
        TextButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            onClick = { showCreateDialog = true }
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = stringResource(R.string.add_store_button_title))
        }
    }

    if (showCreateDialog) {
        AddEditStoreDialog(
            initialStore = null,
            onConfirm = { name, colorArgb ->
                onCreateStore(name, colorArgb)
                showCreateDialog = false
            },
            onDelete = null,
            onDismissRequest = { showCreateDialog = false }
        )
    }

    editingStore?.let { store ->
        AddEditStoreDialog(
            initialStore = store,
            onConfirm = { name, colorArgb ->
                onUpdateStore(store.copy(name = name, colorArgb = colorArgb))
                editingStore = null
            },
            onDelete = {
                onDeleteStore(store.id)
                editingStore = null
            },
            onDismissRequest = { editingStore = null }
        )
    }
}

@Composable
private fun StoreOptionRow(
    modifier: Modifier = Modifier,
    isSelected: Boolean,
    storeName: String,
    colorArgb: Int?,
    onClick: () -> Unit,
    onEditClick: (() -> Unit)?
) {
    val interactionSource = remember { MutableInteractionSource() }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(
                onClick = onClick,
                interactionSource = interactionSource,
                indication = null
            )
            .padding(end = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(
            modifier = Modifier.padding(start = 12.dp),
            selected = isSelected,
            onClick = onClick
        )
        if (colorArgb != null) {
            Box(
                modifier = Modifier
                    .padding(end = 10.dp)
                    .size(14.dp)
                    .clip(CircleShape)
                    .background(Color(colorArgb))
            )
        }
        Text(
            modifier = Modifier.weight(1F),
            text = storeName,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (onEditClick != null) {
            IconButton(onClick = onEditClick) {
                Icon(
                    imageVector = Icons.Default.Edit,
                    contentDescription = stringResource(R.string.edit),
                    modifier = Modifier.size(18.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddEditStoreDialog(
    initialStore: Store?,
    onConfirm: (name: String, colorArgb: Int) -> Unit,
    onDelete: (() -> Unit)?,
    onDismissRequest: () -> Unit
) {
    var storeName by remember(initialStore) { mutableStateOf(initialStore?.name ?: "") }
    var selectedColorArgb by remember(initialStore) {
        mutableIntStateOf(initialStore?.colorArgb ?: StoreColorPalette.first())
    }

    AlertDialog(
        onDismissRequest = onDismissRequest,
        title = {
            Text(
                text = stringResource(
                    if (initialStore == null) {
                        R.string.add_store_dialog_title
                    } else {
                        R.string.edit_store_dialog_title
                    }
                )
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    modifier = Modifier.fillMaxWidth(),
                    value = storeName,
                    onValueChange = { storeName = it },
                    placeholder = { Text(stringResource(R.string.store_name_placeholder)) },
                    singleLine = true
                )
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = stringResource(R.string.store_color_label),
                        style = MaterialTheme.typography.labelLarge
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StoreColorPalette.forEach { colorArgb ->
                            val isSelected = colorArgb == selectedColorArgb
                            val swatchColor = Color(colorArgb)
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(swatchColor)
                                    .then(
                                        if (isSelected) {
                                            Modifier.border(
                                                width = 2.dp,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                shape = CircleShape
                                            )
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .clickable { selectedColorArgb = colorArgb },
                                contentAlignment = Alignment.Center
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp),
                                        tint = if (swatchColor.luminance() > 0.5f) Color.Black else Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = storeName.isNotBlank(),
                onClick = { onConfirm(storeName.trim(), selectedColorArgb) }
            ) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text(
                            text = stringResource(R.string.delete),
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                TextButton(onClick = onDismissRequest) {
                    Text(stringResource(R.string.cancel))
                }
            }
        }
    )
}
