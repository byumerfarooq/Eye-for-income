package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CurrencyOption
import com.example.data.DailyTransactionGroup
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.UiState
import com.example.data.YearMonthKey
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LedgerEmptyState
import com.example.ui.components.PeriodSwitcherCard
import com.example.ui.components.categoryIconFor
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalFinControlColors

@Composable
fun LedgerTab(
    selectedMonth: YearMonthKey,
    groupsState: UiState<List<DailyTransactionGroup>>,
    categories: List<FinanceCategory>,
    categoriesMap: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    searchQuery: String,
    selectedCategoryFilter: String?,
    entryTypeFilter: EntryType?,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onToggleCategoryFilter: (String?) -> Unit,
    onToggleTypeFilter: (EntryType?) -> Unit,
    onEditTransaction: (FinanceTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PeriodSwitcherCard(
                label = selectedMonth.displayLabel(),
                subtitle = strings.tabLedger,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                prevTag = "ledger_prev_month_button",
                nextTag = "ledger_next_month_button"
            )
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = { Text(strings.searchPlaceholder) },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null
                    )
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ledger_search_input")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = entryTypeFilter == EntryType.EXPENSE,
                    onClick = { onToggleTypeFilter(EntryType.EXPENSE) },
                    label = { Text(strings.expensesFilter) },
                    modifier = Modifier.testTag("filter_expenses_chip")
                )
                FilterChip(
                    selected = entryTypeFilter == EntryType.INCOME,
                    onClick = { onToggleTypeFilter(EntryType.INCOME) },
                    label = { Text(strings.incomeFilter) },
                    modifier = Modifier.testTag("filter_income_chip")
                )
                categories.filter { !it.archived }.forEach { cat ->
                    FilterChip(
                        selected = selectedCategoryFilter == cat.id,
                        onClick = { onToggleCategoryFilter(cat.id) },
                        label = { Text(cat.name) },
                        leadingIcon = {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(Color(cat.colorHex))
                            )
                        }
                    )
                }
            }
        }

        when (groupsState) {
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
                item { ErrorBannerCard(groupsState.message) }
            }

            is UiState.Success -> {
                val groups = groupsState.data
                if (groups.isEmpty()) {
                    item {
                        LedgerEmptyState(
                            title = "No entries for ${selectedMonth.displayLabel()}",
                            subtitle = if (searchQuery.isNotBlank() || selectedCategoryFilter != null || entryTypeFilter != null) {
                                "Try clearing your search or category filter."
                            } else {
                                "Tap the + button below to record your first date-wise expense or income."
                            },
                            icon = Icons.Rounded.ReceiptLong
                        )
                    }
                } else {
                    val monthExpense = groups.sumOf { it.expenseSubtotal }
                    val monthIncome = groups.sumOf { it.incomeSubtotal }

                    item {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "Filtered Outflow",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    Text(
                                        text = formatCurrency(monthExpense, currency),
                                        style = LedgerTypography.cardAmount,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                }
                                if (monthIncome > 0.0) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "Filtered Inflow",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                        Text(
                                            text = "+${formatCurrency(monthIncome, currency)}",
                                            style = LedgerTypography.rowAmount,
                                            color = finColors.income
                                        )
                                    }
                                }
                            }
                        }
                    }

                    items(groups, key = { it.dayKey }) { group ->
                        DailyGroupCard(
                            group = group,
                            categoriesMap = categoriesMap,
                            currency = currency,
                            onEditTransaction = onEditTransaction
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DailyGroupCard(
    group: DailyTransactionGroup,
    categoriesMap: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    onEditTransaction: (FinanceTransaction) -> Unit
) {
    val finColors = LocalFinControlColors.current

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("daily_group_${group.dayKey}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = group.headerLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (group.incomeSubtotal > 0.0) {
                        Text(
                            text = "+${formatCurrency(group.incomeSubtotal, currency)}",
                            style = LedgerTypography.axisLabel,
                            fontWeight = FontWeight.SemiBold,
                            color = finColors.income
                        )
                    }
                    if (group.expenseSubtotal > 0.0) {
                        Text(
                            text = "-${formatCurrency(group.expenseSubtotal, currency)}",
                            style = LedgerTypography.axisLabel,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            group.entries.forEachIndexed { index, tx ->
                val cat = categoriesMap[tx.categoryId]
                val catColor = Color(cat?.colorHex ?: 0xFF475569L)
                val isIncome = tx.entryType() == EntryType.INCOME
                val strings = LocalAppStrings.current

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onEditTransaction(tx) }
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .testTag("transaction_row_${tx.id}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = catColor.copy(alpha = 0.14f),
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = categoryIconFor(cat?.iconKey ?: "more_horiz"),
                                contentDescription = cat?.name ?: "Category",
                                tint = catColor,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = cat?.name ?: "Uncategorized",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val meta = buildString {
                            append(tx.method().label)
                            if (tx.recurring || cat?.recurring == true) {
                                append(" · ")
                                append(strings.recurringLabel)
                            }
                            if (tx.loan || cat?.loan == true) {
                                append(" · ")
                                append(strings.loanLabel)
                            }
                            if (tx.note.isNotBlank()) {
                                append(" · ")
                                append(tx.note)
                            }
                        }
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text = if (isIncome) {
                            "+${formatCurrency(tx.amount, currency)}"
                        } else {
                            "-${formatCurrency(tx.amount, currency)}"
                        },
                        style = LedgerTypography.rowAmount,
                        color = if (isIncome) finColors.income else MaterialTheme.colorScheme.onSurface
                    )
                }

                if (index < group.entries.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}
