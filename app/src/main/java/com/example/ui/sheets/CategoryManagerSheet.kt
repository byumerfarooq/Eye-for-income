package com.example.ui.sheets

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalBottomSheetProperties
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import com.example.data.CurrencyOption
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.ui.components.availableCategoryIcons
import com.example.ui.components.categoryIconFor
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.CategoryChartPalette

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CategoryManagerSheet(
    categories: List<FinanceCategory>,
    onDismiss: () -> Unit,
    onSaveCategory: (existingId: String?, name: String, type: EntryType, iconKey: String, colorHex: Long, recurring: Boolean, loan: Boolean, () -> Unit) -> Unit,
    onArchiveCategory: (String, Boolean) -> Unit,
    onDeleteCategory: (String) -> Unit
) {
    val strings = LocalAppStrings.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var selectedType by remember { mutableStateOf(EntryType.EXPENSE) }
    var showArchived by remember { mutableStateOf(false) }
    var showEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<FinanceCategory?>(null) }
    var pendingDelete by remember { mutableStateOf<FinanceCategory?>(null) }

    val filtered = remember(categories, selectedType, showArchived) {
        categories.filter { cat ->
            cat.entryType() == selectedType && (showArchived || !cat.archived)
        }.sortedWith(compareBy<FinanceCategory> { it.archived }.thenBy { it.sortOrder })
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        properties = ModalBottomSheetProperties(shouldDismissOnBackPress = false)
    ) {
        BackHandler(enabled = !showEditor && pendingDelete == null) {
            if (imeVisible) {
                keyboardController?.hide()
                focusManager.clearFocus()
            } else {
                onDismiss()
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.manageCategories,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Customize icons, colors, expense & income buckets",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Button(
                    onClick = {
                        editingCategory = null
                        showEditor = true
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("cat_manager_add_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addCategory, maxLines = 1)
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                EntryType.entries.forEachIndexed { idx, entryType ->
                    SegmentedButton(
                        selected = selectedType == entryType,
                        onClick = { selectedType = entryType },
                        shape = SegmentedButtonDefaults.itemShape(idx, EntryType.entries.size),
                        modifier = Modifier.testTag("cat_manager_type_${entryType.name.lowercase()}")
                    ) {
                        Text(
                            text = if (entryType == EntryType.EXPENSE) strings.expensesFilter else strings.incomeFilter
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${filtered.size} categories",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                FilterChip(
                    selected = showArchived,
                    onClick = { showArchived = !showArchived },
                    label = { Text("Show Archived") }
                )
            }

            filtered.forEach { cat ->
                val catColor = Color(cat.colorHex)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (cat.archived) {
                        MaterialTheme.colorScheme.surfaceContainerLow
                    } else {
                        MaterialTheme.colorScheme.surface
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cat_manager_item_${cat.id}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingCategory = cat
                                showEditor = true
                            }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = catColor.copy(alpha = if (cat.archived) 0.08f else 0.16f),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = categoryIconFor(cat.iconKey),
                                    contentDescription = cat.name,
                                    tint = if (cat.archived) MaterialTheme.colorScheme.onSurfaceVariant else catColor,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (cat.archived) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val subtitle = buildString {
                                append(if (cat.archived) "Archived" else cat.entryType().label)
                                if (cat.recurring) {
                                    append(" · ")
                                    append(strings.recurringLabel)
                                }
                                if (cat.loan) {
                                    append(" · ")
                                    append(strings.loanLabel)
                                }
                            }
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cat.loan || cat.recurring) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = { onArchiveCategory(cat.id, !cat.archived) },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (cat.archived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
                                contentDescription = if (cat.archived) "Restore ${cat.name}" else "Archive ${cat.name}",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = {
                                editingCategory = cat
                                showEditor = true
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "Edit ${cat.name}",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { pendingDelete = cat },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = "Delete ${cat.name}",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showEditor) {
        CategoryEditorDialog(
            existing = editingCategory,
            defaultType = selectedType,
            onDismiss = { showEditor = false },
            onSave = { name, type, iconKey, colorHex, recurring, loan ->
                onSaveCategory(editingCategory?.id, name, type, iconKey, colorHex, recurring, loan) {
                    showEditor = false
                }
            },
            onArchive = editingCategory?.let { cat ->
                {
                    onArchiveCategory(cat.id, !cat.archived)
                    showEditor = false
                }
            },
            onDelete = editingCategory?.let { cat ->
                {
                    onDeleteCategory(cat.id)
                    showEditor = false
                }
            }
        )
    }

    val targetDelete = pendingDelete
    if (targetDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text("${strings.deleteCategoryConfirmTitle} (\"${targetDelete.name}\")") },
            text = { Text(strings.deleteCategoryConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(targetDelete.id)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BudgetAmountDialog(
    title: String,
    subtitle: String,
    initialAmount: Double,
    currency: CurrencyOption,
    onDismiss: () -> Unit,
    onSave: (Double) -> Unit
) {
    val strings = LocalAppStrings.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var text by remember(initialAmount) {
        mutableStateOf(if (initialAmount > 0.0) initialAmount.toBigDecimal().stripTrailingZeros().toPlainString() else "")
    }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false),
        title = { Text(title) },
        text = {
            BackHandler {
                if (imeVisible) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else {
                    onDismiss()
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = text,
                    onValueChange = {
                        text = it
                        error = null
                    },
                    label = { Text("${strings.budgetLabel} (${currency.code})") },
                    prefix = { Text(currency.symbol) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    isError = error != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_amount_input")
                )
                if (error != null) {
                    Text(
                        text = error ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val parsed = text.trim().ifEmpty { "0" }.toDoubleOrNull()
                    if (parsed == null || parsed < 0.0) {
                        error = "Enter a valid amount (0 or higher)"
                    } else {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        onSave(parsed)
                    }
                },
                modifier = Modifier.testTag("save_budget_amount_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    existing: FinanceCategory?,
    defaultType: EntryType = EntryType.EXPENSE,
    onDismiss: () -> Unit,
    onSave: (String, EntryType, String, Long, Boolean, Boolean) -> Unit,
    onArchive: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val strings = LocalAppStrings.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val focusManager = LocalFocusManager.current
    val imeVisible = WindowInsets.isImeVisible

    var name by remember(existing) { mutableStateOf(existing?.name ?: "") }
    var type by remember(existing, defaultType) { mutableStateOf(existing?.entryType() ?: defaultType) }
    var iconKey by remember(existing) { mutableStateOf(existing?.iconKey ?: "shopping_bag") }
    var colorHex by remember(existing) {
        mutableLongStateOf(existing?.colorHex ?: CategoryChartPalette.first().toArgb().toLong() and 0xFFFFFFFFL)
    }
    var recurring by remember(existing) { mutableStateOf(existing?.recurring ?: false) }
    var loan by remember(existing) { mutableStateOf(existing?.loan ?: false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = false),
        title = { Text(if (existing == null) strings.addCategory else "Edit Category") },
        text = {
            BackHandler(enabled = !showDeleteConfirm) {
                if (imeVisible) {
                    keyboardController?.hide()
                    focusManager.clearFocus()
                } else {
                    onDismiss()
                }
            }
            Column(
                modifier = Modifier
                    .imePadding()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it.take(40)
                        error = null
                    },
                    label = { Text("Category name") },
                    singleLine = true,
                    isError = error != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("category_name_input")
                )
                if (error != null) {
                    Text(
                        text = error ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    EntryType.entries.forEachIndexed { idx, entryType ->
                        SegmentedButton(
                            selected = type == entryType,
                            onClick = { type = entryType },
                            shape = SegmentedButtonDefaults.itemShape(idx, EntryType.entries.size)
                        ) {
                            Text(
                                if (entryType == EntryType.EXPENSE) strings.expensesFilter else strings.incomeFilter
                            )
                        }
                    }
                }

                Text(strings.deductionOptionsLabel, style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilterChip(
                        selected = recurring,
                        onClick = { recurring = !recurring },
                        label = { Text(strings.recurringLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Repeat,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("category_recurring_chip")
                    )
                    FilterChip(
                        selected = loan,
                        onClick = { loan = !loan },
                        label = { Text(strings.loanLabel) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalance,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        modifier = Modifier.testTag("category_loan_chip")
                    )
                }

                Text("Color", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryChartPalette.forEach { color ->
                        val hexLong = color.toArgb().toLong() and 0xFFFFFFFFL
                        val selected = hexLong == colorHex
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(color)
                                .clickable { colorHex = hexLong },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }

                Text("Icon", style = MaterialTheme.typography.labelMedium)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    availableCategoryIcons.forEach { (key, vector) ->
                        val selected = key == iconKey
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { iconKey = key }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = vector,
                                    contentDescription = key,
                                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (onArchive != null || onDelete != null) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (onArchive != null) {
                            TextButton(onClick = onArchive) {
                                Text(
                                    text = if (existing?.archived == true) "Restore" else "Archive",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (onDelete != null) {
                            TextButton(onClick = { showDeleteConfirm = true }) {
                                Text(
                                    text = strings.deleteLabel,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val clean = name.trim()
                    if (clean.isEmpty()) {
                        error = "Please enter a category name"
                    } else {
                        keyboardController?.hide()
                        focusManager.clearFocus()
                        onSave(clean, type, iconKey, colorHex, recurring, loan)
                    }
                },
                modifier = Modifier.testTag("save_category_button")
            ) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(strings.cancel)
            }
        }
    )

    if (showDeleteConfirm && onDelete != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    if (existing != null) {
                        "${strings.deleteCategoryConfirmTitle} (\"${existing.name}\")"
                    } else {
                        strings.deleteCategoryConfirmTitle
                    }
                )
            },
            text = { Text(strings.deleteCategoryConfirmBody) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("confirm_delete_category_button")
                ) {
                    Text(strings.deleteLabel)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancel)
                }
            }
        )
    }
}
