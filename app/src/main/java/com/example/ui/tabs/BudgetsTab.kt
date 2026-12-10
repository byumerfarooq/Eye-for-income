package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BudgetAllocationRow
import com.example.data.CurrencyOption
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.UiState
import com.example.data.YearMonthKey
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.PeriodSwitcherCard
import com.example.ui.components.categoryIconFor
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.sheets.BudgetAmountDialog
import com.example.ui.sheets.CategoryEditorDialog
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalFinControlColors

@Composable
fun BudgetsTab(
    selectedMonth: YearMonthKey,
    allocationsState: UiState<List<BudgetAllocationRow>>,
    monthlyTargetBudget: Double,
    currency: CurrencyOption,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onUpdateCategoryBudget: (String, Double) -> Unit,
    onCopyPreviousMonth: () -> Unit,
    onApplyRecurringAndLoans: () -> Unit,
    onSaveCategory: (existingId: String?, name: String, type: EntryType, iconKey: String, colorHex: Long, recurring: Boolean, loan: Boolean, () -> Unit) -> Unit,
    onArchiveCategory: (String, Boolean) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onOpenCategoryManager: () -> Unit,
    onUpdateMonthlyTarget: (Double) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    var editingBudgetRow by remember { mutableStateOf<BudgetAllocationRow?>(null) }
    var showTargetDialog by remember { mutableStateOf(false) }
    var showCategoryEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<FinanceCategory?>(null) }
    var isGridView by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PeriodSwitcherCard(
                label = selectedMonth.displayLabel(),
                subtitle = strings.tabBudgets,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                prevTag = "budgets_prev_month_button",
                nextTag = "budgets_next_month_button"
            )
        }

        when (allocationsState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 48.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item { ErrorBannerCard(allocationsState.message) }
            }

            is UiState.Success -> {
                val rows = allocationsState.data
                val totalAllocated = rows.sumOf { it.allocatedAmount }
                val diff = monthlyTargetBudget - totalAllocated
                val ratio = if (monthlyTargetBudget > 0.0) {
                    (totalAllocated / monthlyTargetBudget).toFloat().coerceIn(0f, 1f)
                } else 0f

                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Allocated vs. Monthly Cap",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${formatCurrency(totalAllocated, currency)} / ${formatCurrency(monthlyTargetBudget, currency)}",
                                        style = LedgerTypography.cardAmount,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                FilledTonalButton(
                                    onClick = { showTargetDialog = true },
                                    modifier = Modifier.testTag("edit_target_cap_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Cap")
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            LinearProgressIndicator(
                                progress = { ratio },
                                color = if (diff >= 0.0) finColors.healthy else finColors.danger,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                strokeCap = StrokeCap.Round,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(999.dp))
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = if (diff >= 0.0) {
                                    "${formatCurrency(diff, currency)} unallocated room"
                                } else {
                                    "${formatCurrency(-diff, currency)} over monthly target cap"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = if (diff >= 0.0) finColors.healthy else finColors.danger
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = onCopyPreviousMonth,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("copy_prev_month_budgets_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Copy Last", maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onOpenCategoryManager,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("open_category_manager_from_budgets")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Category,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.manageCategories, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onApplyRecurringAndLoans,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("budgets_deduct_recurring_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.applyRecurringLoansLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Button(
                                    onClick = {
                                        editingCategory = null
                                        showCategoryEditor = true
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("add_category_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.addCategory, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                        }
                    }
                }

                // List / Grid toggle for all category budgets in Budgets Tab
                item {
                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("budgets_view_toggle")
                    ) {
                        SegmentedButton(
                            selected = !isGridView,
                            onClick = { isGridView = false },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ViewList,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("budgets_list_view_button")
                        ) {
                            Text(strings.homeListView, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        SegmentedButton(
                            selected = isGridView,
                            onClick = { isGridView = true },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            icon = {
                                Icon(
                                    imageVector = Icons.Rounded.GridView,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            modifier = Modifier.testTag("budgets_grid_view_button")
                        ) {
                            Text(strings.homeGridView, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }

                if (!isGridView) {
                    items(rows, key = { it.category.id }) { row ->
                        BudgetListRowCard(
                            row = row,
                            currency = currency,
                            onTapAllocate = { editingBudgetRow = row },
                            onTapEditCategory = {
                                editingCategory = row.category
                                showCategoryEditor = true
                            }
                        )
                    }
                } else {
                    val pairs = rows.chunked(2)
                    items(pairs, key = { pair -> "bgrid_${pair.joinToString("_") { it.category.id }}" }) { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { row ->
                                BudgetGridCard(
                                    row = row,
                                    currency = currency,
                                    onTapAllocate = { editingBudgetRow = row },
                                    onTapEditCategory = {
                                        editingCategory = row.category
                                        showCategoryEditor = true
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                )
                            }
                            if (pair.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    val activeBudgetRow = editingBudgetRow
    if (activeBudgetRow != null) {
        BudgetAmountDialog(
            title = "${activeBudgetRow.category.name} ${strings.budgetLabel}",
            subtitle = "${selectedMonth.displayLabel()} · ${strings.spentLabel} ${formatCurrency(activeBudgetRow.spentThisMonth, currency)}",
            initialAmount = activeBudgetRow.allocatedAmount,
            currency = currency,
            onDismiss = { editingBudgetRow = null },
            onSave = { newAmt ->
                onUpdateCategoryBudget(activeBudgetRow.category.id, newAmt)
                editingBudgetRow = null
            }
        )
    }

    if (showTargetDialog) {
        BudgetAmountDialog(
            title = strings.monthlyCapLabel,
            subtitle = "Overall monthly spending target used on Annual & Budget dashboards",
            initialAmount = monthlyTargetBudget,
            currency = currency,
            onDismiss = { showTargetDialog = false },
            onSave = { newAmt ->
                onUpdateMonthlyTarget(newAmt)
                showTargetDialog = false
            }
        )
    }

    if (showCategoryEditor) {
        CategoryEditorDialog(
            existing = editingCategory,
            onDismiss = { showCategoryEditor = false },
            onSave = { name, type, iconKey, colorHex, recurring, loan ->
                onSaveCategory(editingCategory?.id, name, type, iconKey, colorHex, recurring, loan) {
                    showCategoryEditor = false
                }
            },
            onArchive = editingCategory?.let { cat ->
                {
                    onArchiveCategory(cat.id, !cat.archived)
                    showCategoryEditor = false
                }
            },
            onDelete = editingCategory?.let { cat ->
                {
                    onDeleteCategory(cat.id)
                    showCategoryEditor = false
                }
            }
        )
    }
}

@Composable
private fun BudgetListRowCard(
    row: BudgetAllocationRow,
    currency: CurrencyOption,
    onTapAllocate: () -> Unit,
    onTapEditCategory: () -> Unit
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    val catColor = Color(row.category.colorHex)
    val over = row.allocatedAmount > 0.0 && row.spentThisMonth > row.allocatedAmount
    val itemRatio = when {
        row.allocatedAmount > 0.0 -> (row.spentThisMonth / row.allocatedAmount).toFloat().coerceIn(0f, 1f)
        row.spentThisMonth > 0.0 -> 1f
        else -> 0f
    }
    val barColor = when {
        over -> finColors.danger
        row.allocatedAmount > 0.0 && itemRatio >= 0.85f -> finColors.warning
        else -> catColor
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onTapAllocate)
            .testTag("budget_row_${row.category.id}"),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (over) finColors.danger.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = catColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(40.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIconFor(row.category.iconKey),
                            contentDescription = row.category.name,
                            tint = catColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.category.name,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    val subLine = buildString {
                        append("${strings.spentLabel} ${formatCurrency(row.spentThisMonth, currency)}")
                        if (row.category.recurring) {
                            append(" · ")
                            append(strings.recurringLabel)
                        }
                        if (row.category.loan) {
                            append(" · ")
                            append(strings.loanLabel)
                        }
                    }
                    Text(
                        text = subLine,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (over) finColors.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatCurrency(row.allocatedAmount, currency),
                        style = LedgerTypography.rowAmount,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1
                    )
                    Text(
                        text = strings.tapToAllocate,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                IconButton(
                    onClick = onTapEditCategory,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${row.category.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (row.allocatedAmount > 0.0 || row.spentThisMonth > 0.0) {
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { itemRatio },
                    color = barColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
        }
    }
}

@Composable
private fun BudgetGridCard(
    row: BudgetAllocationRow,
    currency: CurrencyOption,
    onTapAllocate: () -> Unit,
    onTapEditCategory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    val catColor = Color(row.category.colorHex)
    val over = row.allocatedAmount > 0.0 && row.spentThisMonth > row.allocatedAmount
    val itemRatio = when {
        row.allocatedAmount > 0.0 -> (row.spentThisMonth / row.allocatedAmount).toFloat().coerceIn(0f, 1f)
        row.spentThisMonth > 0.0 -> 1f
        else -> 0f
    }
    val barColor = when {
        over -> finColors.danger
        row.allocatedAmount > 0.0 && itemRatio >= 0.85f -> finColors.warning
        else -> catColor
    }

    Surface(
        onClick = onTapAllocate,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (over) finColors.danger.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.testTag("budget_grid_card_${row.category.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = catColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIconFor(row.category.iconKey),
                            contentDescription = row.category.name,
                            tint = catColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onTapEditCategory,
                    modifier = Modifier.size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit ${row.category.name}",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = row.category.name,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(6.dp))

            Column {
                Text(
                    text = if (row.allocatedAmount > 0.0) {
                        formatCurrency(row.allocatedAmount, currency)
                    } else {
                        strings.tapToAllocate
                    },
                    style = LedgerTypography.rowAmount,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = buildString {
                        append("${strings.spentLabel}: ${formatCurrency(row.spentThisMonth, currency)}")
                        if (row.category.recurring) append(" · Fixed")
                        if (row.category.loan) append(" · Loan")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (over) finColors.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { itemRatio },
                    color = barColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
        }
    }
}
