package com.example.ui.tabs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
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
import com.example.data.CategoryMonthlySummary
import com.example.data.CurrencyOption
import com.example.data.DateUtils
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.MonthlyOverviewStats
import com.example.data.UiState
import com.example.data.YearMonthKey
import com.example.ui.components.CategoryDonutChart
import com.example.ui.components.ErrorBannerCard
import com.example.ui.components.LedgerEmptyState
import com.example.ui.components.PeriodSwitcherCard
import com.example.ui.components.categoryIconFor
import com.example.ui.components.formatCurrency
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalFinControlColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyTab(
    selectedMonth: YearMonthKey,
    overviewState: UiState<MonthlyOverviewStats>,
    monthTransactionsState: UiState<List<FinanceTransaction>>,
    categoriesMap: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onAddIncome: () -> Unit,
    onEditTransaction: (FinanceTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    var highlightedCategoryId by remember { mutableStateOf<String?>(null) }
    var drillDownCategory by remember { mutableStateOf<CategoryMonthlySummary?>(null) }

    val incomeEntries = remember(monthTransactionsState) {
        (monthTransactionsState as? UiState.Success)?.data
            ?.filter { it.entryType() == EntryType.INCOME }
            ?.sortedByDescending { it.dateMillis }
            .orEmpty()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PeriodSwitcherCard(
                label = selectedMonth.displayLabel(),
                subtitle = strings.tabMonthly,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                prevTag = "monthly_prev_month_button",
                nextTag = "monthly_next_month_button"
            )
        }

        when (overviewState) {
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
                item { ErrorBannerCard(overviewState.message) }
            }

            is UiState.Success -> {
                val stats = overviewState.data
                item {
                    MonthlyHeroCard(
                        stats = stats,
                        currency = currency,
                        onAddIncome = onAddIncome
                    )
                }

                // Dedicated Income Breakdown section so monthly income is always crystal clear
                item {
                    MonthlyIncomeSectionCard(
                        incomeEntries = incomeEntries,
                        totalIncome = stats.totalIncome,
                        categoriesMap = categoriesMap,
                        currency = currency,
                        onAddIncome = onAddIncome,
                        onEditTransaction = onEditTransaction
                    )
                }

                item {
                    CategoryDonutChart(
                        summaries = stats.categorySummaries,
                        totalExpense = stats.totalExpense,
                        currency = currency,
                        selectedCategoryId = highlightedCategoryId,
                        onSelectCategory = { highlightedCategoryId = it }
                    )
                }

                if (stats.categorySummaries.all { it.spent == 0.0 && it.allocated == 0.0 }) {
                    item {
                        LedgerEmptyState(
                            title = "No category activity yet",
                            subtitle = "Add expenses or set monthly budgets in the Budgets tab to monitor category burn rates.",
                            icon = Icons.Rounded.PieChart
                        )
                    }
                } else {
                    item {
                        Text(
                            text = "Category Performance",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(stats.categorySummaries, key = { it.category.id }) { summary ->
                        val statusColor = when {
                            summary.allocated > 0.0 && summary.spent > summary.allocated -> finColors.danger
                            summary.allocated > 0.0 && summary.progressRatio >= 0.85f -> finColors.warning
                            else -> finColors.healthy
                        }
                        val isHighlighted = highlightedCategoryId == null || highlightedCategoryId == summary.category.id

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { drillDownCategory = summary }
                                .testTag("monthly_category_card_${summary.category.id}"),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = if (isHighlighted) 1f else 0.55f),
                            border = BorderStroke(
                                width = if (highlightedCategoryId == summary.category.id) 1.5.dp else 1.dp,
                                color = if (highlightedCategoryId == summary.category.id) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            )
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    val catColor = Color(summary.category.colorHex)
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = catColor.copy(alpha = 0.14f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = categoryIconFor(summary.category.iconKey),
                                                contentDescription = summary.category.name,
                                                tint = catColor,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = summary.category.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        val entryLabel = if (summary.transactionCount == 1) "1 entry" else "${summary.transactionCount} entries"
                                        val subText = buildString {
                                            append(entryLabel)
                                            if (summary.category.recurring) {
                                                append(" · ")
                                                append(strings.recurringLabel)
                                            }
                                            if (summary.category.loan) {
                                                append(" · ")
                                                append(strings.loanLabel)
                                            }
                                        }
                                        Text(
                                            text = subText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = formatCurrency(summary.spent, currency),
                                            style = LedgerTypography.rowAmount,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (summary.allocated > 0.0) {
                                                "of ${formatCurrency(summary.allocated, currency)}"
                                            } else {
                                                "No limit set"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (summary.allocated > 0.0) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    LinearProgressIndicator(
                                        progress = { summary.progressRatio.coerceIn(0f, 1f) },
                                        color = statusColor,
                                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                        strokeCap = StrokeCap.Round,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp))
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        val pct = (summary.progressRatio * 100).toInt()
                                        Text(
                                            text = "$pct% used",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = statusColor
                                        )
                                        Text(
                                            text = if (summary.remaining >= 0.0) {
                                                "${formatCurrency(summary.remaining, currency)} left"
                                            } else {
                                                "${formatCurrency(-summary.remaining, currency)} over"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (summary.remaining >= 0.0) {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            } else {
                                                finColors.danger
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    val activeDrillDown = drillDownCategory
    if (activeDrillDown != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        val catTransactions = (monthTransactionsState as? UiState.Success)?.data
            ?.filter { it.categoryId == activeDrillDown.category.id && it.entryType() == EntryType.EXPENSE }
            .orEmpty()

        ModalBottomSheet(
            onDismissRequest = { drillDownCategory = null },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = "${activeDrillDown.category.name} · ${selectedMonth.displayLabel()}",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Spent ${formatCurrency(activeDrillDown.spent, currency)} of ${formatCurrency(activeDrillDown.allocated, currency)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(14.dp))

                if (catTransactions.isEmpty()) {
                    Text(
                        text = "No expenses recorded in this category for ${selectedMonth.displayLabel()}.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    catTransactions.forEachIndexed { idx, tx ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    drillDownCategory = null
                                    onEditTransaction(tx)
                                }
                                .padding(vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = DateUtils.formatFullDate(tx.dateMillis),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (tx.note.isNotBlank()) {
                                    Text(
                                        text = tx.note,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = formatCurrency(tx.amount, currency),
                                style = LedgerTypography.rowAmount,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (idx < catTransactions.lastIndex) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun MonthlyHeroCard(
    stats: MonthlyOverviewStats,
    currency: CurrencyOption,
    onAddIncome: () -> Unit
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    val remainingColor = if (stats.remainingBudget >= 0.0) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.errorContainer
    }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.primary
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "MONTHLY SPEND",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f)
                )
                FilledTonalButton(
                    onClick = onAddIncome,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("monthly_hero_add_income_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = strings.addIncomeLabel,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = formatCurrency(stats.totalExpense, currency),
                style = LedgerTypography.heroAmount,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Allocated Budget",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                    )
                    Text(
                        text = formatCurrency(stats.totalAllocatedBudget, currency),
                        style = LedgerTypography.rowAmount,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = if (stats.remainingBudget >= 0.0) "Remaining" else "Over Budget",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                    )
                    Text(
                        text = formatCurrency(
                            if (stats.remainingBudget >= 0.0) stats.remainingBudget else -stats.remainingBudget,
                            currency
                        ),
                        style = LedgerTypography.rowAmount,
                        fontWeight = FontWeight.Bold,
                        color = remainingColor
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f))
            )
            Spacer(modifier = Modifier.height(12.dp))

            // Always show Monthly Income and Net Cashflow prominently
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = strings.incomeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                    )
                    Text(
                        text = formatCurrency(stats.totalIncome, currency),
                        style = LedgerTypography.rowAmount,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = strings.netLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.78f)
                    )
                    val net = stats.netCashflow
                    Text(
                        text = "${if (net >= 0.0) "+" else ""}${formatCurrency(net, currency)}",
                        style = LedgerTypography.rowAmount,
                        fontWeight = FontWeight.Bold,
                        color = if (net >= 0.0) MaterialTheme.colorScheme.onPrimary else finColors.warning
                    )
                }
            }

            if (stats.recurringExpenseTotal > 0.0 || stats.loanExpenseTotal > 0.0) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = buildString {
                        if (stats.recurringExpenseTotal > 0.0) {
                            append("${strings.recurringLabel}: ${formatCurrency(stats.recurringExpenseTotal, currency)}")
                        }
                        if (stats.loanExpenseTotal > 0.0) {
                            if (isNotEmpty()) append(" · ")
                            append("${strings.loanLabel}: ${formatCurrency(stats.loanExpenseTotal, currency)}")
                        }
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                )
            }
        }
    }
}

@Composable
private fun MonthlyIncomeSectionCard(
    incomeEntries: List<FinanceTransaction>,
    totalIncome: Double,
    categoriesMap: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    onAddIncome: () -> Unit,
    onEditTransaction: (FinanceTransaction) -> Unit
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("monthly_income_breakdown_card")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                        contentDescription = null,
                        tint = finColors.income,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = strings.incomeSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                Text(
                    text = formatCurrency(totalIncome, currency),
                    style = LedgerTypography.rowAmount,
                    fontWeight = FontWeight.Bold,
                    color = finColors.income
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (incomeEntries.isEmpty()) {
                Text(
                    text = strings.noIncomeThisMonth,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                FilledTonalButton(
                    onClick = onAddIncome,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("monthly_empty_add_income_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addIncomeLabel)
                }
            } else {
                incomeEntries.forEachIndexed { idx, tx ->
                    val cat = categoriesMap[tx.categoryId]
                    val catColor = Color(cat?.colorHex ?: 0xFF0D7C66L)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onEditTransaction(tx) }
                            .padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = catColor.copy(alpha = 0.14f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = categoryIconFor(cat?.iconKey ?: "payments"),
                                    contentDescription = cat?.name ?: strings.incomeLabel,
                                    tint = catColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = cat?.name ?: strings.incomeLabel,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(DateUtils.formatFullDate(tx.dateMillis))
                                    if (tx.note.isNotBlank()) {
                                        append(" · ")
                                        append(tx.note)
                                    }
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "+${formatCurrency(tx.amount, currency)}",
                            style = LedgerTypography.rowAmount,
                            fontWeight = FontWeight.SemiBold,
                            color = finColors.income
                        )
                    }
                    if (idx < incomeEntries.lastIndex) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }
}
