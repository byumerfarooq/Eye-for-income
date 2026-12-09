package com.example.ui.components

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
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
import androidx.compose.material3.TextButton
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
import com.example.data.DateUtils
import com.example.data.EntryType
import com.example.data.FinanceCategory
import com.example.data.FinanceTransaction
import com.example.data.MonthlyOverviewStats
import com.example.data.UiState
import com.example.data.UserProfile
import com.example.data.YearMonthKey
import com.example.ui.i18n.LocalAppStrings
import com.example.ui.sheets.BudgetAmountDialog
import com.example.ui.sheets.CategoryEditorDialog
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalFinControlColors

private enum class HomeSubTab {
    BENTO,
    RECENT,
    INSIGHTS
}

@Composable
fun MainDashboard(
    selectedMonth: YearMonthKey,
    userProfile: UserProfile?,
    monthlyOverviewState: UiState<MonthlyOverviewStats>,
    monthTransactionsState: UiState<List<FinanceTransaction>>,
    budgetRowsState: UiState<List<BudgetAllocationRow>>,
    categoriesMap: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenLedger: () -> Unit,
    onOpenMonthly: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onOpenCategoryManager: () -> Unit,
    onOpenResetMonth: () -> Unit,
    onCopyPreviousMonthBudgets: () -> Unit,
    onApplyRecurringAndLoans: () -> Unit,
    onUpdateCategoryBudget: (String, Double) -> Unit,
    onSaveCategory: (existingId: String?, name: String, type: EntryType, iconKey: String, colorHex: Long, recurring: Boolean, loan: Boolean, () -> Unit) -> Unit,
    onArchiveCategory: (String, Boolean) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onEditTransaction: (FinanceTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

    var selectedSubTab by rememberSaveable { mutableStateOf(HomeSubTab.BENTO) }
    var editingBudgetRow by remember { mutableStateOf<BudgetAllocationRow?>(null) }
    var showCategoryEditor by remember { mutableStateOf(false) }
    var editingCategory by remember { mutableStateOf<FinanceCategory?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. User Profile Header or Setup Prompt
        item {
            ProfileGreetingCard(
                profile = userProfile,
                onOpenProfile = onOpenProfileSettings,
                onOpenCategories = onOpenCategoryManager
            )
        }

        // 2. Period Switcher
        item {
            PeriodSwitcherCard(
                label = selectedMonth.displayLabel(),
                subtitle = strings.tabHome,
                onPrevious = onPreviousMonth,
                onNext = onNextMonth,
                prevTag = "dashboard_prev_month_button",
                nextTag = "dashboard_next_month_button"
            )
        }

        // 3. Bento Summary Hero + 2 Mini Bento Cards
        when (monthlyOverviewState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item { ErrorBannerCard(monthlyOverviewState.message) }
            }

            is UiState.Success -> {
                val stats = monthlyOverviewState.data
                val budgetCap = if (stats.totalAllocatedBudget > 0.0) {
                    stats.totalAllocatedBudget
                } else {
                    stats.overallTargetBudget
                }
                val ratio = if (budgetCap > 0.0) {
                    (stats.totalExpense / budgetCap).toFloat()
                } else 0f
                val progressColor = when {
                    budgetCap > 0.0 && stats.totalExpense > budgetCap -> finColors.danger
                    budgetCap > 0.0 && ratio >= 0.85f -> finColors.warning
                    else -> onPrimaryColor
                }

                item {
                    ElevatedCard(
                        onClick = onOpenMonthly,
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.elevatedCardColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_spending_card")
                    ) {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${selectedMonth.displayLabel().uppercase()} · ${strings.spendingHeader}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.82f)
                                )
                                Text(
                                    text = strings.tabMonthly,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f)
                                )
                            }

                            Spacer(modifier = Modifier.height(6.dp))

                            Text(
                                text = formatCurrency(stats.totalExpense, currency),
                                style = LedgerTypography.heroAmount,
                                color = MaterialTheme.colorScheme.onPrimary
                            )

                            if (budgetCap > 0.0) {
                                Spacer(modifier = Modifier.height(14.dp))
                                LinearProgressIndicator(
                                    progress = { ratio.coerceIn(0f, 1f) },
                                    color = progressColor,
                                    trackColor = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.22f),
                                    strokeCap = StrokeCap.Round,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(999.dp))
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "${strings.budgetLabel}: ${formatCurrency(budgetCap, currency)}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f)
                                    )
                                    val delta = budgetCap - stats.totalExpense
                                    Text(
                                        text = if (delta >= 0.0) {
                                            "${formatCurrency(delta, currency)} ${strings.remainingLabel}"
                                        } else {
                                            "${formatCurrency(-delta, currency)} ${strings.overLabel}"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimary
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
                                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f)
                                )
                            }
                        }
                    }
                }

                // Dual Bento Stat Tiles (Income/Net + Categories/Budgeted)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.TrendingUp,
                                        contentDescription = null,
                                        tint = finColors.income,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.incomeLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = formatCurrency(stats.totalIncome, currency),
                                    style = LedgerTypography.cardAmount,
                                    fontWeight = FontWeight.Bold,
                                    color = finColors.income,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val net = stats.netCashflow
                                Text(
                                    text = "${strings.netLabel}: ${if (net >= 0.0) "+" else ""}${formatCurrency(net, currency)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (net >= 0.0) MaterialTheme.colorScheme.onSurfaceVariant else finColors.danger,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Surface(
                            onClick = onOpenCategoryManager,
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("dashboard_categories_bento_tile")
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = strings.manageCategories,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = strings.manageCategories,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                val activeCount = categoriesMap.values.count { !it.archived }
                                Text(
                                    text = "$activeCount",
                                    style = LedgerTypography.cardAmount,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "${strings.budgetLabel}: ${formatCurrency(stats.totalAllocatedBudget, currency)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Home Sub-Tabs (Bento Grid / Recent / Insights)
        item {
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp)
            ) {
                val tabs = listOf(
                    HomeSubTab.BENTO to strings.homeBentoGrid,
                    HomeSubTab.RECENT to strings.homeRecent,
                    HomeSubTab.INSIGHTS to strings.homeOverview
                )
                tabs.forEachIndexed { idx, (tab, title) ->
                    SegmentedButton(
                        selected = selectedSubTab == tab,
                        onClick = { selectedSubTab = tab },
                        shape = SegmentedButtonDefaults.itemShape(idx, tabs.size),
                        modifier = Modifier.testTag("home_subtab_${tab.name.lowercase()}")
                    ) {
                        Text(title, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        when (selectedSubTab) {
            HomeSubTab.BENTO -> {
                // Header action row for Bento Grid
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.tabBudgets} · ${strings.homeBentoGrid}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(
                                onClick = onCopyPreviousMonthBudgets,
                                modifier = Modifier.testTag("dashboard_copy_budgets_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Copy", maxLines = 1)
                            }
                            TextButton(
                                onClick = {
                                    editingCategory = null
                                    showCategoryEditor = true
                                },
                                modifier = Modifier.testTag("dashboard_add_category_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.addCategory, maxLines = 1)
                            }
                        }
                    }
                }

                when (budgetRowsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    is UiState.Error -> {
                        item { ErrorBannerCard(budgetRowsState.message) }
                    }

                    is UiState.Success -> {
                        val sortedRows = budgetRowsState.data.sortedWith(
                            compareByDescending<BudgetAllocationRow> { it.spentThisMonth }
                                .thenByDescending { it.allocatedAmount }
                                .thenBy { it.category.sortOrder }
                        )

                        if (sortedRows.isEmpty()) {
                            item {
                                LedgerEmptyState(
                                    title = strings.manageCategories,
                                    subtitle = "Tap + ${strings.addCategory} to customize your spending buckets.",
                                    icon = Icons.Rounded.Category
                                )
                            }
                        } else {
                            // Bento Hero Card for top category when > 2 categories exist
                            val featured = sortedRows.first()
                            val restRows = if (sortedRows.size > 1) sortedRows.drop(1) else emptyList()

                            item(key = "bento_featured_${featured.category.id}") {
                                FeaturedBentoBudgetCard(
                                    row = featured,
                                    currency = currency,
                                    onTapAllocate = { editingBudgetRow = featured },
                                    onTapEditCategory = {
                                        editingCategory = featured.category
                                        showCategoryEditor = true
                                    }
                                )
                            }

                            val pairs = restRows.chunked(2)
                            items(pairs, key = { pair -> pair.joinToString("_") { it.category.id } }) { pair ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(IntrinsicSize.Max),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    pair.forEach { row ->
                                        BentoBudgetCard(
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
                                        AddCategoryBentoTile(
                                            onClick = {
                                                editingCategory = null
                                                showCategoryEditor = true
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .fillMaxHeight()
                                        )
                                    }
                                }
                            }

                            if (restRows.size % 2 == 0) {
                                item(key = "bento_add_category_full") {
                                    AddCategoryBentoTile(
                                        onClick = {
                                            editingCategory = null
                                            showCategoryEditor = true
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // Always keep Recent Expenses Material 3 preview right below Bento Grid
                item {
                    RecentExpensesHeader(
                        title = strings.recentExpenses,
                        viewAllLabel = strings.viewAll,
                        onOpenLedger = onOpenLedger
                    )
                }

                when (monthTransactionsState) {
                    is UiState.Loading -> {}
                    is UiState.Error -> {
                        item { ErrorBannerCard(monthTransactionsState.message) }
                    }
                    is UiState.Success -> {
                        val recentExpenses = monthTransactionsState.data
                            .filter { it.entryType() == EntryType.EXPENSE }
                            .take(4)

                        if (recentExpenses.isEmpty()) {
                            item {
                                LedgerEmptyState(
                                    title = "No recent expenses in ${selectedMonth.displayLabel()}",
                                    subtitle = "Tap + to log your first expense and see it summarized here.",
                                    icon = Icons.Rounded.ReceiptLong
                                )
                            }
                        } else {
                            items(recentExpenses, key = { "bento_recent_${it.id}" }) { tx ->
                                RecentExpenseCard(
                                    tx = tx,
                                    category = categoriesMap[tx.categoryId],
                                    currency = currency,
                                    onClick = { onEditTransaction(tx) }
                                )
                            }
                        }
                    }
                }
            }

            HomeSubTab.RECENT -> {
                item {
                    RecentExpensesHeader(
                        title = strings.recentExpenses,
                        viewAllLabel = strings.viewAll,
                        onOpenLedger = onOpenLedger
                    )
                }

                when (monthTransactionsState) {
                    is UiState.Loading -> {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator()
                            }
                        }
                    }

                    is UiState.Error -> {
                        item { ErrorBannerCard(monthTransactionsState.message) }
                    }

                    is UiState.Success -> {
                        val recentExpenses = monthTransactionsState.data
                            .filter { it.entryType() == EntryType.EXPENSE }
                            .take(10)

                        if (recentExpenses.isEmpty()) {
                            item {
                                LedgerEmptyState(
                                    title = "No recent expenses in ${selectedMonth.displayLabel()}",
                                    subtitle = "Tap + to log your first expense and see it summarized here.",
                                    icon = Icons.Rounded.ReceiptLong
                                )
                            }
                        } else {
                            items(recentExpenses, key = { it.id }) { tx ->
                                RecentExpenseCard(
                                    tx = tx,
                                    category = categoriesMap[tx.categoryId],
                                    currency = currency,
                                    onClick = { onEditTransaction(tx) }
                                )
                            }
                        }
                    }
                }
            }

            HomeSubTab.INSIGHTS -> {
                item {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "${selectedMonth.displayLabel()} · Quick Controls",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = onOpenCategoryManager,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Category, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.manageCategories, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                OutlinedButton(
                                    onClick = onOpenProfileSettings,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Rounded.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(strings.profileSectionTitle, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            FilledTonalButton(
                                onClick = onApplyRecurringAndLoans,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_insights_deduct_recurring_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Repeat,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(strings.applyRecurringLoansLabel)
                            }
                            OutlinedButton(
                                onClick = onOpenResetMonth,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("home_insights_reset_month_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.RestartAlt,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.resetMonthButton,
                                    color = MaterialTheme.colorScheme.error
                                )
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
private fun ProfileGreetingCard(
    profile: UserProfile?,
    onOpenProfile: () -> Unit,
    onOpenCategories: () -> Unit
) {
    val strings = LocalAppStrings.current
    val name = profile?.displayName?.trim().orEmpty()
    val role = profile?.profileRole?.trim().orEmpty().ifEmpty { "Personal" }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenProfile)
            .testTag("dashboard_profile_card")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    if (name.isNotEmpty()) {
                        Text(
                            text = name.take(1).uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (name.isNotEmpty()) name else strings.completeProfileTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (name.isNotEmpty()) role else strings.completeProfileSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = if (name.isEmpty()) onOpenProfile else onOpenCategories,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = if (name.isEmpty()) strings.createProfileAction else strings.manageCategories,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun FeaturedBentoBudgetCard(
    row: BudgetAllocationRow,
    currency: CurrencyOption,
    onTapAllocate: () -> Unit,
    onTapEditCategory: () -> Unit
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    val catColor = Color(row.category.colorHex)
    val over = row.allocatedAmount > 0.0 && row.spentThisMonth > row.allocatedAmount
    val ratio = when {
        row.allocatedAmount > 0.0 -> (row.spentThisMonth / row.allocatedAmount).toFloat().coerceIn(0f, 1f)
        row.spentThisMonth > 0.0 -> 1f
        else -> 0f
    }
    val barColor = when {
        over -> finColors.danger
        row.allocatedAmount > 0.0 && ratio >= 0.85f -> finColors.warning
        else -> catColor
    }

    Surface(
        onClick = onTapAllocate,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (over) finColors.danger.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_bento_card_${row.category.id}")
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = catColor.copy(alpha = 0.16f),
                    modifier = Modifier.size(44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIconFor(row.category.iconKey),
                            contentDescription = row.category.name,
                            tint = catColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = row.category.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            append("${strings.spentLabel}: ${formatCurrency(row.spentThisMonth, currency)}")
                            if (row.category.recurring) {
                                append(" · ")
                                append(strings.recurringLabel)
                            }
                            if (row.category.loan) {
                                append(" · ")
                                append(strings.loanLabel)
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (over) finColors.danger else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatCurrency(row.allocatedAmount, currency),
                        style = LedgerTypography.rowAmount,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = strings.tapToAllocate,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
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
                Spacer(modifier = Modifier.height(10.dp))
                LinearProgressIndicator(
                    progress = { ratio },
                    color = barColor,
                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                    strokeCap = StrokeCap.Round,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(7.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
            }
        }
    }
}

@Composable
private fun BentoBudgetCard(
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
    val ratio = when {
        row.allocatedAmount > 0.0 -> (row.spentThisMonth / row.allocatedAmount).toFloat().coerceIn(0f, 1f)
        row.spentThisMonth > 0.0 -> 1f
        else -> 0f
    }
    val barColor = when {
        over -> finColors.danger
        row.allocatedAmount > 0.0 && ratio >= 0.85f -> finColors.warning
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
        modifier = modifier.testTag("home_bento_card_${row.category.id}")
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
                    progress = { ratio },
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
private fun AddCategoryBentoTile(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag("home_bento_add_category_tile")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.addCategory,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = strings.addCategory,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentExpensesHeader(
    title: String,
    viewAllLabel: String,
    onOpenLedger: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        TextButton(
            onClick = onOpenLedger,
            modifier = Modifier.testTag("dashboard_view_all_button")
        ) {
            Text(viewAllLabel)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun RecentExpenseCard(
    tx: FinanceTransaction,
    category: FinanceCategory?,
    currency: CurrencyOption,
    onClick: () -> Unit
) {
    val catColor = Color(category?.colorHex ?: 0xFF475569L)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_recent_expense_card_${tx.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = catColor.copy(alpha = 0.14f),
                modifier = Modifier.size(42.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = categoryIconFor(category?.iconKey ?: "more_horiz"),
                        contentDescription = category?.name ?: "Category",
                        tint = catColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category?.name ?: "Uncategorized",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val strings = LocalAppStrings.current
                val sub = buildString {
                    append(DateUtils.formatFullDate(tx.dateMillis))
                    append(" · ")
                    append(tx.method().label)
                    if (tx.recurring || category?.recurring == true) {
                        append(" · ")
                        append(strings.recurringLabel)
                    }
                    if (tx.loan || category?.loan == true) {
                        append(" · ")
                        append(strings.loanLabel)
                    }
                    if (tx.note.isNotBlank()) {
                        append(" · ")
                        append(tx.note)
                    }
                }
                Text(
                    text = sub,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Text(
                text = "-${formatCurrency(tx.amount, currency)}",
                style = LedgerTypography.rowAmount,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
