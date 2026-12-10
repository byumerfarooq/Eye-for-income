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
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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
import com.example.ui.theme.LedgerTypography
import com.example.ui.theme.LocalFinControlColors

@Composable
fun MainDashboard(
    selectedMonth: YearMonthKey,
    userProfile: UserProfile?,
    monthlyOverviewState: UiState<MonthlyOverviewStats>,
    monthTransactionsState: UiState<List<FinanceTransaction>>,
    categoriesMap: Map<String, FinanceCategory>,
    currency: CurrencyOption,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onOpenLedger: () -> Unit,
    onOpenMonthly: () -> Unit,
    onOpenBudgets: () -> Unit,
    onOpenProfileSettings: () -> Unit,
    onAddIncome: () -> Unit,
    onEditTransaction: (FinanceTransaction) -> Unit,
    modifier: Modifier = Modifier
) {
    val finColors = LocalFinControlColors.current
    val strings = LocalAppStrings.current
    val onPrimaryColor = MaterialTheme.colorScheme.onPrimary

    var isGridView by rememberSaveable { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. User Profile Header (only profile setup/edit, no duplicate category CTA)
        item {
            ProfileGreetingCard(
                profile = userProfile,
                onOpenProfile = onOpenProfileSettings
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

        // 3. Monthly Spending Hero + Income & Budget Summary Tiles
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

                // Dual Summary Tiles (Income + Budget Cap — no duplicate Categories count)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onAddIncome,
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("dashboard_income_tile")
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
                                    Surface(
                                        shape = CircleShape,
                                        color = finColors.income.copy(alpha = 0.14f),
                                        modifier = Modifier.size(22.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Rounded.Add,
                                                contentDescription = strings.addIncomeLabel,
                                                tint = finColors.income,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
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
                            onClick = onOpenBudgets,
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .testTag("dashboard_budget_tile")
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
                                        text = strings.budgetLabel,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.AccountBalanceWallet,
                                        contentDescription = strings.tabBudgets,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = formatCurrency(budgetCap, currency),
                                    style = LedgerTypography.cardAmount,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                val left = budgetCap - stats.totalExpense
                                Text(
                                    text = if (left >= 0.0) {
                                        "${formatCurrency(left, currency)} ${strings.remainingLabel}"
                                    } else {
                                        "${formatCurrency(-left, currency)} ${strings.overLabel}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (left >= 0.0) MaterialTheme.colorScheme.primary else finColors.danger,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Monthly Expenses Header + List/Grid View Toggle
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.monthlyExpensesTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    TextButton(
                        onClick = onOpenLedger,
                        modifier = Modifier.testTag("dashboard_view_all_button")
                    ) {
                        Text(strings.viewAll)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_view_toggle")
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
                        modifier = Modifier.testTag("home_list_view_button")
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
                        modifier = Modifier.testTag("home_grid_view_button")
                    ) {
                        Text(strings.homeGridView, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }

        // 5. Expenses of the Month (List View or Grid View) or Empty Message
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
                val monthExpenses = monthTransactionsState.data
                    .filter { it.entryType() == EntryType.EXPENSE }
                    .sortedByDescending { it.dateMillis }

                if (monthExpenses.isEmpty()) {
                    item {
                        LedgerEmptyState(
                            title = "${strings.noExpensesThisMonth} (${selectedMonth.displayLabel()})",
                            subtitle = "Tap + below to add an expense for ${selectedMonth.displayLabel()}.",
                            icon = Icons.Rounded.ReceiptLong
                        )
                    }
                } else if (!isGridView) {
                    items(monthExpenses, key = { "home_exp_${it.id}" }) { tx ->
                        RecentExpenseCard(
                            tx = tx,
                            category = categoriesMap[tx.categoryId],
                            currency = currency,
                            onClick = { onEditTransaction(tx) }
                        )
                    }
                } else {
                    val pairs = monthExpenses.chunked(2)
                    items(pairs, key = { pair -> "grid_${pair.joinToString("_") { it.id }}" }) { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { tx ->
                                ExpenseGridCard(
                                    tx = tx,
                                    category = categoriesMap[tx.categoryId],
                                    currency = currency,
                                    onClick = { onEditTransaction(tx) },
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
}

@Composable
private fun ProfileGreetingCard(
    profile: UserProfile?,
    onOpenProfile: () -> Unit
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
            if (name.isEmpty()) {
                Spacer(modifier = Modifier.width(8.dp))
                FilledTonalButton(
                    onClick = onOpenProfile,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = strings.createProfileAction,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun ExpenseGridCard(
    tx: FinanceTransaction,
    category: FinanceCategory?,
    currency: CurrencyOption,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val strings = LocalAppStrings.current
    val catColor = Color(category?.colorHex ?: 0xFF475569L)

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.testTag("dashboard_grid_expense_card_${tx.id}")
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
                    color = catColor.copy(alpha = 0.14f),
                    modifier = Modifier.size(36.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = categoryIconFor(category?.iconKey ?: "more_horiz"),
                            contentDescription = category?.name ?: "Category",
                            tint = catColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Text(
                    text = DateUtils.formatFullDate(tx.dateMillis).substringBefore(","),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column {
                Text(
                    text = category?.name ?: "Uncategorized",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (tx.note.isNotBlank()) {
                    Text(
                        text = tx.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                } else {
                    val tags = buildString {
                        append(tx.method().label)
                        if (tx.recurring || category?.recurring == true) append(" · ${strings.recurringLabel}")
                        if (tx.loan || category?.loan == true) append(" · ${strings.loanLabel}")
                    }
                    Text(
                        text = tags,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "-${formatCurrency(tx.amount, currency)}",
                style = LedgerTypography.rowAmount,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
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
